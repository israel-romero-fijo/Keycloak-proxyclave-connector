package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Arrays;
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

        // Robustness tests
        assertEquals("12345678Z", mapper.cleanDni("  esp/es/12345678z  "));
        assertEquals("12345678Z", mapper.cleanDni("es/es/12345678z"));
        assertEquals("X1234567L", mapper.cleanDni("esp/es/x1234567l"));

        assertNull(mapper.cleanDni(null));
        assertEquals("", mapper.cleanDni(""));
    }

    @Test
    public void testCleanDniMultiValue() {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();

        // The private method cleanValue is tested indirectly via the behavior of the mapper
        // but here we can check the logic if it were exposed or just by verifying the public cleanDni
        // works as expected which is the core of the transformation.

        List<String> rawValues = Arrays.asList("ESP/ES/12345678Z", "ES/ES/87654321X");
        List<String> cleanedValues = rawValues.stream().map(mapper::cleanDni).toList();

        assertEquals(2, cleanedValues.size());
        assertEquals("12345678Z", cleanedValues.get(0));
        assertEquals("87654321X", cleanedValues.get(1));
    }
}
