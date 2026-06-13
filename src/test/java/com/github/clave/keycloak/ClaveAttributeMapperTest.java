package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.broker.provider.BrokeredIdentityContext;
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
    public void testDniExtraction() {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();
        IdentityProviderMapperModel mapperModel = new IdentityProviderMapperModel();
        Map<String, String> config = new HashMap<>();
        config.put("attribute.name", ClaveAttributeMapper.PERSON_IDENTIFIER);
        config.put(ClaveIdentityProviderFactory.CLAVE_EXTRACT_DNI, "true");
        mapperModel.setConfig(config);

        BrokeredIdentityContext context = new BrokeredIdentityContext("user123");
        context.setId("id123");
        context.getContextData().put("id123." + ClaveAttributeMapper.PERSON_IDENTIFIER, "ESP/ES/12345678Z");

        mapper.preprocessFederatedIdentity(null, null, mapperModel, context);

        assertEquals("12345678Z", context.getContextData().get("id123." + ClaveAttributeMapper.PERSON_IDENTIFIER));
    }
}
