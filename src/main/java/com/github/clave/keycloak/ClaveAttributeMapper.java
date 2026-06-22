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

    // Key used by Keycloak SAML Identity Provider to store attributes in the context data
    private static final String SAML_ASSERTION_ATTRIBUTES = "SAML_ASSERTION_ATTRIBUTES";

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
        return "Import attributes from Cl@ve SAML assertions into user attributes or properties, with support for DNI cleaning.";
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties() {
        return super.getConfigProperties();
    }

    @Override
    public void preprocessFederatedIdentity(KeycloakSession session, RealmModel realm, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        cleanseAttributes(context);
        super.preprocessFederatedIdentity(session, realm, mapperModel, context);
    }

    @Override
    public void updateBrokeredUser(KeycloakSession session, RealmModel realm, UserModel user, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        cleanseAttributes(context);
        super.updateBrokeredUser(session, realm, user, mapperModel, context);
    }

    private void cleanseAttributes(BrokeredIdentityContext context) {
        ClaveSAMLIdentityProviderConfig config = new ClaveSAMLIdentityProviderConfig(context.getIdpConfig());
        if (config.isExtractDni()) {
            Object attrsObj = context.getContextData().get(SAML_ASSERTION_ATTRIBUTES);
            if (attrsObj instanceof Map) {
                Map<String, List<String>> attributes = (Map<String, List<String>>) attrsObj;
                for (Map.Entry<String, List<String>> entry : attributes.entrySet()) {
                    List<String> values = entry.getValue();
                    if (values != null) {
                        List<String> cleanedValues = new ArrayList<>();
                        for (String val : values) {
                            cleanedValues.add(cleanDni(val));
                        }
                        entry.setValue(cleanedValues);
                    }
                }
            }
        }
    }

    /**
     * Removes prefixes like "ESP/ES/" from eIDAS identifiers to extract the clean DNI/NIE.
     */
    String cleanDni(String val) {
        if (val == null) return null;
        if (val.contains("/")) {
            return val.substring(val.lastIndexOf("/") + 1);
        }
        return val;
    }
}
