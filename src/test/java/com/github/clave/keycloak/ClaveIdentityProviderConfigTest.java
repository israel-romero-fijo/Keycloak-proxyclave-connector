package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.models.IdentityProviderModel;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ClaveIdentityProviderConfigTest {

    @Test
    public void testDefaultValues() {
        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig();
        assertEquals("public", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_SUBSTANTIAL, config.getLoa());
        assertTrue(config.getRequestedAttributes().isEmpty());
        assertNull(config.getClaveProviderName());
    }

    @Test
    public void testCustomConfiguration() {
        IdentityProviderModel model = new IdentityProviderModel();
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "private");
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_HIGH);
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME, "My Org");
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES, "attr1, attr2 , , attr3");

        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(model);
        assertEquals("private", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_HIGH, config.getLoa());
        assertEquals("My Org", config.getClaveProviderName());

        List<String> attributes = config.getRequestedAttributes();
        assertEquals(3, attributes.size());
        assertTrue(attributes.contains("attr1"));
        assertTrue(attributes.contains("attr2"));
        assertTrue(attributes.contains("attr3"));
    }

    @Test
    public void testEmptyRequestedAttributes() {
        IdentityProviderModel model = new IdentityProviderModel();
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES, "");
        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(model);
        assertTrue(config.getRequestedAttributes().isEmpty());
    }
}
