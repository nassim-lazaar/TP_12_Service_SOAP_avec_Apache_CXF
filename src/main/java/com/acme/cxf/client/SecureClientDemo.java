package com.acme.cxf.client;

import com.acme.cxf.SecureServer;
import com.acme.cxf.api.HelloService;
import com.acme.cxf.model.Person;
import com.acme.cxf.security.UTPasswordCallback;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.ws.security.wss4j.WSS4JOutInterceptor;
import org.apache.wss4j.common.ConfigurationConstants;
import org.apache.wss4j.dom.WSConstants;

import java.util.HashMap;
import java.util.Map;

/**
 * Client Java qui ajoute un UsernameToken WS-Security dans le header SOAP.
 *
 * Usage : java com.acme.cxf.client.SecureClientDemo [port]   (port par défaut : 8080)
 */
public final class SecureClientDemo {

    private SecureClientDemo() {
    }

    public static HelloService createPort(int port, String user, String password) {
        String address = SecureServer.address(port);

        Map<String, Object> outProps = new HashMap<>();
        outProps.put(ConfigurationConstants.ACTION, ConfigurationConstants.USERNAME_TOKEN);
        outProps.put(ConfigurationConstants.USER, user);
        outProps.put(ConfigurationConstants.PASSWORD_TYPE, WSConstants.PW_TEXT);
        outProps.put(ConfigurationConstants.PW_CALLBACK_REF,
                new UTPasswordCallback(Map.of(user, password)));

        JaxWsProxyFactoryBean factory = new JaxWsProxyFactoryBean();
        factory.setServiceClass(HelloService.class);
        factory.setAddress(address);
        factory.getOutInterceptors().add(new WSS4JOutInterceptor(outProps));

        return (HelloService) factory.create();
    }

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;

        HelloService hello = createPort(port, SecureServer.USER, SecureServer.PASSWORD);
        System.out.println("Endpoint : " + ClientProxy.getClient(hello).getEndpoint().getEndpointInfo().getAddress());
        System.out.println(hello.sayHello("ClientSecurise"));

        Person person = hello.findPersonById("P-777");
        System.out.println(person.getId() + " - " + person.getName() + " (" + person.getAge() + " ans)");
    }
}
