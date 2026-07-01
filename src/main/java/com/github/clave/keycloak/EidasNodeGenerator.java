package com.github.clave.keycloak;

import org.keycloak.saml.SamlProtocolExtensionsAwareBuilder;
import org.keycloak.saml.common.exceptions.ProcessingException;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.util.List;

/**
 * Generates eIDAS SAML extensions for AuthnRequests.
 * <p>
 * This class implements the {@link org.keycloak.saml.SamlProtocolExtensionsAwareBuilder.NodeGenerator}
 * interface to inject eIDAS-specific XML elements into the SAML AuthnRequest extensions block.
 * Supported extensions include:
 * <ul>
 *     <li><b>SPType</b>: Defines if the Service Provider is public or private.</li>
 *     <li><b>RequestedAttributes</b>: Specifies the set of eIDAS attributes requested from the gateway.</li>
 * </ul>
 *
 * @see <a href="https://ec.europa.eu/cefdigital/wiki/display/EIDASCOMMUNITY/eIDAS+SAML+Message+Format">eIDAS SAML Message Format</a>
 */
public class EidasNodeGenerator implements SamlProtocolExtensionsAwareBuilder.NodeGenerator {

    private final String spType;
    private final List<String> requestedAttributes;

    /**
     * Namespace for eIDAS SAML extensions.
     */
    private static final String EIDAS_NS = "http://eidas.europa.eu/saml-extensions";

    /**
     * Constructs a new EidasNodeGenerator.
     *
     * @param spType The eIDAS Service Provider type (e.g., "public" or "private").
     * @param requestedAttributes The list of eIDAS attribute URIs to request.
     */
    public EidasNodeGenerator(String spType, List<String> requestedAttributes) {
        this.spType = spType;
        this.requestedAttributes = requestedAttributes;
    }

    /**
     * Writes the eIDAS extensions to the XML stream.
     *
     * @param writer The XML stream writer to use.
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
