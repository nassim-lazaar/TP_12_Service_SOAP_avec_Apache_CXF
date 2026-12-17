# TP 12 — Service SOAP avec Apache CXF

**JAX-WS · JAXB · WSDL · WS-Security (UsernameToken)**

Projet Maven « code-first » qui construit, publie, teste et sécurise un service SOAP avec Apache CXF 4.x (Jakarta EE), puis le consomme avec un client Java et avec SoapUI.

---

## 1. Livrables

| Livrable | Emplacement |
|---|---|
| Code du service SOAP | `src/main/java/com/acme/cxf/api`, `impl`, `model` |
| Serveur CXF embarqué (non sécurisé) | `src/main/java/com/acme/cxf/Server.java` |
| Endpoint sécurisé WS-Security | `src/main/java/com/acme/cxf/SecureServer.java`, `security/UTPasswordCallback.java` |
| Clients Java | `src/main/java/com/acme/cxf/client` |
| Tests JUnit 5 (dont intégration) | `src/test/java/com/acme/cxf` |
| WSDL versionné | `wsdl/hello-v1.wsdl`, `wsdl/hello-secure-v1.wsdl` |
| Projet SoapUI | `soapui/tp12-soap-cxf-soapui-project.xml` |
| Mini-rapport | `docs/RAPPORT.md` |

---

## 2. Architecture et flux

```
Client (SoapUI / Java JAX-WS)
        │  SOAP/HTTP  +  header WS-Security (UsernameToken)
        ▼
Apache CXF Runtime (bus)
  ├─ Transport HTTP Jetty
  ├─ Interceptors IN  (WSS4J : validation du token)
  ├─ Routage JAX-WS   (@WebService, @WebMethod)
  ├─ JAXB Unmarshal   (XML → POJO Person)
  ├─ HelloServiceImpl (logique métier)
  ├─ JAXB Marshal     (POJO → XML)
  ├─ Interceptors OUT (WSS4J : signature/chiffrement si activés)
  └─ WSDL exposé automatiquement sur ?wsdl (contrat)
```

Le code métier (`HelloServiceImpl`) ne contient aucune logique SOAP ni cryptographique : le contrat est porté par l'interface JAX-WS, la sérialisation par JAXB, la sécurité par WSS4J.

---

## 3. Structure du projet

```
TP_12_Service_SOAP_avec_Apache_CXF/
├── pom.xml
├── README.md
├── docs/
│   └── RAPPORT.md
├── wsdl/
│   ├── hello-v1.wsdl
│   ├── hello-secure-v1.wsdl
│   └── README.md
├── soapui/
│   └── tp12-soap-cxf-soapui-project.xml
└── src/
    ├── main/java/com/acme/cxf/
    │   ├── Server.java
    │   ├── SecureServer.java
    │   ├── api/HelloService.java
    │   ├── impl/HelloServiceImpl.java
    │   ├── model/Person.java
    │   ├── security/UTPasswordCallback.java
    │   └── client/
    │       ├── ClientDemo.java
    │       └── SecureClientDemo.java
    └── test/java/com/acme/cxf/
        ├── TestPorts.java
        ├── HelloServiceTest.java
        ├── SecureHelloServiceTest.java
        └── PersonJaxbTest.java
```

---

## 4. Pré-requis

- Java 17 (testé avec Temurin 17.0.19)
- Maven 3.8+ (ou Maven intégré à IntelliJ IDEA)
- SoapUI 5.x
- Port 8080 libre (les tests utilisent des ports aléatoires)

---

## 5. Construire et tester

```bash
mvn clean test
```

Résultat attendu : **8 tests, 0 échec** (contrat, JAXB, endpoint sécurisé).

```bash
mvn -DskipTests package
```

---

## 6. Lancer le service

### 6.1 Endpoint non sécurisé

```bash
mvn exec:java -Dexec.mainClass=com.acme.cxf.Server
```

- Endpoint : <http://localhost:8080/services/hello>
- WSDL : <http://localhost:8080/services/hello?wsdl>

### 6.2 Endpoint sécurisé

```bash
mvn exec:java -Dexec.mainClass=com.acme.cxf.SecureServer
```

- Endpoint : <http://localhost:8080/services/hello-secure>
- WSDL : <http://localhost:8080/services/hello-secure?wsdl>
- Identifiants de démonstration : `student` / `secret123`

> Les deux serveurs utilisent le port 8080 par défaut : les lancer séparément, ou passer un port différent en argument (`Server 8080`, `SecureServer 8081`). `exec:java` transmet les arguments avec `-Dexec.args="8081"`.

---

## 7. Le contrat WSDL

Le WSDL généré par CXF contient les sections attendues :

| Section | Contenu dans ce TP |
|---|---|
| `types` | Schéma XSD : `SayHello`, `FindPerson`, `Person` (générés depuis JAXB) |
| `messages` | `SayHello`, `SayHelloResponse`, `FindPerson`, `FindPersonResponse` |
| `portType` | `HelloService` avec les opérations `SayHello` et `FindPerson` |
| `binding` | `HelloServiceSoapBinding`, SOAP 1.1 / document / literal |
| `service` / `port` | `HelloService` / `HelloServicePort` + adresse HTTP |

Le WSDL est **versionné** dans `wsdl/hello-v1.wsdl` et `wsdl/hello-secure-v1.wsdl` (voir `wsdl/README.md` pour la procédure de capture).

---

## 8. Tester avec SoapUI

1. Ouvrir le fichier `soapui/tp12-soap-cxf-soapui-project.xml` (ou *Import Project*).
2. Démarrer `Server` puis `SecureServer` (ou un seul à la fois et adapter le port).
3. Requêtes disponibles :
   - `FindPerson - plain` → réponse avec `Person` (id `P-777`, Ada Lovelace, 36 ans)
   - `SayHello - plain (Karim)` → `Bonjour, Karim`
   - `FindPerson - secure (UsernameToken)` → succès avec le token
   - `SayHello - secure (UsernameToken)` → `Bonjour, Etudiant`
   - `SayHello - secure SANS token (doit echouer)` → SOAP Fault de sécurité
4. La configuration WS-Security est déjà incluse dans les requêtes sécurisées : UsernameToken, `student` / `secret123`, type `PasswordText`.

Pour tester le WSDL sécurisé directement dans SoapUI : créer un nouveau projet SOAP avec l'URL `http://localhost:8080/services/hello-secure?wsdl`, puis ajouter le UsernameToken dans l'onglet *WS-Security* de la requête.

**Résultat sans token** : le serveur renvoie un `soap:Fault` (« A security error was encountered when verifying the message »), ce qui est le comportement attendu.

---

## 9. Clients Java

Démarrer le serveur correspondant dans un premier terminal, puis lancer le client :

```bash
# Service non sécurisé (proxy construit depuis le WSDL)
mvn exec:java -Dexec.mainClass=com.acme.cxf.client.ClientDemo

# Service sécurisé (proxy + WSS4JOutInterceptor)
mvn exec:java -Dexec.mainClass=com.acme.cxf.client.SecureClientDemo
```

Sortie attendue :

```
Bonjour, ClientJava
P-777 - Ada Lovelace (36 ans)

Bonjour, ClientSecurise
P-777 - Ada Lovelace (36 ans)
```

- `ClientDemo` utilise `jakarta.xml.ws.Service` + `QName` : le contrat WSDL pilote la création du proxy.
- `SecureClientDemo` utilise `JaxWsProxyFactoryBean` et ajoute un `WSS4JOutInterceptor` qui insère le `UsernameToken` dans le header SOAP.

---

## 10. WS-Security : détails d'implémentation

Côté serveur (`SecureServer`) :

```java
inProps.put(ConfigurationConstants.ACTION, ConfigurationConstants.USERNAME_TOKEN);
inProps.put(ConfigurationConstants.PASSWORD_TYPE, WSConstants.PW_TEXT);
inProps.put(ConfigurationConstants.PW_CALLBACK_REF, new UTPasswordCallback(USERS));
factory.getInInterceptors().add(new WSS4JInInterceptor(inProps));
```

Côté client (`SecureClientDemo`) :

```java
outProps.put(ConfigurationConstants.ACTION, ConfigurationConstants.USERNAME_TOKEN);
outProps.put(ConfigurationConstants.USER, user);
outProps.put(ConfigurationConstants.PASSWORD_TYPE, WSConstants.PW_TEXT);
outProps.put(ConfigurationConstants.PW_CALLBACK_REF, new UTPasswordCallback(Map.of(user, password)));
factory.getOutInterceptors().add(new WSS4JOutInterceptor(outProps));
```

`UTPasswordCallback` implémente `CallbackHandler` : il fournit le mot de passe attendu pour l'utilisateur reçu, et rejette les identifiants inconnus.

> `cxf-rt-ws-security` est déclaré avec une exclusion sur `org.ehcache:ehcache` : cet artefact tire un ancien JAXB (`2.3.0-b170127.1453`) dont les POM référencent des dépôts `java.net` bloqués par Maven 3.8+. Ehcache n'est pas nécessaire pour UsernameToken.

---

## 11. Tests automatisés

| Test | Vérification |
|---|---|
| `HelloServiceTest.sayHelloShouldReturnGreeting` | `Bonjour, Karim` |
| `HelloServiceTest.sayHelloShouldHandleNullName` | `Bonjour, inconnu` |
| `HelloServiceTest.findPersonShouldReturnJaxbSerializedPerson` | objet `Person` complet via SOAP/JAXB |
| `HelloServiceTest.wsdlShouldExposeOperationsAndPersonType` | WSDL accessible, opérations et type `Person` présents |
| `PersonJaxbTest.personShouldMarshalAndUnmarshal` | aller-retour XML ⇄ POJO |
| `SecureHelloServiceTest.validUsernameTokenShouldBeAccepted` | token valide accepté |
| `SecureHelloServiceTest.missingUsernameTokenShouldBeRejected` | `WebServiceException` / SOAP Fault |
| `SecureHelloServiceTest.wrongPasswordShouldBeRejected` | `WebServiceException` / SOAP Fault |

---

## 12. UDDI (culture SOA)

UDDI est un registre « publier – trouver – lier » : on y publiait la description d'un service et l'URL de son WSDL, le client découvrant ensuite le contrat. Il est aujourd'hui très peu utilisé (annuaires de services remplacés par les plateformes de découverte, API gateways, registres de microservices), mais il illustre le rôle central du WSDL comme contrat d'interopérabilité.

---

## 13. Dépannage

| Symptôme | Cause / solution |
|---|---|
| `mvn` non reconnu | Utiliser le Maven intégré à l'IDE, ou ajouter Maven au `PATH`. |
| WSDL introuvable | Vérifier l'URL exacte (`/services/hello?wsdl` vs `/services/hello-secure?wsdl`) et que le serveur écoute. |
| `jakarta.*` introuvable | Aligner les versions : CXF 4.x = Jakarta ; CXF 3.x = `javax.*`. |
| `Port 8080 already in use` | Changer de port (`Server 8081`) ou libérer le port. |
| UsernameToken rejeté | Vérifier `passwordType` (Text vs Digest), l'utilisateur et le mot de passe. |
| Dépendances `java.net` bloquées | L'exclusion d'ehcache dans le `pom.xml` évite ce cas ; ne pas la retirer sans raison. |
| Fault sans détail | Activer les logs CXF/WSS4J en DEBUG et inspecter l'onglet *Raw* de SoapUI. |

---

## 14. Bonnes pratiques / aller plus loin

- **HTTPS obligatoire** avec `PasswordText` ; préférer `PasswordDigest` en production.
- Ajouter la **signature** (`Signature`) et le **chiffrement** (`Encryption`) des éléments sensibles via WSS4J et un keystore.
- Déclarer la sécurité dans une **WS-Policy** du WSDL (approche contract-first).
- Passer à un déploiement **Spring Boot** (`cxf-spring-boot-starter-jaxws`) et externaliser les identifiants.
- Automatiser les scénarios SoapUI avec `testrunner` dans un pipeline CI, en complément des tests JUnit.
- Pour un vrai contrat stable : passer en **contract-first** (WSDL maître + `wsdl2java`).

---

## 15. Checklist de validation

- [x] WSDL accessible et parsable (versionné dans `wsdl/`).
- [x] `SayHello` et `FindPerson` fonctionnels (SoapUI + client Java + JUnit).
- [x] `Person` correctement sérialisé/désérialisé par JAXB.
- [x] Endpoint sécurisé : refus sans token, succès avec `student` / `secret123`, refus avec mauvais mot de passe.
- [x] Packages organisés : `api`, `impl`, `model`, `security`, `client`.
- [x] Projet SoapUI prêt à l'emploi avec requêtes plain/secure.
