package com.acme.cxf.client;

import com.acme.cxf.api.HelloService;
import com.acme.cxf.model.Person;

import javax.xml.namespace.QName;
import jakarta.xml.ws.Service;
import java.net.URL;

/**
 * Client Java minimal consommant le service via le contrat WSDL (proxy JAX-WS).
 *
 * Usage : java com.acme.cxf.client.ClientDemo [port]   (port par défaut : 8080)
 */
public final class ClientDemo {

    public static final String NAMESPACE = "http://api.cxf.acme.com/";
    public static final String SERVICE_NAME = "HelloService";

    private ClientDemo() {
    }

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        URL wsdl = new URL("http://localhost:" + port + "/services/hello?wsdl");
        QName qname = new QName(NAMESPACE, SERVICE_NAME);

        Service service = Service.create(wsdl, qname);
        HelloService hello = service.getPort(HelloService.class);

        System.out.println(hello.sayHello("ClientJava"));

        Person person = hello.findPersonById("P-777");
        System.out.println(person.getId() + " - " + person.getName() + " (" + person.getAge() + " ans)");
    }
}
