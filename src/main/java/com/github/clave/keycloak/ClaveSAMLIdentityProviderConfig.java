package com.github.clave.keycloak;

import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Enhanced configuration for Cl@ve SAML Identity Provider.
 */
public class ClaveSAMLIdentityProviderConfig extends SAMLIdentityProviderConfig {

    public ClaveSAMLIdentityProviderConfig(IdentityProviderModel model) {
        super(model);
    }

    public ClaveSAMLIdentityProviderConfig() {
    }

    public String getSpType() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "public");
    }

    public String getLoa() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_SUBSTANTIAL);
    }

    public String getProviderName() {
        return getConfig().get(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME);
    }

    public List<String> getRequestedAttributes() {
        String attrStr = getConfig().get(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES);
        if (attrStr == null || attrStr.trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return Arrays.stream(attrStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
