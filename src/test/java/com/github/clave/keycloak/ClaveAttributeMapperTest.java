package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.broker.saml.mappers.UserAttributeMapper;
import org.keycloak.models.IdentityProviderMapperModel;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ClaveAttributeMapperTest {

    @Test
    public void testMapperMetadata() {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();
        assertEquals(ClaveAttributeMapper.PROVIDER_ID, mapper.getId());
        assertEquals("Attribute Importer", mapper.getDisplayCategory());
        assertArrayEquals(new String[]{ClaveIdentityProviderFactory.PROVIDER_ID}, mapper.getCompatibleProviders());
    }

    @Test
    public void testIntelligentDniExtraction() throws Exception {
        ClaveAttributeMapper mapper = new ClaveAttributeMapper();

        IdentityProviderMapperModel mapperModel = new IdentityProviderMapperModel();
        Map<String, String> config = new HashMap<>();
        config.put(ClaveAttributeMapper.CLAVE_EXTRACT_DNI, "true");
        config.put(UserAttributeMapper.ATTRIBUTE_NAME, "dni_attr");
        config.put(UserAttributeMapper.USER_ATTRIBUTE, "dni_profile");
        mapperModel.setConfig(config);

        BrokeredIdentityContext context = mock(BrokeredIdentityContext.class);
        Map<String, Object> contextData = new HashMap<>();
        contextData.put("dni_attr", "ESP/ES/12345678Z");
        when(context.getContextData()).thenReturn(contextData);

        // We need to use a spy to partially mock the mapper so we can avoid the super call if needed
        // Or we can just test the extraction logic directly if we made it protected/public
        // Given the NPE in super.preprocessFederatedIdentity, let's test a specialized version or use a spy
        ClaveAttributeMapper spyMapper = spy(mapper);
        // We can't easily skip the super call with Mockito for a specific method call while keeping other logic
        // But we can test the processDniValue logic if we made it accessible, or just mock what super needs.
        // Super needs an assertion in contextData SAML_ASSERTION
        contextData.put("SAML_ASSERTION", mock(org.keycloak.dom.saml.v2.assertion.AssertionType.class));

        spyMapper.preprocessFederatedIdentity(null, null, mapperModel, context);

        verify(context).setUserAttribute("dni_profile", "12345678Z");
    }
}
