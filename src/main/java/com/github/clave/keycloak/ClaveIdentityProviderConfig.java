package com.github.clave.keycloak;

import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Type-safe configuration for Cl@ve SAML Identity Provider.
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

    public String getSpType() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "public");
    }

    public void setSpType(String spType) {
        getConfig().put(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, spType);
    }

    public String getLoa() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_SUBSTANTIAL);
    }

    public void setLoa(String loa) {
        getConfig().put(ClaveIdentityProviderFactory.CLAVE_LOA, loa);
    }

    public List<String> getRequestedAttributes() {
        String attrStr = getConfig().get(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES);
        return Arrays.stream(attrStr != null ? attrStr.split(",") : new String[0])
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    public void setRequestedAttributes(String attributes) {
        getConfig().put(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES, attributes);
    }

    public String getProviderName() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME, "Cl@ve");
    }

    public void setProviderName(String providerName) {
        getConfig().put(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME, providerName);
    }
}
