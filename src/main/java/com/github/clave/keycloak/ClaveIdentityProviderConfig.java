package com.github.clave.keycloak;

import org.keycloak.broker.saml.SAMLIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Type-safe configuration for the Cl@ve Identity Provider.
 * <p>
 * Provides convenient accessors for Cl@ve-specific properties stored in the configuration map.
 *
 * @author Jules
 * @since 1.3.0
 */
public class ClaveIdentityProviderConfig extends SAMLIdentityProviderConfig {

    /**
     * Constructs a new configuration from the identity provider model.
     *
     * @param model the identity provider model.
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
     * Returns the eIDAS SP Type (public or private).
     *
     * @return the SP Type, defaults to "public".
     */
    public String getSpType() {
        return getConfig().getOrDefault(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "public");
    }

    /**
     * Returns the requested eIDAS Level of Assurance (LoA).
     *
     * @return the LoA URI, defaults to substantial.
     */
    public String getLoa() {
        String loa = getConfig().get(ClaveIdentityProviderFactory.CLAVE_LOA);
        if (loa == null || loa.isEmpty()) {
            return ClaveIdentityProviderFactory.LOA_SUBSTANTIAL;
        }
        return loa;
    }

    /**
     * Returns the list of SAML attributes to request in the eIDAS extension.
     *
     * @return list of attribute URIs.
     */
    public List<String> getRequestedAttributesList() {
        String requestedAttributesStr = getConfig().get(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES);
        return Arrays.stream(requestedAttributesStr != null ? requestedAttributesStr.split(",") : new String[0])
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Returns the official provider name to be displayed in the Cl@ve gateway.
     *
     * @return the provider name.
     */
    public String getClaveProviderName() {
        return getConfig().get(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME);
    }
}
