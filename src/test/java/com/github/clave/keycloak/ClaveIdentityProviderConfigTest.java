package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.models.IdentityProviderModel;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ClaveIdentityProviderConfigTest {

    @Test
    public void testConfigDefaults() {
        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig();

        assertEquals("public", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_SUBSTANTIAL, config.getLoa());
        assertTrue(config.getRequestedAttributes().isEmpty()); // No model, so empty
    }

    @Test
    public void testConfigFromModel() {
        IdentityProviderModel model = new IdentityProviderModel();
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "private");
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_HIGH);
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES, "attr1, attr2 ,, attr3");
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME, "Test Org");

        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(model);

        assertEquals("private", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_HIGH, config.getLoa());
        List<String> attrs = config.getRequestedAttributes();
        assertEquals(3, attrs.size());
        assertEquals("attr1", attrs.get(0));
        assertEquals("attr2", attrs.get(1));
        assertEquals("attr3", attrs.get(2));
        assertEquals("Test Org", config.getClaveProviderName());
    }
}
