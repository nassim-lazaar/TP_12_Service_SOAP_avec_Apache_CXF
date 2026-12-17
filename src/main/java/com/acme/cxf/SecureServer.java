package com.acme.cxf;

import com.acme.cxf.impl.HelloServiceImpl;
import com.acme.cxf.security.UTPasswordCallback;
import org.apache.cxf.endpoint.Server;
import org.apache.cxf.jaxws.JaxWsServerFactoryBean;
import org.apache.cxf.ws.security.wss4j.WSS4JInInterceptor;
import org.apache.wss4j.common.ConfigurationConstants;
import org.apache.wss4j.dom.WSConstants;

import java.util.HashMap;
import java.util.Map;

/**
 * Publie le même service SOAP, mais protégé par un UsernameToken WS-Security.
 *
 * Usage : java com.acme.cxf.SecureServer [port]   (port par défaut : 8080)
 *
 * Identifiants de démonstration : student / secret123
 */
public final class SecureServer {

    public static final int DEFAULT_PORT = 8080;
    public static final String USER = "student";
    public static final String PASSWORD = "secret123";
    public static final Map<String, String> USERS = Map.of(USER, PASSWORD);

    private SecureServer() {
    }

    public static Server create(int port) {
        String address = address(port);

        Map<String, Object> inProps = new HashMap<>();
        inProps.put(ConfigurationConstants.ACTION, ConfigurationConstants.USERNAME_TOKEN);
        inProps.put(ConfigurationConstants.PASSWORD_TYPE, WSConstants.PW_TEXT);
        inProps.put(ConfigurationConstants.PW_CALLBACK_REF, new UTPasswordCallback(USERS));

        JaxWsServerFactoryBean factory = new JaxWsServerFactoryBean();
        factory.setServiceClass(HelloServiceImpl.class);
        factory.setAddress(address);
        factory.getInInterceptors().add(new WSS4JInInterceptor(inProps));

        return factory.create();
    }

    public static String address(int port) {
        return "http://localhost:" + port + "/services/hello-secure";
    }

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        Server server = create(port);
        String address = address(port);

        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        System.out.println("Service SOAP sécurisé publié : " + address);
        System.out.println("WSDL                        : " + address + "?wsdl");
        System.out.println("Utilisateur                 : " + USER + " / " + PASSWORD);
    }
}
