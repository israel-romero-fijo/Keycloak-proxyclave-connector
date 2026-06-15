package com.github.clave.keycloak;

import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.broker.saml.mappers.UserAttributeMapper;
import org.keycloak.models.IdentityProviderMapperModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;

import java.util.List;

/**
 * Custom attribute mapper for Cl@ve.
 * Extends the default SAML UserAttributeMapper to provide specific support for Cl@ve/eIDAS attributes,
 * including intelligent DNI extraction.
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
        return "Import attributes from Cl@ve SAML assertions into user attributes or properties with DNI cleaning support.";
    }

    @Override
    public void preprocessFederatedIdentity(KeycloakSession session, RealmModel realm, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        transformAttributes(context);
        super.preprocessFederatedIdentity(session, realm, mapperModel, context);
    }

    @Override
    public void updateBrokeredUser(KeycloakSession session, RealmModel realm, UserModel user, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        transformAttributes(context);
        super.updateBrokeredUser(session, realm, user, mapperModel, context);
    }

    /**
     * Cleans eIDAS attributes, specifically the PersonIdentifier (DNI).
     * eIDAS sends DNI as 'ESP/ES/12345678Z'. This method extracts just '12345678Z'.
     */
    protected void transformAttributes(BrokeredIdentityContext context) {
        Object personIdentifier = context.getContextData().get(PERSON_IDENTIFIER);
        if (personIdentifier instanceof String) {
            String cleanDni = cleanDni((String) personIdentifier);
            context.getContextData().put(PERSON_IDENTIFIER, cleanDni);
        } else if (personIdentifier instanceof List) {
            List<String> list = (List<String>) personIdentifier;
            if (!list.isEmpty()) {
                context.getContextData().put(PERSON_IDENTIFIER, cleanDni(list.get(0)));
            }
        }
    }

    private String cleanDni(String dni) {
        if (dni == null) return null;
        if (dni.contains("/")) {
            String[] parts = dni.split("/");
            return parts[parts.length - 1];
        }
        return dni;
    }
}
