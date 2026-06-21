package com.github.clave.keycloak;

import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.broker.saml.mappers.UserAttributeMapper;
import org.keycloak.models.IdentityProviderMapperModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.provider.ProviderConfigProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Custom attribute mapper for Cl@ve.
 * Extends the default SAML UserAttributeMapper to provide specific support for Cl@ve/eIDAS attributes,
 * including intelligent DNI extraction.
 */
public class ClaveAttributeMapper extends UserAttributeMapper {

    public static final String PROVIDER_ID = "clave-user-attribute-mapper";
    public static final String EXTRACT_DNI = "clave.extract.dni";

    @Override
    public String[] getCompatibleProviders() {
        return new String[]{ClaveIdentityProviderFactory.PROVIDER_ID};
    }

    @Override
    public String getId() {
        return PROVIDER_ID;
    }

    @Override
    public String getDisplayCategory() {
        return "Attribute Importer";
    }

    @Override
    public String getDisplayType() {
        return "Cl@ve Attribute Importer";
    }

    @Override
    public String getHelpText() {
        return "Import attributes from Cl@ve SAML assertions into user attributes or properties, with support for intelligent DNI cleaning.";
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties() {
        List<ProviderConfigProperty> configProperties = new ArrayList<>(super.getConfigProperties());
        ProviderConfigProperty property = new ProviderConfigProperty();
        property.setName(EXTRACT_DNI);
        property.setLabel("clave.extract.dni");
        property.setHelpText("clave.extract.dni.tooltip");
        property.setType(ProviderConfigProperty.BOOLEAN_TYPE);
        property.setDefaultValue("true");
        configProperties.add(property);
        return configProperties;
    }

    @Override
    public void preprocessFederatedIdentity(KeycloakSession session, RealmModel realm, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        if (isExtractDniEnabled(mapperModel)) {
            cleanDniInContext(mapperModel, context);
        }
        super.preprocessFederatedIdentity(session, realm, mapperModel, context);
    }

    @Override
    public void updateBrokeredUser(KeycloakSession session, RealmModel realm, UserModel user, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        if (isExtractDniEnabled(mapperModel)) {
            cleanDniInContext(mapperModel, context);
        }
        super.updateBrokeredUser(session, realm, user, mapperModel, context);
    }

    private boolean isExtractDniEnabled(IdentityProviderMapperModel mapperModel) {
        return Boolean.parseBoolean(mapperModel.getConfig().get(EXTRACT_DNI));
    }

    private void cleanDniInContext(IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        String attributeName = mapperModel.getConfig().get(UserAttributeMapper.ATTRIBUTE_NAME);
        if (attributeName == null || attributeName.trim().isEmpty()) return;

        Object value = getAttributeValueFromContext(mapperModel, context);
        if (value instanceof String) {
            context.getContextData().put(attributeName, cleanDni((String) value));
        } else if (value instanceof List) {
            List<Object> values = (List<Object>) value;
            List<String> cleanedValues = new ArrayList<>();
            for (Object v : values) {
                if (v instanceof String) {
                    cleanedValues.add(cleanDni((String) v));
                }
            }
            context.getContextData().put(attributeName, cleanedValues);
        }
    }

    private Object getAttributeValueFromContext(IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        String attributeName = mapperModel.getConfig().get(UserAttributeMapper.ATTRIBUTE_NAME);
        Object value = context.getContextData().get(attributeName);
        if (value == null) {
            // SAMLEndpoint.SAML_ASSERTION_ATTRIBUTES is "SAML_ASSERTION_ATTRIBUTES"
            Map<String, List<String>> assertionAttributes = (Map<String, List<String>>) context.getContextData().get("SAML_ASSERTION_ATTRIBUTES");
            if (assertionAttributes != null) {
                value = assertionAttributes.get(attributeName);
            }
        }
        return value;
    }

    /**
     * Cleans the DNI/NIE from eIDAS format (e.g., ESP/ES/12345678Z to 12345678Z).
     */
    protected String cleanDni(String dni) {
        if (dni == null) return null;
        // eIDAS format for Spain is usually ESP/ES/XXXXXXXXX
        if (dni.startsWith("ESP/ES/")) {
            return dni.substring(7);
        }
        return dni;
    }
}
