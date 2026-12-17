package com.acme.cxf;

import com.acme.cxf.impl.HelloServiceImpl;
import org.apache.cxf.jaxws.JaxWsServerFactoryBean;

/**
 * Publie le service SOAP non sécurisé sur un serveur HTTP embarqué (Jetty).
 *
 * Usage : java com.acme.cxf.Server [port]   (port par défaut : 8080)
 */
public final class Server {

    public static final int DEFAULT_PORT = 8080;

    private Server() {
    }

    public static org.apache.cxf.endpoint.Server create(int port) {
        String address = address(port);
        JaxWsServerFactoryBean factory = new JaxWsServerFactoryBean();
        factory.setServiceClass(HelloServiceImpl.class);
        factory.setAddress(address);
        return factory.create();
    }

    public static String address(int port) {
        return "http://localhost:" + port + "/services/hello";
    }

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        org.apache.cxf.endpoint.Server server = create(port);
        String address = address(port);

        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        System.out.println("Service SOAP publié : " + address);
        System.out.println("WSDL               : " + address + "?wsdl");
    }
}
