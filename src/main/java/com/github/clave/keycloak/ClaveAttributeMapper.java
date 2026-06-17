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

/**
 * Custom attribute mapper for Cl@ve.
 * Extends the default SAML UserAttributeMapper to provide specific support for Cl@ve/eIDAS attributes.
 */
public class ClaveAttributeMapper extends UserAttributeMapper {

    public static final String PROVIDER_ID = "clave-user-attribute-mapper";
    public static final String EXTRACT_DNI = "clave.extract.dni";

    public static final String PERSON_IDENTIFIER = "http://eidas.europa.eu/attributes/naturalperson/PersonIdentifier";
    public static final String GIVEN_NAME = "http://eidas.europa.eu/attributes/naturalperson/CurrentGivenName";
    public static final String FAMILY_NAME = "http://eidas.europa.eu/attributes/naturalperson/CurrentFamilyName";
    public static final String DATE_OF_BIRTH = "http://eidas.europa.eu/attributes/naturalperson/DateOfBirth";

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
        return "Import attributes from Cl@ve SAML assertions into user attributes or properties.";
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties() {
        List<ProviderConfigProperty> properties = new ArrayList<>(super.getConfigProperties());
        ProviderConfigProperty property = new ProviderConfigProperty();
        property.setName(EXTRACT_DNI);
        property.setLabel("clave.extract.dni");
        property.setHelpText("clave.extract.dni.tooltip");
        property.setType(ProviderConfigProperty.BOOLEAN_TYPE);
        property.setDefaultValue("true");
        properties.add(property);
        return properties;
    }

    @Override
    public void preprocessFederatedIdentity(KeycloakSession session, RealmModel realm, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        String attributeName = mapperModel.getConfig().get(UserAttributeMapper.ATTRIBUTE_NAME);
        if (attributeName != null) {
            Object value = context.getContextData().get(attributeName);
            if (value != null) {
                Object processedValue = processValue(mapperModel, value);
                context.getContextData().put(attributeName, processedValue);
            }
        }
        super.preprocessFederatedIdentity(session, realm, mapperModel, context);
    }

    @Override
    public void updateBrokeredUser(KeycloakSession session, RealmModel realm, UserModel user, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        String attributeName = mapperModel.getConfig().get(UserAttributeMapper.ATTRIBUTE_NAME);
        if (attributeName != null) {
            Object value = context.getContextData().get(attributeName);
            if (value != null) {
                Object processedValue = processValue(mapperModel, value);
                context.getContextData().put(attributeName, processedValue);
            }
        }
        super.updateBrokeredUser(session, realm, user, mapperModel, context);
    }

    private Object processValue(IdentityProviderMapperModel mapperModel, Object value) {
        if ("true".equalsIgnoreCase(mapperModel.getConfig().get(EXTRACT_DNI))) {
            if (value instanceof String) {
                return extractDni((String) value);
            } else if (value instanceof List) {
                List<?> list = (List<?>) value;
                List<String> result = new ArrayList<>();
                for (Object item : list) {
                    if (item instanceof String) {
                        result.add(extractDni((String) item));
                    }
                }
                return result;
            }
        }
        return value;
    }

    private String extractDni(String value) {
        if (value == null) return null;
        // eIDAS DNI format: ESP/ES/12345678Z
        if (value.startsWith("ESP/ES/")) {
            return value.substring(7);
        }
        return value;
    }
}
