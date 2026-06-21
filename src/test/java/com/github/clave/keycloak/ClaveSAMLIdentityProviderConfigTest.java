package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.models.IdentityProviderModel;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ClaveSAMLIdentityProviderConfigTest {

    @Test
    public void testConfigParsing() {
        IdentityProviderModel model = new IdentityProviderModel();
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "private");
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_HIGH);
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES, "attr1, attr2 ,, attr3");
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME, "My Organization");

        ClaveSAMLIdentityProviderConfig config = new ClaveSAMLIdentityProviderConfig(model);

        assertEquals("private", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_HIGH, config.getLoa());
        assertEquals("My Organization", config.getProviderName());

        List<String> attributes = config.getRequestedAttributes();
        assertEquals(3, attributes.size());
        assertTrue(attributes.contains("attr1"));
        assertTrue(attributes.contains("attr2"));
        assertTrue(attributes.contains("attr3"));
    }

    @Test
    public void testDefaultConfig() {
        ClaveSAMLIdentityProviderConfig config = new ClaveSAMLIdentityProviderConfig(new IdentityProviderModel());

        assertEquals("public", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_SUBSTANTIAL, config.getLoa());
        assertNull(config.getProviderName());
        assertTrue(config.getRequestedAttributes().isEmpty());
    }
}
