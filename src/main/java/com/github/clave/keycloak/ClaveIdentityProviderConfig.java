package com.github.clave.keycloak;

import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Type-safe configuration for the Cl@ve Identity Provider.
 *
 * @author Jules
 * @since 1.3.0
 */
public class ClaveIdentityProviderConfig extends SAMLIdentityProviderConfig {

    public ClaveIdentityProviderConfig(IdentityProviderModel model) {
        super(model);
    }

    public ClaveIdentityProviderConfig() {
        super();
    }

    /**
     * Returns the eIDAS SPType (public or private).
     * @return the configured SPType or "public" by default.
     */
    public String getSpType() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "public");
    }

    /**
     * Returns the eIDAS Level of Assurance (LoA).
     * @return the configured LoA URI or substantial by default.
     */
    public String getLoa() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_SUBSTANTIAL);
    }

    /**
     * Returns the list of requested SAML attributes.
     * @return a list of attribute URIs.
     */
    public List<String> getRequestedAttributes() {
        String attrStr = getConfig().get(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES);
        return Arrays.stream(attrStr != null ? attrStr.split(",") : new String[0])
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Returns the official provider name to be used in SAML AuthnRequest.
     * @return the provider name or null if not configured.
     */
    public String getProviderName() {
        return getConfig().get(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME);
    }
}
