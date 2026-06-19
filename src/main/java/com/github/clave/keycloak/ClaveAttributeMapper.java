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
        transformDniIfNeeded(mapperModel, context);
        super.preprocessFederatedIdentity(session, realm, mapperModel, context);
    }

    @Override
    public void updateBrokeredUser(KeycloakSession session, RealmModel realm, UserModel user, IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        transformDniIfNeeded(mapperModel, context);
        super.updateBrokeredUser(session, realm, user, mapperModel, context);
    }

    private void transformDniIfNeeded(IdentityProviderMapperModel mapperModel, BrokeredIdentityContext context) {
        if ("true".equalsIgnoreCase(mapperModel.getConfig().get(EXTRACT_DNI))) {
            String attributeName = mapperModel.getConfig().get(UserAttributeMapper.ATTRIBUTE_NAME);
            Object value = context.getContextData().get(attributeName);
            if (value instanceof String) {
                context.getContextData().put(attributeName, cleanDni((String) value));
            } else if (value instanceof List) {
                List<String> values = (List<String>) value;
                List<String> cleanedValues = new ArrayList<>();
                for (String v : values) {
                    cleanedValues.add(cleanDni(v));
                }
                context.getContextData().put(attributeName, cleanedValues);
            }
        }
    }

    String cleanDni(String value) {
        if (value != null && value.startsWith("ESP/ES/")) {
            return value.substring(7);
        }
        return value;
    }
}
