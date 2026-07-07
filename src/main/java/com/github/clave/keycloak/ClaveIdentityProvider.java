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
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.X509Certificate;

/**
 * Identity Provider implementation for Cl@ve (Spanish Government SAML Gateway).
 * <p>
 * This provider extends the standard SAML Identity Provider to include eIDAS specific extensions
 * like SPType and RequestedAuthnContext for Level of Assurance (LoA).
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
            String destinationUrl = getConfig().getSingleSignOnServiceUrl();
            validateDestinationUrl(destinationUrl);

            SAML2AuthnRequestBuilder builder = createAuthnRequestBuilder(request);

            JaxrsSAML2BindingBuilder binding = createBindingBuilder(request);

            Document authnDoc = builder.toDocument();
            injectProviderName(authnDoc);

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

    private void validateDestinationUrl(String destinationUrl) {
        if (destinationUrl == null || destinationUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Single Sign-On Service URL is not configured for Cl@ve provider.");
        }
    }

    private SAML2AuthnRequestBuilder createAuthnRequestBuilder(AuthenticationRequest request) {
        UriInfo uriInfo = request.getUriInfo();
        RealmModel realm = request.getRealm();
        String issuerURL = getEntityId(uriInfo, realm);
        String destinationUrl = getConfig().getSingleSignOnServiceUrl();

        SAML2AuthnRequestBuilder builder = new SAML2AuthnRequestBuilder()
            .destination(destinationUrl)
            .issuer(issuerURL)
            .forceAuthn(getConfig().isForceAuthn())
            .isPassive(false)
            .nameIdPolicy(SAML2NameIDPolicyBuilder.format(getConfig().getNameIDPolicyFormat()));

        // Add eIDAS extensions
        builder.addExtension(new EidasNodeGenerator(getConfig().getSpType(), getConfig().getRequestedAttributes()));

        // Add RequestedAuthnContext (LoA)
        builder.requestedAuthnContext(new SAML2RequestedAuthnContextBuilder()
            .setComparison(AuthnContextComparisonType.MINIMUM)
            .addAuthnContextClassRef(getConfig().getLoa()));

        if (logger.isDebugEnabled()) {
            logger.debugf("Prepared Cl@ve SAML request. Issuer: %s, Destination: %s, SPType: %s, LoA: %s",
                issuerURL, destinationUrl, getConfig().getSpType(), getConfig().getLoa());
        }

        return builder;
    }

    private JaxrsSAML2BindingBuilder createBindingBuilder(AuthenticationRequest request) {
        JaxrsSAML2BindingBuilder binding = new JaxrsSAML2BindingBuilder(session)
                .relayState(request.getState().getEncoded());

        if (getConfig().isWantAuthnRequestsSigned()) {
            KeyWrapper key = session.keys().getActiveKey(request.getRealm(), KeyUse.SIG, Algorithm.RS256);
            if (key == null) {
                throw new RuntimeException("No active signing key found for Cl@ve provider.");
            }

            SignatureAlgorithm sa = resolveSignatureAlgorithm();
            binding.signWith(key.getKid(), (PrivateKey) key.getPrivateKey(), (PublicKey) key.getPublicKey(), (X509Certificate) key.getCertificate())
                   .signatureAlgorithm(sa)
                   .signDocument();
        }
        return binding;
    }

    private SignatureAlgorithm resolveSignatureAlgorithm() {
        try {
            return SignatureAlgorithm.valueOf(getConfig().getSignatureAlgorithm());
        } catch (IllegalArgumentException | NullPointerException e) {
            logger.warnf("Invalid or missing signature algorithm: %s. Defaulting to RSA_SHA256.", getConfig().getSignatureAlgorithm());
            return SignatureAlgorithm.RSA_SHA256;
        }
    }

    private void injectProviderName(Document authnDoc) {
        String providerName = getConfig().getProviderName();
        if (providerName != null && !providerName.isEmpty()) {
            authnDoc.getDocumentElement().setAttribute("ProviderName", providerName);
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
