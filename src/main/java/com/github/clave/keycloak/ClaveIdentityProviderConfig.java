package com.github.clave.keycloak;

import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Configuration class for the Cl@ve Identity Provider.
 * Provides type-safe access to Cl@ve-specific properties.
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

    public String getLoa() {
        String loa = getConfig().get(ClaveIdentityProviderFactory.CLAVE_LOA);
        return (loa == null || loa.isEmpty()) ? ClaveIdentityProviderFactory.LOA_SUBSTANTIAL : loa;
    }

    public List<String> getRequestedAttributes() {
        String requestedAttributesStr = getConfig().get(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES);
        if (requestedAttributesStr == null || requestedAttributesStr.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(requestedAttributesStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    public String getProviderName() {
        return getConfig().get(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME);
    }
}
