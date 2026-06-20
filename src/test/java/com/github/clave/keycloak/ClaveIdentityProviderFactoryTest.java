package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.models.IdentityProviderModel;
import org.keycloak.provider.ProviderConfigProperty;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ClaveIdentityProviderFactoryTest {

    private final ClaveIdentityProviderFactory factory = new ClaveIdentityProviderFactory();

    @Test
    public void testGetId() {
        assertEquals(ClaveIdentityProviderFactory.PROVIDER_ID, factory.getId());
    }

    @Test
    public void testGetName() {
        assertEquals(ClaveIdentityProviderFactory.NAME, factory.getName());
    }

    @Test
    public void testCreateConfig() {
        ClaveSAMLIdentityProviderConfig config = factory.createConfig();
        assertTrue(config.isSignSpMetadata());
        assertTrue(config.isWantAuthnRequestsSigned());
        assertEquals("RSA_SHA256", config.getSignatureAlgorithm());
        assertEquals("urn:oasis:names:tc:SAML:2.0:nameid-format:persistent", config.getNameIDPolicyFormat());
        assertTrue(config.isForceAuthn());
        assertEquals("public", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_SUBSTANTIAL, config.getLoA());
    }

    @Test
    public void testGetConfigProperties() {
        List<ProviderConfigProperty> properties = factory.getConfigProperties();

        boolean foundSpType = false;
        boolean foundLoa = false;
        boolean foundProviderName = false;
        boolean foundRequestedAttributes = false;

        for (ProviderConfigProperty property : properties) {
            if (ClaveIdentityProviderFactory.CLAVE_SP_TYPE.equals(property.getName())) {
                foundSpType = true;
                assertEquals("clave.sp.type", property.getLabel());
            } else if (ClaveIdentityProviderFactory.CLAVE_LOA.equals(property.getName())) {
                foundLoa = true;
                assertEquals("clave.loa", property.getLabel());
            } else if (ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME.equals(property.getName())) {
                foundProviderName = true;
                assertEquals("clave.provider.name", property.getLabel());
            } else if (ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES.equals(property.getName())) {
                foundRequestedAttributes = true;
                assertEquals("clave.requested.attributes", property.getLabel());
            }
        }

        assertTrue(foundSpType, "CLAVE_SP_TYPE property not found");
        assertTrue(foundLoa, "CLAVE_LOA property not found");
        assertTrue(foundProviderName, "CLAVE_PROVIDER_NAME property not found");
        assertTrue(foundRequestedAttributes, "CLAVE_REQUESTED_ATTRIBUTES property not found");
    }
}
