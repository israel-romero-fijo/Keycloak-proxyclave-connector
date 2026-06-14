package com.github.clave.keycloak;

import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.broker.saml.mappers.UserAttributeMapper;
import org.keycloak.models.IdentityProviderMapperModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Custom attribute mapper for Cl@ve.
 * Extends the default SAML UserAttributeMapper to provide specific support for Cl@ve/eIDAS attributes.
 */
public class ClaveAttributeMapper extends UserAttributeMapper {

    public static final String PROVIDER_ID = "clave-user-attribute-mapper";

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
    public void preprocessFederatedIdentity(KeycloakSession session, RealmModel realm, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        processAttributes(mapperModel, context);
        super.preprocessFederatedIdentity(session, realm, mapperModel, context);
    }

    @Override
    public void updateBrokeredUser(KeycloakSession session, RealmModel realm, UserModel user, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        processAttributes(mapperModel, context);
        super.updateBrokeredUser(session, realm, user, mapperModel, context);
    }

    private void processAttributes(IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        String attributeName = mapperModel.getConfig().get(UserAttributeMapper.ATTRIBUTE_NAME);
        if (PERSON_IDENTIFIER.equals(attributeName)) {
            Object value = context.getContextData().get(attributeName);
            if (value != null) {
                Object processedValue = processDniValue(value, context);
                context.getContextData().put(attributeName, processedValue);
            }
        }
    }

    private Object processDniValue(Object value, BrokeredIdentityContext context) {
        if (value instanceof String) {
            return processDni((String) value, context);
        } else if (value instanceof List) {
            return ((List<?>) value).stream()
                    .map(item -> item instanceof String ? processDni((String) item, context) : item)
                    .collect(Collectors.toList());
        }
        return value;
    }

    private String processDni(String dni, BrokeredIdentityContext context) {
        String extractDniStr = context.getIdpConfig().getConfig().get(ClaveIdentityProviderFactory.CLAVE_EXTRACT_DNI);
        boolean extractDni = extractDniStr == null || Boolean.parseBoolean(extractDniStr);

        if (extractDni && dni != null) {
            // eIDAS PersonIdentifier format is often ESP/ES/DNI_NUMBER
            if (dni.startsWith("ESP/ES/")) {
                return dni.substring(7);
            }
        }
        return dni;
    }
}
