package com.github.clave.keycloak;

import org.jboss.logging.Logger;
import org.keycloak.broker.provider.AuthenticationRequest;
import org.keycloak.broker.saml.SAMLIdentityProvider;
import org.keycloak.dom.saml.v2.protocol.AuthnContextComparisonType;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.protocol.saml.JaxrsSAML2BindingBuilder;
import org.keycloak.saml.SAML2AuthnRequestBuilder;
import org.keycloak.saml.SAML2RequestedAuthnContextBuilder;
import org.keycloak.saml.SAML2NameIDPolicyBuilder;
import org.keycloak.crypto.KeyWrapper;
import org.keycloak.crypto.KeyUse;
import org.keycloak.crypto.Algorithm;
import org.keycloak.saml.SignatureAlgorithm;

import org.w3c.dom.Document;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.util.List;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.X509Certificate;

/**
 * Identity Provider implementation for Cl@ve (Spanish Government SAML Gateway).
 * <p>
 * This provider extends the standard SAML Identity Provider to include eIDAS specific extensions
 * like SPType and RequestedAuthnContext for Level of Assurance (LoA).
 */
public class ClaveIdentityProvider extends SAMLIdentityProvider {

    private static final Logger logger = Logger.getLogger(ClaveIdentityProvider.class);

    public ClaveIdentityProvider(KeycloakSession session, ClaveIdentityProviderConfig config) {
        super(session, config, org.keycloak.saml.validators.DestinationValidator.forProtocolMap(null));
    }

    @Override
    public ClaveIdentityProviderConfig getConfig() {
        return (ClaveIdentityProviderConfig) super.getConfig();
    }

    @Override
    public Response performLogin(AuthenticationRequest request) {
        try {
            UriInfo uriInfo = request.getUriInfo();
            RealmModel realm = request.getRealm();
            String issuerURL = getEntityId(uriInfo, realm);
            String destinationUrl = getConfig().getSingleSignOnServiceUrl();

            if (destinationUrl == null || destinationUrl.isEmpty()) {
                logger.error("Cl@ve SingleSignOnServiceUrl is not configured.");
                throw new RuntimeException("Cl@ve SingleSignOnServiceUrl is not configured.");
            }

            SAML2AuthnRequestBuilder build = new SAML2AuthnRequestBuilder()
                .destination(destinationUrl)
                .issuer(issuerURL)
                .forceAuthn(getConfig().isForceAuthn())
                .isPassive(false)
                .nameIdPolicy(SAML2NameIDPolicyBuilder.format(getConfig().getNameIDPolicyFormat()));

            // Add eIDAS extensions
            String spType = getConfig().getSpType();
            List<String> requestedAttributes = getConfig().getRequestedAttributes();

            if (logger.isDebugEnabled()) {
                logger.debugf("Preparing Cl@ve SAML request. Issuer: %s, Destination: %s, SPType: %s, RequestedAttributes: %s",
                    issuerURL, destinationUrl, spType, requestedAttributes);
            }

            build.addExtension(new EidasNodeGenerator(spType, requestedAttributes));

            // Add RequestedAuthnContext (LoA)
            String loa = getConfig().getLoa();
            if (logger.isDebugEnabled()) {
                logger.debugf("Requested LoA: %s", loa);
            }
            build.requestedAuthnContext(new SAML2RequestedAuthnContextBuilder()
                .setComparison(AuthnContextComparisonType.MINIMUM)
                .addAuthnContextClassRef(loa));

            // Create Binding Builder
            JaxrsSAML2BindingBuilder binding = new JaxrsSAML2BindingBuilder(session)
                    .relayState(request.getState().getEncoded());

            if (getConfig().isWantAuthnRequestsSigned()) {
                KeyWrapper key = session.keys().getActiveKey(realm, KeyUse.SIG, Algorithm.RS256);

                if (key == null) {
                    logger.error("No active signing key found for realm " + realm.getName());
                    throw new RuntimeException("No active signing key found.");
                }

                SignatureAlgorithm sa;
                try {
                    sa = SignatureAlgorithm.valueOf(getConfig().getSignatureAlgorithm());
                } catch (IllegalArgumentException | NullPointerException e) {
                    logger.warnf("Invalid or missing signature algorithm: %s. Defaulting to RSA_SHA256.", getConfig().getSignatureAlgorithm());
                    sa = SignatureAlgorithm.RSA_SHA256;
                }

                if (logger.isDebugEnabled()) {
                    logger.debugf("Signing AuthnRequest with algorithm %s and key ID %s", sa, key.getKid());
                }

                binding.signWith(key.getKid(), (PrivateKey) key.getPrivateKey(), (PublicKey) key.getPublicKey(), (X509Certificate) key.getCertificate())
                       .signatureAlgorithm(sa)
                       .signDocument();
            }

            Document authnDoc = build.toDocument();
            String providerName = getConfig().getClaveProviderName();
            if (providerName != null && !providerName.isEmpty()) {
                authnDoc.getDocumentElement().setAttribute("ProviderName", providerName);
            }

            if (getConfig().isPostBindingAuthnRequest()) {
                if (logger.isDebugEnabled()) {
                    logger.debug("Sending SAML AuthnRequest via POST binding");
                }
                return binding.postBinding(authnDoc).request(destinationUrl);
            } else {
                if (logger.isDebugEnabled()) {
                    logger.debug("Sending SAML AuthnRequest via Redirect binding");
                }
                return binding.redirectBinding(authnDoc).request(destinationUrl);
            }

        } catch (Exception e) {
            logger.error("Error preparing Cl@ve SAML request", e);
            throw new RuntimeException("Error preparing Cl@ve SAML request", e);
        }
    }

    private String getEntityId(UriInfo uriInfo, RealmModel realm) {
        if (getConfig().getEntityId() != null && !getConfig().getEntityId().isEmpty()) {
            return getConfig().getEntityId();
        }
        return uriInfo.getBaseUriBuilder()
                .path("realms").path(realm.getName())
                .path("broker")
                .path(getConfig().getAlias())
                .path("endpoint")
                .build().toString();
    }
}
