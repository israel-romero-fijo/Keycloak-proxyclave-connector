package com.github.clave.keycloak;

import org.keycloak.saml.SamlProtocolExtensionsAwareBuilder;
import org.keycloak.saml.common.exceptions.ProcessingException;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.util.List;

/**
 * Generates eIDAS SAML extensions for AuthnRequests.
 * <p>
 * Supports {@code SPType} and {@code RequestedAttributes} according to eIDAS technical specifications.
 *
 * @author Jules
 * @since 1.0.0
 */
public class EidasNodeGenerator implements SamlProtocolExtensionsAwareBuilder.NodeGenerator {

    private final String spType;
    private final List<String> requestedAttributes;

    private static final String EIDAS_NS = "http://eidas.europa.eu/saml-extensions";

    /**
     * Constructs a new generator.
     *
     * @param spType             the eIDAS SP Type (public or private).
     * @param requestedAttributes list of attribute URIs to request.
     */
    public EidasNodeGenerator(String spType, List<String> requestedAttributes) {
        this.spType = spType;
        this.requestedAttributes = requestedAttributes;
    }

    @Override
    public void write(XMLStreamWriter writer) throws ProcessingException {
        try {
            // Write eidas:SPType
            if (spType != null && !spType.isEmpty()) {
                writer.writeStartElement("eidas", "SPType", EIDAS_NS);
                writer.writeNamespace("eidas", EIDAS_NS);
                writer.writeCharacters(spType);
                writer.writeEndElement();
            }

            // Write eidas:RequestedAttributes
            if (requestedAttributes != null && !requestedAttributes.isEmpty()) {
                writer.writeStartElement("eidas", "RequestedAttributes", EIDAS_NS);
                writer.writeNamespace("eidas", EIDAS_NS);

                for (String attr : requestedAttributes) {
                    if (attr == null || attr.trim().isEmpty()) continue;

                    writer.writeStartElement("eidas", "RequestedAttribute", EIDAS_NS);
                    writer.writeAttribute("Name", attr.trim());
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
