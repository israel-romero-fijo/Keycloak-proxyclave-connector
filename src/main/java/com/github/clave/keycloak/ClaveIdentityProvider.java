package com.github.clave.keycloak;

import org.jboss.logging.Logger;
import org.keycloak.broker.provider.AuthenticationRequest;
import org.keycloak.broker.saml.SAMLIdentityProvider;
import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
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
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.X509Certificate;

/**
 * Identity Provider implementation for Cl@ve (Spanish Government SAML Gateway).
 * <p>
 * This provider extends the standard {@link SAMLIdentityProvider} to include eIDAS specific extensions
 * such as {@code SPType}, {@code RequestedAttributes}, and {@code RequestedAuthnContext} for Level of Assurance (LoA).
 * It also supports the {@code ProviderName} attribute in the AuthnRequest.
 *
 * @author Jules
 * @since 1.3.0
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

            SAML2AuthnRequestBuilder build = new SAML2AuthnRequestBuilder()
                .destination(destinationUrl)
                .issuer(issuerURL)
                .forceAuthn(getConfig().isForceAuthn())
                .isPassive(false)
                .nameIdPolicy(SAML2NameIDPolicyBuilder.format(getConfig().getNameIDPolicyFormat()));

            // Add eIDAS extensions
            String spType = getConfig().getSpType();
            List<String> requestedAttributes = getConfig().getRequestedAttributes();

            build.addExtension(new EidasNodeGenerator(spType, requestedAttributes));

            if (logger.isDebugEnabled()) {
                logger.debugf("Preparing Cl@ve SAML request. Issuer: %s, Destination: %s, SPType: %s, RequestedAttributes: %s",
                    issuerURL, destinationUrl, spType, requestedAttributes);
            }

            // Add RequestedAuthnContext (LoA)
            String loa = getConfig().getLoa();

            build.requestedAuthnContext(new SAML2RequestedAuthnContextBuilder()
                .setComparison(AuthnContextComparisonType.MINIMUM)
                .addAuthnContextClassRef(loa));

            // Create Binding Builder
            JaxrsSAML2BindingBuilder binding = new JaxrsSAML2BindingBuilder(session)
                    .relayState(request.getState().getEncoded());

            if (getConfig().isWantAuthnRequestsSigned()) {
                KeyWrapper key = session.keys().getActiveKey(realm, KeyUse.SIG, Algorithm.RS256);

                if (key != null) {
                     SignatureAlgorithm sa = resolveSignatureAlgorithm();

                     binding.signWith(key.getKid(), (PrivateKey) key.getPrivateKey(), (PublicKey) key.getPublicKey(), (X509Certificate) key.getCertificate())
                            .signatureAlgorithm(sa)
                            .signDocument();
                } else {
                    logger.warnf("No active signing key found for realm %s. AuthnRequest will not be signed.", realm.getName());
                }
            }

            Document authnDoc = build.toDocument();
            String providerName = getConfig().getProviderName();
            if (providerName != null && !providerName.isEmpty()) {
                authnDoc.getDocumentElement().setAttribute("ProviderName", providerName);
            }

            if (getConfig().isPostBindingAuthnRequest()) {
                return binding.postBinding(authnDoc).request(destinationUrl);
            } else {
                return binding.redirectBinding(authnDoc).request(destinationUrl);
            }

        } catch (Exception e) {
            logger.error("Error preparing Cl@ve SAML request", e);
            throw new RuntimeException("Error preparing Cl@ve SAML request", e);
        }
    }

    private SignatureAlgorithm resolveSignatureAlgorithm() {
        try {
            String alg = getConfig().getSignatureAlgorithm();
            if (alg != null && !alg.isEmpty()) {
                return SignatureAlgorithm.valueOf(alg);
            }
        } catch (IllegalArgumentException e) {
            logger.warnf("Invalid signature algorithm configured: %s. Defaulting to RSA_SHA256.", getConfig().getSignatureAlgorithm());
        }
        return SignatureAlgorithm.RSA_SHA256;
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
