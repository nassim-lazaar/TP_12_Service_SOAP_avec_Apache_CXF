package com.acme.cxf;

import com.acme.cxf.api.HelloService;
import com.acme.cxf.model.Person;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test d'intégration du service SOAP non sécurisé :
 * démarrage d'un serveur CXF embarqué + appels via un proxy JAX-WS.
 */
class HelloServiceTest {

    private static org.apache.cxf.endpoint.Server server;
    private static String address;
    private static HelloService hello;

    @BeforeAll
    static void startServer() throws Exception {
        int port = TestPorts.findFreePort();
        address = Server.address(port);
        server = Server.create(port);

        JaxWsProxyFactoryBean factory = new JaxWsProxyFactoryBean();
        factory.setServiceClass(HelloService.class);
        factory.setAddress(address);
        hello = (HelloService) factory.create();
    }

    @AfterAll
    static void stopServer() {
        if (server != null) {
            server.stop();
        }
    }

    @Test
    void sayHelloShouldReturnGreeting() {
        assertEquals("Bonjour, Karim", hello.sayHello("Karim"));
    }

    @Test
    void sayHelloShouldHandleNullName() {
        assertEquals("Bonjour, inconnu", hello.sayHello(null));
    }

    @Test
    void findPersonShouldReturnJaxbSerializedPerson() {
        Person person = hello.findPersonById("P-777");

        assertNotNull(person);
        assertEquals("P-777", person.getId());
        assertEquals("Ada Lovelace", person.getName());
        assertEquals(36, person.getAge());
    }

    @Test
    void wsdlShouldExposeOperationsAndPersonType() throws Exception {
        URL wsdl = new URL(address + "?wsdl");
        String content;
        try (InputStream in = wsdl.openStream()) {
            content = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }

        assertTrue(content.contains("SayHello"), "Opération SayHello absente du WSDL");
        assertTrue(content.contains("FindPerson"), "Opération FindPerson absente du WSDL");
        assertTrue(content.contains("Person"), "Type Person absent du WSDL");
    }
}
