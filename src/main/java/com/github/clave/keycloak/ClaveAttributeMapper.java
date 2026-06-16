package com.github.clave.keycloak;

import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.broker.saml.mappers.UserAttributeMapper;
import org.keycloak.models.IdentityProviderMapperModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;

import org.keycloak.provider.ProviderConfigProperty;
import org.keycloak.provider.ProviderConfigurationBuilder;

import java.util.List;

/**
 * Custom attribute mapper for Cl@ve.
 * Extends the default SAML UserAttributeMapper to provide specific support for Cl@ve/eIDAS attributes.
 */
public class ClaveAttributeMapper extends UserAttributeMapper {

    public static final String PROVIDER_ID = "clave-user-attribute-mapper";
    public static final String CLAVE_EXTRACT_DNI = "clave.extract.dni";

    // Standard eIDAS attributes
    public static final String PERSON_IDENTIFIER = "http://eidas.europa.eu/attributes/naturalperson/PersonIdentifier";
    public static final String GIVEN_NAME = "http://eidas.europa.eu/attributes/naturalperson/CurrentGivenName";
    public static final String FAMILY_NAME = "http://eidas.europa.eu/attributes/naturalperson/CurrentFamilyName";
    public static final String DATE_OF_BIRTH = "http://eidas.europa.eu/attributes/naturalperson/DateOfBirth";

    @Override
    public String[] getCompatibleProviders() {
        return new String[]{ClaveIdentityProviderFactory.PROVIDER_ID};
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties() {
        List<ProviderConfigProperty> properties = super.getConfigProperties();

        properties.addAll(ProviderConfigurationBuilder.create()
                .property()
                .name(CLAVE_EXTRACT_DNI)
                .label("clave.extract.dni")
                .helpText("clave.extract.dni.tooltip")
                .type(ProviderConfigProperty.BOOLEAN_TYPE)
                .defaultValue("false")
                .add()
                .build());

        return properties;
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
        return "Import attributes from Cl@ve SAML assertions into user attributes or properties. Includes Intelligent DNI Extraction.";
    }

    @Override
    public void preprocessFederatedIdentity(KeycloakSession session, RealmModel realm, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        super.preprocessFederatedIdentity(session, realm, mapperModel, context);
        extractDniIfRequired(mapperModel, context);
    }

    @Override
    public void updateBrokeredUser(KeycloakSession session, RealmModel realm, UserModel user, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        super.updateBrokeredUser(session, realm, user, mapperModel, context);
        extractDniIfRequired(mapperModel, context);
    }

    private void extractDniIfRequired(IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        String extractDni = mapperModel.getConfig().get(CLAVE_EXTRACT_DNI);
        if (Boolean.parseBoolean(extractDni)) {
            String attributeName = mapperModel.getConfig().get(UserAttributeMapper.ATTRIBUTE_NAME);
            if (attributeName != null) {
                Object value = context.getContextData().get(attributeName);
                if (value != null) {
                    String processedValue = processDniValue(value);
                    if (processedValue != null) {
                        String userAttributeName = mapperModel.getConfig().get(UserAttributeMapper.USER_ATTRIBUTE);
                        context.setUserAttribute(userAttributeName, processedValue);
                    }
                }
            }
        }
    }

    private String processDniValue(Object value) {
        String originalValue = null;
        if (value instanceof String) {
            originalValue = (String) value;
        } else if (value instanceof List && !((List<?>) value).isEmpty()) {
            originalValue = ((List<?>) value).get(0).toString();
        }

        if (originalValue != null) {
            // Intelligent DNI Extraction: Removes eIDAS prefixes like "ESP/ES/12345678Z" -> "12345678Z"
            if (originalValue.contains("/")) {
                String[] parts = originalValue.split("/");
                return parts[parts.length - 1];
            }
            return originalValue;
        }
        return null;
    }
}
