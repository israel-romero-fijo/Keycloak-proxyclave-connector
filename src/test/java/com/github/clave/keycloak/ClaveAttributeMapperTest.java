package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.broker.saml.mappers.UserAttributeMapper;
import org.keycloak.models.IdentityProviderMapperModel;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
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
    public void testDniExtractionEnabled() {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();
        IdentityProviderMapperModel model = new IdentityProviderMapperModel();
        Map<String, String> config = new HashMap<>();
        config.put(ClaveAttributeMapper.EXTRACT_DNI, "true");
        config.put(UserAttributeMapper.ATTRIBUTE_NAME, "personId");
        model.setConfig(config);

        BrokeredIdentityContext context = new BrokeredIdentityContext("id");
        context.getContextData().put("personId", "ESP/ES/12345678Z");

        mapper.preprocessFederatedIdentity(null, null, model, context);

        assertEquals("12345678Z", context.getContextData().get("personId"));
    }

    @Test
    public void testDniExtractionDisabled() {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();
        IdentityProviderMapperModel model = new IdentityProviderMapperModel();
        Map<String, String> config = new HashMap<>();
        config.put(ClaveAttributeMapper.EXTRACT_DNI, "false");
        config.put(UserAttributeMapper.ATTRIBUTE_NAME, "personId");
        model.setConfig(config);

        BrokeredIdentityContext context = new BrokeredIdentityContext("id");
        context.getContextData().put("personId", "ESP/ES/12345678Z");

        mapper.preprocessFederatedIdentity(null, null, model, context);

        assertEquals("ESP/ES/12345678Z", context.getContextData().get("personId"));
    }

    @Test
    public void testDniExtractionList() {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();
        IdentityProviderMapperModel model = new IdentityProviderMapperModel();
        Map<String, String> config = new HashMap<>();
        config.put(ClaveAttributeMapper.EXTRACT_DNI, "true");
        config.put(UserAttributeMapper.ATTRIBUTE_NAME, "personId");
        model.setConfig(config);

        BrokeredIdentityContext context = new BrokeredIdentityContext("id");
        context.getContextData().put("personId", Arrays.asList("ESP/ES/12345678Z", "ESP/ES/87654321X"));

        mapper.preprocessFederatedIdentity(null, null, model, context);

        List<String> results = (List<String>) context.getContextData().get("personId");
        assertEquals("12345678Z", results.get(0));
        assertEquals("87654321X", results.get(1));
    }
}
