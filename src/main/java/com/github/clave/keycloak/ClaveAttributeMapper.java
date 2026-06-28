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
import java.util.stream.Collectors;

/**
 * Custom attribute mapper for Cl@ve.
 * <p>
 * This mapper extends the default {@link UserAttributeMapper} to provide specialized
 * support for eIDAS attributes, specifically including an "Intelligent DNI Extraction"
 * feature that cleans eIDAS-specific prefixes from identity identifiers.
 */
public class ClaveAttributeMapper extends UserAttributeMapper {

    public static final String PROVIDER_ID = "clave-user-attribute-mapper";
    public static final String CLAVE_EXTRACT_DNI = "clave.extract.dni";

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
        return "Import attributes from Cl@ve SAML assertions into user attributes or properties, with optional DNI cleaning.";
    }

    /**
     * Returns the configuration properties for the mapper, adding the DNI extraction toggle.
     *
     * @return the list of configuration properties.
     */
    @Override
    public List<ProviderConfigProperty> getConfigProperties() {
        List<ProviderConfigProperty> configProperties = new ArrayList<>(super.getConfigProperties());

        ProviderConfigProperty property = new ProviderConfigProperty();
        property.setName(CLAVE_EXTRACT_DNI);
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
            cleanContextAttributes(mapperModel, context);
        }
        super.preprocessFederatedIdentity(session, realm, mapperModel, context);
    }

    @Override
    public void updateBrokeredUser(KeycloakSession session, RealmModel realm, UserModel user, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        if (isExtractDniEnabled(mapperModel)) {
            cleanContextAttributes(mapperModel, context);
        }
        super.updateBrokeredUser(session, realm, user, mapperModel, context);
    }

    private boolean isExtractDniEnabled(IdentityProviderMapperModel mapperModel) {
        return Boolean.parseBoolean(mapperModel.getConfig().get(CLAVE_EXTRACT_DNI));
    }

    private void cleanContextAttributes(IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        String attributeName = mapperModel.getConfig().get(UserAttributeMapper.ATTRIBUTE_NAME);
        if (attributeName == null || attributeName.isEmpty()) {
            return;
        }

        Object value = context.getContextData().get(attributeName);
        if (value != null) {
            context.getContextData().put(attributeName, cleanValue(value));
        }

        // Keycloak SAML provider stores attributes in SAML_ASSERTION_ATTRIBUTES map
        Object samlAttributesObj = context.getContextData().get("SAML_ASSERTION_ATTRIBUTES");
        if (samlAttributesObj instanceof Map) {
            Map<String, List<String>> samlAttributes = (Map<String, List<String>>) samlAttributesObj;
            if (samlAttributes.containsKey(attributeName)) {
                List<String> values = samlAttributes.get(attributeName);
                if (values != null) {
                    List<String> cleanedValues = values.stream()
                            .map(this::cleanDni)
                            .collect(Collectors.toList());
                    samlAttributes.put(attributeName, cleanedValues);
                }
            }
        }
    }

    private Object cleanValue(Object value) {
        if (value instanceof String) {
            return cleanDni((String) value);
        } else if (value instanceof List) {
            return ((List<?>) value).stream()
                    .map(v -> v instanceof String ? cleanDni((String) v) : v)
                    .collect(Collectors.toList());
        }
        return value;
    }

    /**
     * Cleans eIDAS DNI prefixes.
     * eIDAS format is often ESP/ES/12345678Z or ES/ES/12345678Z.
     * Logic is robust against null values, whitespace, case-insensitivity and multiple prefixes.
     */
    String cleanDni(String value) {
        if (value == null) return null;
        String cleaned = value.trim();
        if (cleaned.isEmpty()) return cleaned;

        // Common eIDAS prefixes (case-insensitive)
        String[] prefixes = {"ESP/ES/", "ES/ES/", "ESP/", "ES/"};
        for (String prefix : prefixes) {
            if (cleaned.toUpperCase().startsWith(prefix)) {
                return cleaned.substring(prefix.length()).trim();
            }
        }
        return cleaned;
    }
}
