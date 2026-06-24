package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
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

        assertEquals("12345678Z", mapper.cleanDni("ESP/ES/12345678Z"));
        assertEquals("12345678Z", mapper.cleanDni("ES/ES/12345678Z"));
        assertEquals("12345678Z", mapper.cleanDni("12345678Z"));
        assertEquals("ESP/12345678Z", mapper.cleanDni("ESP/12345678Z")); // Non-matching prefix
        assertNull(mapper.cleanDni(null));
    }
}
