package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.models.IdentityProviderModel;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

public class ClaveIdentityProviderConfigTest {

    @Test
    public void testConfigAccessors() {
        IdentityProviderModel model = new IdentityProviderModel();
        Map<String, String> configMap = new HashMap<>();
        configMap.put(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "private");
        configMap.put(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_HIGH);
        configMap.put(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES, "attr1, attr2");
        configMap.put(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME, "Test Organization");
        model.setConfig(configMap);

        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(model);

        assertEquals("private", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_HIGH, config.getLoa());
        List<String> attrs = config.getRequestedAttributes();
        assertEquals(2, attrs.size());
        assertTrue(attrs.contains("attr1"));
        assertTrue(attrs.contains("attr2"));
        assertEquals("Test Organization", config.getProviderName());
    }

    @Test
    public void testConfigDefaults() {
        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(new IdentityProviderModel());

        assertEquals("public", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_SUBSTANTIAL, config.getLoa());
        assertTrue(config.getRequestedAttributes().isEmpty());
        assertEquals("Cl@ve", config.getProviderName());
    }
}
