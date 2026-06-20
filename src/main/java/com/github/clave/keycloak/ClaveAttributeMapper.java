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
 * Extends the default SAML UserAttributeMapper to provide specific support for Cl@ve/eIDAS attributes,
 * including intelligent DNI extraction.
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
        return "Import attributes from Cl@ve SAML assertions into user attributes or properties, with intelligent DNI cleaning.";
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
        String attributeName = mapperModel.getConfig().get(UserAttributeMapper.ATTRIBUTE_NAME);
        if (PERSON_IDENTIFIER.equals(attributeName) && isExtractDniEnabled(mapperModel)) {
            Object value = context.getContextData().get(attributeName);
            String cleanedValue = extractAndClean(value);
            if (cleanedValue != null) {
                context.getContextData().put(attributeName, cleanedValue);
            }
        }
        super.preprocessFederatedIdentity(session, realm, mapperModel, context);
    }

    @Override
    public void updateBrokeredUser(KeycloakSession session, RealmModel realm, UserModel user, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        String attributeName = mapperModel.getConfig().get(UserAttributeMapper.ATTRIBUTE_NAME);
        if (PERSON_IDENTIFIER.equals(attributeName) && isExtractDniEnabled(mapperModel)) {
            Object value = context.getContextData().get(attributeName);
            String cleanedValue = extractAndClean(value);
            if (cleanedValue != null) {
                context.getContextData().put(attributeName, cleanedValue);
            }
        }
        super.updateBrokeredUser(session, realm, user, mapperModel, context);
    }

    private String extractAndClean(Object value) {
        if (value == null) return null;
        if (value instanceof java.util.List) {
            java.util.List<?> list = (java.util.List<?>) value;
            if (list.isEmpty()) return null;
            value = list.get(0);
        }
        return cleanDni(value.toString());
    }

    private boolean isExtractDniEnabled(IdentityProviderMapperModel mapperModel) {
        return Boolean.parseBoolean(mapperModel.getConfig().get(EXTRACT_DNI));
    }

    /**
     * Cleans eIDAS person identifier to extract only the DNI/NIE.
     * e.g., "ESP/ES/12345678Z" -> "12345678Z"
     */
    String cleanDni(String eidasId) {
        if (eidasId == null) return null;
        if (eidasId.contains("/")) {
            return eidasId.substring(eidasId.lastIndexOf("/") + 1);
        }
        return eidasId;
    }
}
