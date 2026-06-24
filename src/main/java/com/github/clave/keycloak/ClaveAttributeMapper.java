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
    public static final String CLAVE_EXTRACT_DNI = "clave.extract.dni";

    // Standard eIDAS URIs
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
    public List<ProviderConfigProperty> getConfigProperties() {
        List<ProviderConfigProperty> properties = new ArrayList<>(super.getConfigProperties());
        ProviderConfigProperty property = new ProviderConfigProperty();
        property.setName(CLAVE_EXTRACT_DNI);
        property.setLabel("clave.extract.dni");
        property.setHelpText("clave.extract.dni.tooltip");
        property.setType(ProviderConfigProperty.BOOLEAN_TYPE);
        property.setDefaultValue("true");
        properties.add(property);
        return properties;
    }

    @Override
    public void preprocessFederatedIdentity(KeycloakSession session, RealmModel realm, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        if (Boolean.parseBoolean(mapperModel.getConfig().get(CLAVE_EXTRACT_DNI))) {
            cleanDniAttribute(context);
        }
        super.preprocessFederatedIdentity(session, realm, mapperModel, context);
    }

    @Override
    public void updateBrokeredUser(KeycloakSession session, RealmModel realm, UserModel user, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        if (Boolean.parseBoolean(mapperModel.getConfig().get(CLAVE_EXTRACT_DNI))) {
            cleanDniAttribute(context);
        }
        super.updateBrokeredUser(session, realm, user, mapperModel, context);
    }

    private void cleanDniAttribute(BrokeredIdentityContext context) {
        Map<String, Object> attributes = (Map<String, Object>) context.getContextData().get("SAML_ASSERTION_ATTRIBUTES");
        if (attributes != null && attributes.containsKey(PERSON_IDENTIFIER)) {
            Object value = attributes.get(PERSON_IDENTIFIER);
            String cleaned = null;
            if (value instanceof List) {
                List<String> list = (List<String>) value;
                if (!list.isEmpty()) {
                    cleaned = cleanDni(list.get(0));
                }
            } else if (value instanceof String) {
                cleaned = cleanDni((String) value);
            }

            if (cleaned != null) {
                // Re-inject for base mapper in BOTH places to be safe
                attributes.put(PERSON_IDENTIFIER, cleaned);
                context.getContextData().put(PERSON_IDENTIFIER, cleaned);
            }
        }
    }

    String cleanDni(String eidasId) {
        if (eidasId == null) return null;
        // Cl@ve/eIDAS identifiers usually come as ESP/ES/12345678Z or ES/ES/12345678Z
        if (eidasId.startsWith("ESP/ES/")) {
            return eidasId.substring(7);
        } else if (eidasId.startsWith("ES/ES/")) {
            return eidasId.substring(6);
        }
        return eidasId;
    }
}
