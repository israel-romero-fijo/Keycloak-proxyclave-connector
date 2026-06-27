package com.github.clave.keycloak;

import org.junit.jupiter.api.Test;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class EidasNodeGeneratorTest {

    @Test
    public void testEidasNodeGeneratorSPType() throws Exception {
        EidasNodeGenerator generator = new EidasNodeGenerator("public", Collections.emptyList());

        StringWriter stringWriter = new StringWriter();
        XMLStreamWriter xmlWriter = XMLOutputFactory.newInstance().createXMLStreamWriter(stringWriter);

        generator.write(xmlWriter);

        String xml = stringWriter.toString();
        assertTrue(xml.contains("eidas:SPType"));
        assertTrue(xml.contains(">public<"));
        assertTrue(xml.contains("http://eidas.europa.eu/saml-extensions"));
        assertFalse(xml.contains("eidas:RequestedAttributes"));
    }

    @Test
    public void testEidasNodeGeneratorFull() throws Exception {
        EidasNodeGenerator generator = new EidasNodeGenerator("private", Arrays.asList("attr1", "attr2"));

        StringWriter stringWriter = new StringWriter();
        XMLStreamWriter xmlWriter = XMLOutputFactory.newInstance().createXMLStreamWriter(stringWriter);

        generator.write(xmlWriter);

        String xml = stringWriter.toString();
        assertTrue(xml.contains(">private<"));
        assertTrue(xml.contains("eidas:RequestedAttributes"));
        assertTrue(xml.contains("Name=\"attr1\""));
        assertTrue(xml.contains("Name=\"attr2\""));
        assertTrue(xml.contains("isRequired=\"true\""));

        // Verify namespace is declared twice (once for SPType, once for RequestedAttributes)
        // because they are siblings and we need to ensure each has the namespace in scope
        int count = 0;
        int lastIndex = 0;
        while ((lastIndex = xml.indexOf("xmlns:eidas=\"http://eidas.europa.eu/saml-extensions\"", lastIndex)) != -1) {
            count++;
            lastIndex += 1;
        }
        assertTrue(count >= 2, "Namespace eidas should be declared on both SPType and RequestedAttributes");
    }
}
