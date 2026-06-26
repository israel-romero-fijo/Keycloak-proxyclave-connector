package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.models.IdentityProviderModel;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ClaveIdentityProviderConfigTest {

    @Test
    public void testDefaultValues() {
        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig();
        assertEquals("public", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_SUBSTANTIAL, config.getLoa());
        assertEquals("Cl@ve", config.getClaveProviderName());

        List<String> attributes = config.getRequestedAttributes();
        assertTrue(attributes.contains(ClaveAttributeMapper.PERSON_IDENTIFIER));
        assertTrue(attributes.contains(ClaveAttributeMapper.GIVEN_NAME));
        assertTrue(attributes.contains(ClaveAttributeMapper.FAMILY_NAME));
        assertTrue(attributes.contains(ClaveAttributeMapper.DATE_OF_BIRTH));
    }

    @Test
    public void testCustomConfig() {
        IdentityProviderModel model = new IdentityProviderModel();
        Map<String, String> configMap = new HashMap<>();
        configMap.put(ClaveIdentityProviderConfig.CLAVE_SP_TYPE, "private");
        configMap.put(ClaveIdentityProviderConfig.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_HIGH);
        configMap.put(ClaveIdentityProviderConfig.CLAVE_PROVIDER_NAME, "My Organization");
        configMap.put(ClaveIdentityProviderConfig.CLAVE_REQUESTED_ATTRIBUTES, "attr1, attr2 ,  attr3");
        model.setConfig(configMap);

        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(model);
        assertEquals("private", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_HIGH, config.getLoa());
        assertEquals("My Organization", config.getClaveProviderName());

        List<String> attributes = config.getRequestedAttributes();
        assertEquals(3, attributes.size());
        assertTrue(attributes.contains("attr1"));
        assertTrue(attributes.contains("attr2"));
        assertTrue(attributes.contains("attr3"));
    }
}
