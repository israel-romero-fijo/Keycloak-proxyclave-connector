package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.models.IdentityProviderModel;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

public class ClaveIdentityProviderConfigTest {

    @Test
    public void testDefaultConfiguration() {
        IdentityProviderModel model = new IdentityProviderModel();
        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(model);

        assertEquals("public", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_SUBSTANTIAL, config.getLoa());
        assertTrue(config.getRequestedAttributes().isEmpty());
        assertNull(config.getProviderName());
    }

    @Test
    public void testCustomConfiguration() {
        IdentityProviderModel model = new IdentityProviderModel();
        Map<String, String> configMap = model.getConfig();
        configMap.put(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "private");
        configMap.put(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_HIGH);
        configMap.put(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES, "attr1, attr2 ,, attr3 ");
        configMap.put(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME, "My Organization");

        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(model);

        assertEquals("private", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_HIGH, config.getLoa());

        List<String> attrs = config.getRequestedAttributes();
        assertEquals(3, attrs.size());
        assertEquals("attr1", attrs.get(0));
        assertEquals("attr2", attrs.get(1));
        assertEquals("attr3", attrs.get(2));

        assertEquals("My Organization", config.getProviderName());
    }

    @Test
    public void testEmptyRequestedAttributes() {
        IdentityProviderModel model = new IdentityProviderModel();
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES, "  ,  ");
        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(model);
        assertTrue(config.getRequestedAttributes().isEmpty());
    }
}
