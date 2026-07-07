package com.github.clave.keycloak;

import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Type-safe configuration for the Cl@ve Identity Provider.
 * Extends the standard SAML configuration with eIDAS-specific properties.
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
     * Gets the eIDAS SP Type (public or private).
     * @return The SP Type, defaulting to "public" if not set.
     */
    public String getSpType() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "public");
    }

    /**
     * Gets the eIDAS Level of Assurance (LoA) URI.
     * @return The LoA URI, defaulting to "substantial" if not set.
     */
    public String getLoa() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_SUBSTANTIAL);
    }

    /**
     * Gets the list of requested attribute URIs.
     * @return A list of URIs, parsed from a comma-separated string in the configuration.
     */
    public List<String> getRequestedAttributes() {
        String attrStr = getConfig().get(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES);
        if (attrStr == null || attrStr.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(attrStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Gets the ProviderName to be used in the AuthnRequest.
     * @return The provider name, defaulting to "Cl@ve" if not set.
     */
    public String getProviderName() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME, "Cl@ve");
    }
}
