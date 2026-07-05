package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.models.IdentityProviderModel;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

public class ClaveIdentityProviderConfigTest {

    @Test
    public void testConfigGetters() {
        IdentityProviderModel model = new IdentityProviderModel();
        Map<String, String> configMap = model.getConfig();
        configMap.put(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "private");
        configMap.put(ClaveIdentityProviderFactory.CLAVE_LOA, "http://eidas.europa.eu/LoA/high");
        configMap.put(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES, "attr1, attr2 ,attr3");
        configMap.put(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME, "My Org");

        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(model);

        assertEquals("private", config.getSpType());
        assertEquals("http://eidas.europa.eu/LoA/high", config.getLoa());

        List<String> attrs = config.getRequestedAttributes();
        assertEquals(3, attrs.size());
        assertTrue(attrs.contains("attr1"));
        assertTrue(attrs.contains("attr2"));
        assertTrue(attrs.contains("attr3"));

        assertEquals("My Org", config.getClaveProviderName());
    }

    @Test
    public void testConfigDefaults() {
        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(new IdentityProviderModel());

        assertEquals("public", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_SUBSTANTIAL, config.getLoa());
        assertTrue(config.getRequestedAttributes().isEmpty());
        assertNull(config.getClaveProviderName());
    }
}
