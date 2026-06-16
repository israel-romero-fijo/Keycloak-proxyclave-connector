package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.models.IdentityProviderModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ClaveSAMLIdentityProviderConfigTest {

    @Test
    public void testGetRequestedAttributes() {
        IdentityProviderModel model = new IdentityProviderModel();
        Map<String, String> configMap = new HashMap<>();
        configMap.put(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES, " attr1 , attr2,,attr3 ");
        model.setConfig(configMap);

        ClaveSAMLIdentityProviderConfig config = new ClaveSAMLIdentityProviderConfig(model);
        List<String> attributes = config.getRequestedAttributes();

        assertEquals(3, attributes.size());
        assertEquals("attr1", attributes.get(0));
        assertEquals("attr2", attributes.get(1));
        assertEquals("attr3", attributes.get(2));
    }

    @Test
    public void testGetRequestedAttributesEmpty() {
        ClaveSAMLIdentityProviderConfig config = new ClaveSAMLIdentityProviderConfig(new IdentityProviderModel());
        assertTrue(config.getRequestedAttributes().isEmpty());
    }
}
