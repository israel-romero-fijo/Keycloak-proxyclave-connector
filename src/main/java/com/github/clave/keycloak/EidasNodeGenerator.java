package com.github.clave.keycloak;

import org.keycloak.saml.SamlProtocolExtensionsAwareBuilder;
import org.keycloak.saml.common.exceptions.ProcessingException;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.util.List;

/**
 * Generates eIDAS SAML extensions for AuthnRequests.
 * <p>
 * This generator injects the {@code eidas:SPType} and {@code eidas:RequestedAttributes}
 * extensions into the SAML AuthnRequest, as required by Cl@ve 2.0.
 *
 * @author Jules
 * @since 1.3.0
 */
public class EidasNodeGenerator implements SamlProtocolExtensionsAwareBuilder.NodeGenerator {

    private final String spType;
    private final List<String> requestedAttributes;

    private static final String EIDAS_NS = "http://eidas.europa.eu/saml-extensions";

    /**
     * Creates a new generator for eIDAS extensions.
     *
     * @param spType the service provider type (usually "public" or "private")
     * @param requestedAttributes the list of URIs for attributes to request
     */
    public EidasNodeGenerator(String spType, List<String> requestedAttributes) {
        this.spType = spType;
        this.requestedAttributes = requestedAttributes;
    }

    @Override
    public void write(XMLStreamWriter writer) throws ProcessingException {
        try {
            if (spType != null && !spType.isEmpty()) {
                writer.writeStartElement("eidas", "SPType", EIDAS_NS);
                writer.writeNamespace("eidas", EIDAS_NS);
                writer.writeCharacters(spType);
                writer.writeEndElement();
            }

            if (requestedAttributes != null && !requestedAttributes.isEmpty()) {
                writer.writeStartElement("eidas", "RequestedAttributes", EIDAS_NS);
                writer.writeNamespace("eidas", EIDAS_NS);

                for (String attr : requestedAttributes) {
                    writer.writeStartElement("eidas", "RequestedAttribute", EIDAS_NS);
                    // Explicitly declare namespace on child elements for maximum compatibility
                    writer.writeNamespace("eidas", EIDAS_NS);
                    writer.writeAttribute("Name", attr);
                    writer.writeAttribute("NameFormat", "urn:oasis:names:tc:SAML:2.0:attrname-format:uri");
                    writer.writeAttribute("isRequired", "true");
                    writer.writeEndElement();
                }

                writer.writeEndElement();
            }
        } catch (XMLStreamException e) {
            throw new ProcessingException(e);
        }
    }
}
