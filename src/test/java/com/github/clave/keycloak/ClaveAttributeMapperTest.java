package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.broker.saml.mappers.UserAttributeMapper;
import org.keycloak.models.IdentityProviderMapperModel;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ClaveAttributeMapperTest {

    @Test
    public void testMapperMetadata() {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();
        assertEquals(ClaveAttributeMapper.PROVIDER_ID, mapper.getId());
        assertEquals("Attribute Importer", mapper.getDisplayCategory());
        assertArrayEquals(new String[]{ClaveIdentityProviderFactory.PROVIDER_ID}, mapper.getCompatibleProviders());
    }

    @Test
    public void testCleanDni() {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();

        assertEquals("12345678A", mapper.cleanDni("ESP/ES/12345678A"));
        assertEquals("12345678A", mapper.cleanDni("12345678A"));
        assertNull(mapper.cleanDni(null));
        assertEquals("", mapper.cleanDni(""));
    }
}
