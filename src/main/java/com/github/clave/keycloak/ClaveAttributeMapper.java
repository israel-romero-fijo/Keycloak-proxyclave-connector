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
 * Extends the default SAML UserAttributeMapper to provide specific support for Cl@ve/eIDAS attributes,
 * including intelligent DNI extraction.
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
        return "Import attributes from Cl@ve SAML assertions into user attributes or properties, with optional DNI extraction.";
    }

    @Override
    public void preprocessFederatedIdentity(KeycloakSession session, RealmModel realm, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        cleanContextAttributes(mapperModel, context);
        super.preprocessFederatedIdentity(session, realm, mapperModel, context);
    }

    @Override
    public void updateBrokeredUser(KeycloakSession session, RealmModel realm, UserModel user, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        cleanContextAttributes(mapperModel, context);
        super.updateBrokeredUser(session, realm, user, mapperModel, context);
    }

    private void cleanContextAttributes(IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        boolean extractDni = Boolean.parseBoolean(mapperModel.getConfig().get(CLAVE_EXTRACT_DNI));
        if (!extractDni) return;

        // The SAML attributes are stored in the context data
        // Keycloak SAML provider stores them in a Map under "SAML_ASSERTION_ATTRIBUTES"
        Map<String, List<String>> attributes = (Map<String, List<String>>) context.getContextData().get("SAML_ASSERTION_ATTRIBUTES");
        if (attributes != null) {
            for (Map.Entry<String, List<String>> entry : attributes.entrySet()) {
                if (entry.getValue() != null) {
                    List<String> cleanedValues = entry.getValue().stream()
                            .map(this::cleanDni)
                            .collect(Collectors.toList());
                    entry.setValue(cleanedValues);
                }
            }
        }
    }

    /**
     * Removes the "ESP/ES/" or "ES/ES/" prefix from DNI values if present.
     */
    String cleanDni(String value) {
        if (value == null) return null;
        if (value.startsWith("ESP/ES/")) {
            return value.substring(7);
        } else if (value.startsWith("ES/ES/")) {
            return value.substring(6);
        }
        return value;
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
}
