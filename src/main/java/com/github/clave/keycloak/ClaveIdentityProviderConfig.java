package com.github.clave.keycloak;

import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Type-safe configuration for the Cl@ve Identity Provider.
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
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_SUBSTANTIAL);
    }

    public String getProviderName() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME, "Cl@ve");
    }

    public List<String> getRequestedAttributesList() {
        String attributes = getConfig().get(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES);
        if (attributes == null || attributes.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(attributes.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
