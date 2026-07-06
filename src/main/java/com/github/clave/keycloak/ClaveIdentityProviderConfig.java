package com.github.clave.keycloak;

import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Professional configuration wrapper for the Cl@ve Identity Provider.
 * Provides type-safe access to eIDAS and Cl@ve specific settings.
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
     * Gets the eIDAS Service Provider Type.
     * @return "public" or "private". Defaults to "public".
     */
    public String getSpType() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "public");
    }

    /**
     * Gets the requested eIDAS Level of Assurance (LoA).
     * @return The LoA URI. Defaults to substantial.
     */
    public String getLoa() {
        String loa = getConfig().get(ClaveIdentityProviderFactory.CLAVE_LOA);
        return (loa == null || loa.isEmpty()) ? ClaveIdentityProviderFactory.LOA_SUBSTANTIAL : loa;
    }

    /**
     * Gets the list of requested SAML attributes for the eIDAS extension.
     * @return List of attribute URIs.
     */
    public List<String> getRequestedAttributes() {
        String attrStr = getConfig().get(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES);
        return Arrays.stream(attrStr != null ? attrStr.split(",") : new String[0])
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Gets the ProviderName to be used in the SAML AuthnRequest.
     * @return The provider name or "Cl@ve" as fallback.
     */
    public String getProviderName() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME, "Cl@ve");
    }
}
