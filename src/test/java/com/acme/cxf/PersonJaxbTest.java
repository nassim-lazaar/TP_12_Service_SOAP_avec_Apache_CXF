package com.acme.cxf;

import com.acme.cxf.model.Person;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Vérifie la sérialisation/désérialisation JAXB du POJO Person.
 */
class PersonJaxbTest {

    @Test
    void personShouldMarshalAndUnmarshal() throws Exception {
        JAXBContext context = JAXBContext.newInstance(Person.class);

        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);

        StringWriter writer = new StringWriter();
        marshaller.marshal(new Person("P-001", "Grace Hopper", 85), writer);
        String xml = writer.toString();

        assertTrue(xml.contains("<Person"));
        assertTrue(xml.contains("<id>P-001</id>"));
        assertTrue(xml.contains("<name>Grace Hopper</name>"));
        assertTrue(xml.contains("<age>85</age>"));

        Unmarshaller unmarshaller = context.createUnmarshaller();
        Person person = (Person) unmarshaller.unmarshal(new StringReader(xml));

        assertEquals("P-001", person.getId());
        assertEquals("Grace Hopper", person.getName());
        assertEquals(85, person.getAge());
    }
}
