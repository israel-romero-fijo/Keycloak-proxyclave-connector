package com.github.clave.keycloak;

import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Configuration class for Cl@ve SAML Identity Provider.
 */
public class ClaveSAMLIdentityProviderConfig extends SAMLIdentityProviderConfig {

    public ClaveSAMLIdentityProviderConfig(IdentityProviderModel identityProviderModel) {
        super(identityProviderModel);
    }

    public ClaveSAMLIdentityProviderConfig() {
        super();
    }

    public String getSpType() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "public");
    }

    public String getLoa() {
        String loa = getConfig().get(ClaveIdentityProviderFactory.CLAVE_LOA);
        return (loa == null || loa.isEmpty()) ? ClaveIdentityProviderFactory.LOA_SUBSTANTIAL : loa;
    }

    public String getClaveProviderName() {
        return getConfig().get(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME);
    }

    public List<String> getRequestedAttributes() {
        String requestedAttributes = getConfig().get(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES);
        if (requestedAttributes == null || requestedAttributes.isEmpty()) {
            return List.of();
        }
        return Arrays.stream(requestedAttributes.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
