package com.github.clave.keycloak;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.broker.saml.mappers.UserAttributeMapper;
import org.keycloak.models.IdentityProviderMapperModel;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ClaveAttributeMapperTest {

    private ClaveAttributeMapper mapper;

    @BeforeEach
    public void setUp() {
        mapper = new ClaveAttributeMapper();
    }

    @Test
    public void testCleanDni() {
        assertEquals("12345678Z", mapper.cleanDni("ESP/ES/12345678Z"));
        assertEquals("12345678Z", mapper.cleanDni("ES/ES/12345678Z"));
        assertEquals("12345678Z", mapper.cleanDni("12345678Z"));
        assertEquals("12345678Z", mapper.cleanDni("  ESP/ES/12345678Z  "));
        assertNull(mapper.cleanDni(null));
        assertEquals("", mapper.cleanDni("   "));
    }

    @Test
    public void testPreprocessFederatedIdentityWithDniExtraction() {
        IdentityProviderMapperModel mapperModel = new IdentityProviderMapperModel();
        Map<String, String> config = new HashMap<>();
        config.put(UserAttributeMapper.ATTRIBUTE_NAME, "dni");
        config.put(ClaveAttributeMapper.CLAVE_EXTRACT_DNI, "true");
        mapperModel.setConfig(config);

        BrokeredIdentityContext context = new BrokeredIdentityContext("user-id");
        context.getContextData().put("dni", "ESP/ES/12345678Z");

        Map<String, List<String>> samlAttributes = new HashMap<>();
        samlAttributes.put("dni", Arrays.asList("ESP/ES/12345678Z"));
        context.getContextData().put("SAML_ASSERTION_ATTRIBUTES", samlAttributes);

        mapper.preprocessFederatedIdentity(null, null, mapperModel, context);

        assertEquals("12345678Z", context.getContextData().get("dni"));
        List<String> cleanedSamlValues = ((Map<String, List<String>>) context.getContextData().get("SAML_ASSERTION_ATTRIBUTES")).get("dni");
        assertEquals("12345678Z", cleanedSamlValues.get(0));
    }

    @Test
    public void testMultiValuedAttributeExtraction() {
        IdentityProviderMapperModel mapperModel = new IdentityProviderMapperModel();
        Map<String, String> config = new HashMap<>();
        config.put(UserAttributeMapper.ATTRIBUTE_NAME, "multi");
        config.put(ClaveAttributeMapper.CLAVE_EXTRACT_DNI, "true");
        mapperModel.setConfig(config);

        BrokeredIdentityContext context = new BrokeredIdentityContext("user-id");
        context.getContextData().put("multi", Arrays.asList("ESP/ES/1", "ES/ES/2", "3"));

        mapper.preprocessFederatedIdentity(null, null, mapperModel, context);

        List<String> values = (List<String>) context.getContextData().get("multi");
        assertEquals(3, values.size());
        assertEquals("1", values.get(0));
        assertEquals("2", values.get(1));
        assertEquals("3", values.get(2));
    }
}
