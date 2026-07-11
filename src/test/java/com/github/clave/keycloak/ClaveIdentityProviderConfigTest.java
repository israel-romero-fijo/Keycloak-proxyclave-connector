package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.models.IdentityProviderModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ClaveIdentityProviderConfigTest {

    @Test
    public void testTypeSafeAccessors() {
        IdentityProviderModel model = new IdentityProviderModel();
        Map<String, String> configMap = new HashMap<>();
        configMap.put(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "private");
        configMap.put(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_HIGH);
        configMap.put(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES, "attr1, attr2 ,attr3");
        configMap.put(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME, "My Org");
        model.setConfig(configMap);

        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(model);

        assertEquals("private", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_HIGH, config.getLoa());
        assertEquals("My Org", config.getProviderName());

        List<String> attributes = config.getRequestedAttributes();
        assertEquals(3, attributes.size());
        assertTrue(attributes.contains("attr1"));
        assertTrue(attributes.contains("attr2"));
        assertTrue(attributes.contains("attr3"));
    }

    @Test
    public void testDefaultValues() {
        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(new IdentityProviderModel());

        assertEquals("public", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_SUBSTANTIAL, config.getLoa());
        assertNull(config.getProviderName());
        assertTrue(config.getRequestedAttributes().isEmpty());
    }
}
