# TP 12 — Service SOAP avec Apache CXF

Service SOAP Java 17 construit en **code-first** avec **Apache CXF** (JAX-WS + JAXB), complété par un endpoint sécurisé **WS-Security / UsernameToken**, un client Java et un projet SoapUI.

## Contenu

- Service `HelloService` : opérations `SayHello` et `FindPerson`
- Modèle `Person` sérialisé en XML avec JAXB
- Endpoint public : `http://localhost:8080/services/hello?wsdl`
- Endpoint sécurisé : `http://localhost:8080/services/hello-secure?wsdl`
- Clients Java : `ClientDemo` et `SecureClientDemo`
- Tests JUnit 5 (service, JAXB, sécurité)
- WSDL versionnés et projet SoapUI prêts à l'emploi

## Démarrage rapide

```bash
# Compilation + tests
mvn clean test

# Serveur non sécurisé
mvn exec:java -Dexec.mainClass=com.acme.cxf.Server

# Serveur sécurisé (sur un autre terminal / port)
mvn exec:java -Dexec.mainClass=com.acme.cxf.SecureServer -Dexec.args="8081"

# Clients
mvn exec:java -Dexec.mainClass=com.acme.cxf.client.ClientDemo
mvn exec:java -Dexec.mainClass=com.acme.cxf.client.SecureClientDemo -Dexec.args="8081"
```

Identifiants de démonstration WS-Security : `student` / `secret123`.

## Documentation

- [Rapport détaillé](docs/RAPPORT.md)
- [WSDL versionnés](wsdl/README.md)
- [Projet SoapUI](soapui/tp12-soap-cxf-soapui-project.xml)

## Validation

```text
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```
