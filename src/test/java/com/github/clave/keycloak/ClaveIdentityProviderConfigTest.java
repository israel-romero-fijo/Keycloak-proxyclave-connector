package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.models.IdentityProviderModel;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ClaveIdentityProviderConfigTest {

    @Test
    public void testDefaultValues() {
        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(new IdentityProviderModel());
        assertEquals("public", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_SUBSTANTIAL, config.getLoa());
        assertTrue(config.getRequestedAttributes().isEmpty());
        assertEquals("Cl@ve", config.getProviderName());
    }

    @Test
    public void testCustomValues() {
        IdentityProviderModel model = new IdentityProviderModel();
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "private");
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_HIGH);
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES, "attr1, attr2 ,, attr3 ");
        model.getConfig().put(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME, "Custom Provider");

        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig(model);
        assertEquals("private", config.getSpType());
        assertEquals(ClaveIdentityProviderFactory.LOA_HIGH, config.getLoa());

        List<String> attributes = config.getRequestedAttributes();
        assertEquals(3, attributes.size());
        assertEquals("attr1", attributes.get(0));
        assertEquals("attr2", attributes.get(1));
        assertEquals("attr3", attributes.get(2));

        assertEquals("Custom Provider", config.getProviderName());
    }
}
