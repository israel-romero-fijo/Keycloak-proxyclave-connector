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

        assertEquals("12345678Z", mapper.cleanDni("ESP/ES/12345678Z"));
        assertEquals("12345678Z", mapper.cleanDni("ES/ES/12345678Z"));
        assertEquals("12345678Z", mapper.cleanDni("12345678Z"));
        assertNull(mapper.cleanDni(null));
        assertEquals("", mapper.cleanDni(""));
    }

    @Test
    public void testCleanDniRobustness() {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();

        // Case insensitivity
        assertEquals("12345678Z", mapper.cleanDni("esp/es/12345678z"));
        assertEquals("12345678Z", mapper.cleanDni("es/es/12345678z"));

        // Whitespace
        assertEquals("12345678Z", mapper.cleanDni("  ESP/ES/12345678Z  "));
        assertEquals("12345678Z", mapper.cleanDni("\t12345678Z\n"));

        // Non-prefixed
        assertEquals("Y1234567X", mapper.cleanDni("y1234567x"));
    }
}
