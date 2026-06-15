package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.broker.saml.SAMLEndpoint;
import org.keycloak.models.IdentityProviderModel;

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
    public void testDniCleaning() {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();
        BrokeredIdentityContext context = new BrokeredIdentityContext("user1");
        context.getContextData().put(ClaveAttributeMapper.PERSON_IDENTIFIER, "ESP/ES/12345678Z");

        mapper.transformAttributes(context);

        assertEquals("12345678Z", context.getContextData().get(ClaveAttributeMapper.PERSON_IDENTIFIER));
    }

    @Test
    public void testDniCleaningNoPrefix() {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();
        BrokeredIdentityContext context = new BrokeredIdentityContext("user1");
        context.getContextData().put(ClaveAttributeMapper.PERSON_IDENTIFIER, "12345678Z");

        mapper.transformAttributes(context);

        assertEquals("12345678Z", context.getContextData().get(ClaveAttributeMapper.PERSON_IDENTIFIER));
    }
}
