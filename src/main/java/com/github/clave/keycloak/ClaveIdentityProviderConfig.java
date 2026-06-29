package com.github.clave.keycloak;

import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Type-safe configuration for the Cl@ve Identity Provider.
 * Extends {@link SAMLIdentityProviderConfig} to provide easy access to eIDAS and Cl@ve specific settings.
 */
public class ClaveIdentityProviderConfig extends SAMLIdentityProviderConfig {

    public ClaveIdentityProviderConfig(IdentityProviderModel model) {
        super(model);
    }

    public ClaveIdentityProviderConfig() {
        super();
    }

    public String getSpType() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "public");
    }

    public String getLoa() {
        String loa = getConfig().get(ClaveIdentityProviderFactory.CLAVE_LOA);
        return (loa == null || loa.isEmpty()) ? ClaveIdentityProviderFactory.LOA_SUBSTANTIAL : loa;
    }

    public List<String> getRequestedAttributes() {
        String requestedAttributesStr = getConfig().get(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES);
        return Arrays.stream(requestedAttributesStr != null ? requestedAttributesStr.split(",") : new String[0])
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    public String getClaveProviderName() {
        return getConfig().get(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME);
    }
}
