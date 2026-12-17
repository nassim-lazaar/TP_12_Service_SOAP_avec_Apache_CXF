# WSDL versionnés

| Fichier | Endpoint source | Version | Date de capture |
|---|---|---|---|
| `hello-v1.wsdl` | `http://localhost:8080/services/hello?wsdl` | 1.0 | 2026-12-10 |
| `hello-secure-v1.wsdl` | `http://localhost:8080/services/hello-secure?wsdl` | 1.0 | 2026-12-10 |

Le WSDL est généré automatiquement par CXF (approche code-first). Ces copies servent de **contrat versionné** : elles permettent de vérifier l'évolution du service et de régénérer des clients/stubs (`wsdl2java`) même sans serveur démarré.

## Procédure de capture

1. Démarrer le serveur :
   ```bash
   mvn exec:java -Dexec.mainClass=com.acme.cxf.Server
   ```
2. Télécharger le WSDL :
   ```bash
   curl -o wsdl/hello-v1.wsdl "http://localhost:8080/services/hello?wsdl"
   ```
3. Pour l'endpoint sécurisé, démarrer `SecureServer` et exécuter :
   ```bash
   curl -o wsdl/hello-secure-v1.wsdl "http://localhost:8080/services/hello-secure?wsdl"
   ```
4. En cas de changement de contrat, incrémenter la version (`hello-v2.wsdl`) et documenter la modification.

## Points de contrôle du contrat

- `types` : `SayHello`, `FindPerson`, `Person`
- `messages` : requêtes et réponses des deux opérations
- `portType` : `HelloService`
- `binding` : `HelloServiceSoapBinding` (SOAP 1.1, document/literal)
- `service` : `HelloService` / port `HelloServicePort` + adresse HTTP
