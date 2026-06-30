package com.github.clave.keycloak;

import org.keycloak.saml.SamlProtocolExtensionsAwareBuilder;
import org.keycloak.saml.common.exceptions.ProcessingException;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.util.List;

/**
 * Generates eIDAS SAML extensions for AuthnRequests.
 * <p>
 * This generator handles the injection of {@code <eidas:SPType>} and
 * {@code <eidas:RequestedAttributes>} into the SAML AuthnRequest extensions.
 *
 * @author Jules
 * @since 1.1.0
 */
public class EidasNodeGenerator implements SamlProtocolExtensionsAwareBuilder.NodeGenerator {

    private final String spType;
    private final List<String> requestedAttributes;

    private static final String EIDAS_NS = "http://eidas.europa.eu/saml-extensions";

    /**
     * Constructs a new EidasNodeGenerator.
     *
     * @param spType the service provider type (e.g., "public", "private")
     * @param requestedAttributes the list of requested eIDAS attribute URIs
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
