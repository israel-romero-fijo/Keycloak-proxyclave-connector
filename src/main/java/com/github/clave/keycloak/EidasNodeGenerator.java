package com.github.clave.keycloak;

import org.keycloak.saml.SamlProtocolExtensionsAwareBuilder;
import org.keycloak.saml.common.exceptions.ProcessingException;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.util.List;

/**
 * Generates eIDAS SAML extensions for AuthnRequests.
 * Supports SPType and RequestedAttributes.
 */
public class EidasNodeGenerator implements SamlProtocolExtensionsAwareBuilder.NodeGenerator {

    private final String spType;
    private final List<String> requestedAttributes;

    private static final String EIDAS_NS = "http://eidas.europa.eu/saml-extensions";

    /**
     * Constructs the generator with the specified eIDAS parameters.
     *
     * @param spType The Service Provider type (e.g., "public", "private").
     * @param requestedAttributes List of attribute URIs to request.
     */
    public EidasNodeGenerator(String spType, List<String> requestedAttributes) {
        this.spType = spType;
        this.requestedAttributes = requestedAttributes;
    }

    /**
     * Writes the eIDAS extensions to the SAML request.
     *
     * @param writer XMLStreamWriter to write the extensions.
     * @throws ProcessingException If an error occurs during XML generation.
     */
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
