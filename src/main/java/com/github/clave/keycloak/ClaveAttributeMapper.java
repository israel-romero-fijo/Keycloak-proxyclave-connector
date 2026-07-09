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
 * Custom attribute mapper for Cl@ve (Spanish Government SAML Gateway).
 * <p>
 * Extends the default SAML {@link UserAttributeMapper} to provide specific support for Cl@ve/eIDAS attributes,
 * including intelligent DNI extraction from eIDAS formatted identifiers.
 *
 * @author Jules
 * @since 1.3.0
 */
public class ClaveAttributeMapper extends UserAttributeMapper {

    public static final String PROVIDER_ID = "clave-user-attribute-mapper";
    public static final String CLAVE_EXTRACT_DNI = "clave.extract.dni";

    /** eIDAS PersonIdentifier URI */
    public static final String PERSON_IDENTIFIER = "http://eidas.europa.eu/attributes/naturalperson/PersonIdentifier";
    /** eIDAS CurrentGivenName URI */
    public static final String GIVEN_NAME = "http://eidas.europa.eu/attributes/naturalperson/CurrentGivenName";
    /** eIDAS CurrentFamilyName URI */
    public static final String FAMILY_NAME = "http://eidas.europa.eu/attributes/naturalperson/CurrentFamilyName";
    /** eIDAS DateOfBirth URI */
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

        // Also check in SAML_ASSERTION_ATTRIBUTES if present
        Map<String, List<String>> samlAttributes = (Map<String, List<String>>) context.getContextData().get("SAML_ASSERTION_ATTRIBUTES");
        if (samlAttributes != null && samlAttributes.containsKey(attributeName)) {
            List<String> values = samlAttributes.get(attributeName);
            if (values != null) {
                List<String> cleanedValues = values.stream()
                        .map(this::cleanDni)
                        .collect(Collectors.toList());
                samlAttributes.put(attributeName, cleanedValues);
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
     * Cleans eIDAS DNI prefixes from the provided string value.
     * <p>
     * eIDAS identifiers are typically prefixed with the country code and type,
     * e.g., "ESP/ES/12345678Z" or "ES/ES/X1234567Y".
     * This method removes these prefixes and returns the raw identifier, trimmed and uppercase.
     *
     * @param value the raw attribute value from Cl@ve
     * @return the cleaned identifier, or the original value if no known prefix is found
     */
    String cleanDni(String value) {
        if (value == null) {
            return null;
        }

        String cleaned = value.trim();
        String upper = cleaned.toUpperCase();

        if (upper.startsWith("ESP/ES/")) {
            return cleaned.substring(7).trim().toUpperCase();
        } else if (upper.startsWith("ES/ES/")) {
            return cleaned.substring(6).trim().toUpperCase();
        }

        return cleaned.toUpperCase();
    }
}
