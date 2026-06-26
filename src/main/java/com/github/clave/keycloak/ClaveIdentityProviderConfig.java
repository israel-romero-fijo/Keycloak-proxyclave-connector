package com.github.clave.keycloak;

import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Type-safe configuration for Cl@ve Identity Provider.
 */
public class ClaveIdentityProviderConfig extends SAMLIdentityProviderConfig {

    public static final String CLAVE_SP_TYPE = "clave.sp.type";
    public static final String CLAVE_LOA = "clave.loa";
    public static final String CLAVE_REQUESTED_ATTRIBUTES = "clave.requested.attributes";
    public static final String CLAVE_PROVIDER_NAME = "clave.provider.name";

    public ClaveIdentityProviderConfig() {
        super();
    }

    public ClaveIdentityProviderConfig(IdentityProviderModel identityProviderModel) {
        super(identityProviderModel);
    }

    public String getSpType() {
        return getConfig().getOrDefault(CLAVE_SP_TYPE, "public");
    }

    public String getLoa() {
        return getConfig().getOrDefault(CLAVE_LOA, ClaveIdentityProviderFactory.LOA_SUBSTANTIAL);
    }

    public String getClaveProviderName() {
        return getConfig().getOrDefault(CLAVE_PROVIDER_NAME, "Cl@ve");
    }

    public List<String> getRequestedAttributes() {
        String requestedAttributesStr = getConfig().get(CLAVE_REQUESTED_ATTRIBUTES);
        if (requestedAttributesStr == null || requestedAttributesStr.trim().isEmpty()) {
            return Arrays.asList(ClaveIdentityProviderFactory.DEFAULT_ATTRIBUTES.split(","));
        }
        return Arrays.stream(requestedAttributesStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
