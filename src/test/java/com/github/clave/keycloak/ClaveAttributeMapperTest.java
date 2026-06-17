package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.models.IdentityProviderMapperModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.broker.saml.mappers.UserAttributeMapper;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class ClaveAttributeMapperTest {

    @Test
    public void testExtractDni() {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();

        KeycloakSession session = Mockito.mock(KeycloakSession.class);
        RealmModel realm = Mockito.mock(RealmModel.class);
        IdentityProviderMapperModel mapperModel = new IdentityProviderMapperModel();
        Map<String, String> config = new HashMap<>();
        config.put(UserAttributeMapper.ATTRIBUTE_NAME, "document");
        config.put(ClaveAttributeMapper.EXTRACT_DNI, "true");
        mapperModel.setConfig(config);

        BrokeredIdentityContext context = new BrokeredIdentityContext("id");
        context.getContextData().put("document", "ESP/ES/12345678Z");

        mapper.preprocessFederatedIdentity(session, realm, mapperModel, context);

        assertEquals("12345678Z", context.getContextData().get("document"));
    }

    @Test
    public void testExtractDniList() {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();

        KeycloakSession session = Mockito.mock(KeycloakSession.class);
        RealmModel realm = Mockito.mock(RealmModel.class);
        IdentityProviderMapperModel mapperModel = new IdentityProviderMapperModel();
        Map<String, String> config = new HashMap<>();
        config.put(UserAttributeMapper.ATTRIBUTE_NAME, "document");
        config.put(ClaveAttributeMapper.EXTRACT_DNI, "true");
        mapperModel.setConfig(config);

        BrokeredIdentityContext context = new BrokeredIdentityContext("id");
        List<String> docs = new ArrayList<>();
        docs.add("ESP/ES/12345678Z");
        context.getContextData().put("document", docs);

        mapper.preprocessFederatedIdentity(session, realm, mapperModel, context);

        List<String> result = (List<String>) context.getContextData().get("document");
        assertEquals("12345678Z", result.get(0));
    }
}
