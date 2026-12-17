package com.acme.cxf;

import com.acme.cxf.api.HelloService;
import com.acme.cxf.client.SecureClientDemo;
import org.apache.cxf.endpoint.Server;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.xml.ws.WebServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test d'intégration de l'endpoint sécurisé WS-Security (UsernameToken).
 */
class SecureHelloServiceTest {

    private static Server server;
    private static int port;

    @BeforeAll
    static void startServer() throws Exception {
        port = TestPorts.findFreePort();
        server = SecureServer.create(port);
    }

    @AfterAll
    static void stopServer() {
        if (server != null) {
            server.stop();
        }
    }

    @Test
    void validUsernameTokenShouldBeAccepted() {
        HelloService hello = SecureClientDemo.createPort(port, SecureServer.USER, SecureServer.PASSWORD);
        assertEquals("Bonjour, Secure", hello.sayHello("Secure"));
    }

    @Test
    void missingUsernameTokenShouldBeRejected() {
        JaxWsProxyFactoryBean factory = new JaxWsProxyFactoryBean();
        factory.setServiceClass(HelloService.class);
        factory.setAddress(SecureServer.address(port));
        HelloService hello = (HelloService) factory.create();

        assertThrows(WebServiceException.class, () -> hello.sayHello("Anonyme"));
    }

    @Test
    void wrongPasswordShouldBeRejected() {
        HelloService hello = SecureClientDemo.createPort(port, SecureServer.USER, "mauvais-mot-de-passe");

        assertThrows(WebServiceException.class, () -> hello.sayHello("Intrus"));
    }
}
