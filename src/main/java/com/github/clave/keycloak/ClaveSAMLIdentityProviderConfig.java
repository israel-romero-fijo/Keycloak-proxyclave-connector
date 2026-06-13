package com.github.clave.keycloak;

import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Enhanced configuration class for Cl@ve SAML Identity Provider.
 */
public class ClaveSAMLIdentityProviderConfig extends SAMLIdentityProviderConfig {

    public ClaveSAMLIdentityProviderConfig(IdentityProviderModel model) {
        super(model);
    }

    public ClaveSAMLIdentityProviderConfig() {
        super();
    }

    public String getSpType() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "public");
    }

    public String getLoa() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_SUBSTANTIAL);
    }

    public List<String> getRequestedAttributes() {
        String attributes = getConfig().get(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES);
        if (attributes == null || attributes.isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(attributes.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    public String getProviderName() {
        return getConfig().get(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME);
    }

    public boolean isExtractDni() {
        return Boolean.parseBoolean(getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_EXTRACT_DNI, "true"));
    }
}
