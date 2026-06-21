package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.broker.saml.mappers.UserAttributeMapper;
import org.keycloak.models.IdentityProviderMapperModel;
import java.util.HashMap;
import java.util.Map;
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
        assertEquals("12345678Z", mapper.cleanDni("12345678Z"));
        assertEquals("", mapper.cleanDni(""));
        assertNull(mapper.cleanDni(null));
    }

    @Test
    public void testCleanDniInContext() {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();
        IdentityProviderMapperModel mapperModel = new IdentityProviderMapperModel();
        Map<String, String> config = new HashMap<>();
        config.put(UserAttributeMapper.ATTRIBUTE_NAME, "my-dni");
        config.put(ClaveAttributeMapper.EXTRACT_DNI, "true");
        mapperModel.setConfig(config);

        BrokeredIdentityContext context = new BrokeredIdentityContext("user123");

        // Simulate Keycloak SAML nested structure
        Map<String, List<String>> assertionAttributes = new HashMap<>();
        assertionAttributes.put("my-dni", Arrays.asList("ESP/ES/12345678Z"));
        context.getContextData().put("SAML_ASSERTION_ATTRIBUTES", assertionAttributes);

        mapper.preprocessFederatedIdentity(null, null, mapperModel, context);

        Object result = context.getContextData().get("my-dni");
        assertTrue(result instanceof List);
        assertEquals("12345678Z", ((List<String>) result).get(0));
    }
}
