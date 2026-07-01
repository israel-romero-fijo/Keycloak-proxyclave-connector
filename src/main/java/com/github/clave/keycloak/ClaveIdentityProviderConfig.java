package com.github.clave.keycloak;

import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Type-safe configuration for the Cl@ve Identity Provider.
 * <p>
 * This class extends {@link SAMLIdentityProviderConfig} to provide convenient accessors for
 * Cl@ve-specific configuration parameters stored in the identity provider's configuration map.
 */
public class ClaveIdentityProviderConfig extends SAMLIdentityProviderConfig {

    /**
     * Constructs a new configuration from the provided model.
     *
     * @param model The identity provider model containing the configuration.
     */
    public ClaveIdentityProviderConfig(IdentityProviderModel model) {
        super(model);
    }

    /**
     * Default constructor.
     */
    public ClaveIdentityProviderConfig() {
        super();
    }

    /**
     * Returns the configured eIDAS SP Type.
     *
     * @return "public" or "private". Defaults to "public".
     */
    public String getSpType() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "public");
    }

    /**
     * Returns the configured eIDAS Level of Assurance (LoA).
     *
     * @return The LoA URI. Defaults to substantial.
     */
    public String getLoa() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_SUBSTANTIAL);
    }

    /**
     * Returns the configured Provider Name for display in the Cl@ve gateway.
     *
     * @return The provider name, or null if not configured.
     */
    public String getClaveProviderName() {
        return getConfig().get(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME);
    }

    /**
     * Returns the list of requested eIDAS attributes.
     * <p>
     * Parses the comma-separated string from the configuration into a list of URIs.
     *
     * @return A list of attribute URIs.
     */
    public List<String> getRequestedAttributes() {
        String requestedAttributesStr = getConfig().get(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES);
        return Arrays.stream(requestedAttributesStr != null ? requestedAttributesStr.split(",") : new String[0])
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
