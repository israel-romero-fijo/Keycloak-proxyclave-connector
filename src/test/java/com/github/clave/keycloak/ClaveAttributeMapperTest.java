package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import java.util.List;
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

        // Standard eIDAS formats
        assertEquals("12345678Z", mapper.cleanDni("ESP/ES/12345678Z"));
        assertEquals("12345678Z", mapper.cleanDni("ES/ES/12345678Z"));

        // Case insensitivity
        assertEquals("12345678Z", mapper.cleanDni("esp/es/12345678z"));
        assertEquals("X1234567L", mapper.cleanDni("es/es/x1234567l"));

        // Whitespace handling
        assertEquals("12345678Z", mapper.cleanDni("  ESP/ES/12345678Z  "));
        assertEquals("12345678Z", mapper.cleanDni("  12345678z  "));

        // No prefix
        assertEquals("12345678Z", mapper.cleanDni("12345678Z"));

        // Edge cases
        assertNull(mapper.cleanDni(null));
        assertEquals("", mapper.cleanDni(""));
        assertEquals("SHORT", mapper.cleanDni("short"));
    }
}
