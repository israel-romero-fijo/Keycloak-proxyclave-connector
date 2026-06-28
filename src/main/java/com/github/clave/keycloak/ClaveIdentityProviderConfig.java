package com.github.clave.keycloak;

import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Type-safe configuration for the Cl@ve Identity Provider.
 * <p>
 * This class extends the standard {@link SAMLIdentityProviderConfig} to provide
 * specific accessors for eIDAS and Cl@ve-related parameters.
 */
public class ClaveIdentityProviderConfig extends SAMLIdentityProviderConfig {

    /**
     * Creates a new configuration from an existing identity provider model.
     *
     * @param model the identity provider model.
     */
    public ClaveIdentityProviderConfig(IdentityProviderModel model) {
        super(model);
    }

    /**
     * Creates a new default configuration.
     */
    public ClaveIdentityProviderConfig() {
        super();
    }

    /**
     * Returns the eIDAS Service Provider Type.
     *
     * @return "public" (default) or "private".
     */
    public String getSpType() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "public");
    }

    /**
     * Returns the requested eIDAS Level of Assurance (LoA).
     *
     * @return the LoA URI string.
     */
    public String getLoa() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_SUBSTANTIAL);
    }

    /**
     * Returns the organization name to be used in the SAML {@code ProviderName} attribute.
     *
     * @return the configured provider name.
     */
    public String getClaveProviderName() {
        return getConfig().get(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME);
    }

    /**
     * Parses and returns the list of requested eIDAS attributes.
     *
     * @return a list of attribute URIs.
     */
    public List<String> getRequestedAttributes() {
        String requestedAttributesStr = getConfig().get(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES);
        return Arrays.stream(requestedAttributesStr != null ? requestedAttributesStr.split(",") : new String[0])
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
