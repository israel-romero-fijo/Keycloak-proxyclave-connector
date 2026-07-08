package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.models.IdentityProviderModel;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ClaveIdentityProviderConfigTest {

    @Test
    public void testGetSpType() {
        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig();

        assertEquals("public", config.getSpType());

        config.getConfig().put(ClaveIdentityProviderFactory.CLAVE_SP_TYPE, "private");
        assertEquals("private", config.getSpType());
    }

    @Test
    public void testGetLoa() {
        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig();

        assertEquals(ClaveIdentityProviderFactory.LOA_SUBSTANTIAL, config.getLoa());

        config.getConfig().put(ClaveIdentityProviderFactory.CLAVE_LOA, ClaveIdentityProviderFactory.LOA_HIGH);
        assertEquals(ClaveIdentityProviderFactory.LOA_HIGH, config.getLoa());
    }

    @Test
    public void testGetRequestedAttributes() {
        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig();

        assertTrue(config.getRequestedAttributes().isEmpty());

        config.getConfig().put(ClaveIdentityProviderFactory.CLAVE_REQUESTED_ATTRIBUTES, " attr1 , , attr2 ");
        List<String> attrs = config.getRequestedAttributes();
        assertEquals(2, attrs.size());
        assertEquals("attr1", attrs.get(0));
        assertEquals("attr2", attrs.get(1));
    }

    @Test
    public void testGetProviderName() {
        ClaveIdentityProviderConfig config = new ClaveIdentityProviderConfig();

        assertNull(config.getProviderName());

        config.getConfig().put(ClaveIdentityProviderFactory.CLAVE_PROVIDER_NAME, "My Organization");
        assertEquals("My Organization", config.getProviderName());
    }
}
