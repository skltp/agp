# AGP - Aggregeringsplattform
 Projektet är byggd med Spring-boot och Apache Camel.<br/>
 Aggregeringsplattformen är en körbar applikation som är plugin baserad där varje plugin exponerar en ingång för ett specifikt tjänstekontrakt.
 
 Vid uppstart läser aggregeringsplattformen in alla pluginer i sin classpath och exponerar en ingång för pluginens tjänstekontrakt.  
 När en konsument anroper tjänsten som exponeras av pluginen sker:
 1.  Aggregeringsplattformen tar ut person Id ur inkommande anrop.
 2. EI anropas för att hämta alla producenter där personen har engagemang.
 3. Alla producenter anropas och svar inväntas.
 4. Svaren aggregeras till ett hopsatt svar som returneras till konsumenten.
 
Källkoden för aggregerande tjänster (plugins) finns i olika repon under https://github.com/skltp-aggregerandetjanster
    
 ## Moduler
### agp-application
Innehåller en körbar spring-boot applikation

### agp-core
Innehåller de interface som varje plugin måste implementera.

### agp-init
Används för att skapa en init-container, för användning tillsammans med Helm chart.

### agp-schemas
Innehåller wsdl scheman för anrop mot EI

### agp-test-core
Innehåller hjälpklasser för unittester till pluginer

### agp-test-service
En test implementation av en plugin. Denna används i integrationstester av plattformen.

### agp-teststub
Innehåller en mock plattform för:
- EI
- TAK

Innehåller även en grund för att skapa en mock plattform för varje plugin

## Bygga och köra AGP i lokal utvecklingsmiljö
För att bygga hela projektet och köra alla tester (i rotkatalogen):
```
mvn clean install
```
För att köra applikationen måste först teststub-komponenten startas:
```
cd agp-teststub
mvn spring-boot:run
```
Därefter kan själva applikationen startas (i en annan terminal):
```
cd agp-application
mvn spring-boot:run
```
Ovanstående kommandon kommer dock starta AGP utan några aggregerande tjänster (plugins).
För att starta AGP med aggregerande tjänster behöver man köra den byggda jar-filen enligt följande exempel:
```
cd agp-application/target
java -Dloader.path=/tmp/services/ -jar agp-application-4.1.0-SNAPSHOT-exec.jar
```
Parametern loader.path sätts alltså till en katalog där man lagt de aggregerande tjänster som skall startas.
Notera att det är artefakterna som slutar på _-all.jar_ som skall användas, t.ex. GetAggregatedRequestActivities-v2-main-2.0.1-all.jar

### Delade schemaklasser – bygg och driftsätt per tjänstedomän
Varje tjänsts schemamodul genererar JAXB-klasser med en mappning från namespace till paket, t.ex.
`urn:riv:clinicalprocess:healthcond:actoutcome:4` → `riv.clinicalprocess.healthcond.actoutcome.v4`.
Schemafilerna under `core_components` delas av alla tjänster i samma tjänstedomän, vilket gör att flera
plugins innehåller klasser (och XSD-resurser) med exakt samma namn. Alla plugins laddas i samma classloader,
så vid en namnkrock används den variant som råkar hittas först på `loader.path` – övriga ignoreras tyst.

**Därför gäller:** Alla aggregerande tjänster i samma tjänstedomän och major-version
(t.ex. alla `clinicalprocess:healthcond:actoutcome` v4) ska byggas om mot samma version av
tjänstedomänens schema och driftsättas tillsammans. Uppgradera aldrig en enskild tjänst i domänen
till en ny schemaversion utan att uppgradera övriga.

Vid uppstart kontrollerar AgP samtliga jar-filer på `loader.path`. Klasser (`.class`) och schemaresurser
(`.xsd`, `.wsdl`) som förekommer i flera jar-filer med olika innehåll loggas som `WARN` från
`se.skltp.aggregatingservices.startup.PluginConflictDetector`, grupperat per paket och med de
inblandade jar-filerna. En sådan varning innebär att tjänsterna i domänen inte är byggda tillsammans
och ska åtgärdas enligt ovan. Enskilda krockande filer loggas på `DEBUG`-nivå.

### Spring Boot 4 – att tänka på för plugins
Från och med version 4.3.0 bygger AGP på Spring Boot 4.1, Spring Framework 7, Apache Camel 4.22 och CXF 4.2.
- Alla aggregerande tjänster (plugins) ska byggas om mot den nya `agp-parent` innan de driftsätts med denna version,
  eftersom plugins och plattformen delar classloader.
- Plugins får inte läsa eller sätta den bokstavliga headern `"operationName"`. Använd `CxfConstants.OPERATION_NAME`
  (`CamelCxfOperationName`), eftersom Camel inte längre sätter den gamla headern.
- Tester i plugins ska använda `camel-test-spring-junit6` i stället för `camel-test-spring-junit5`.
- Camel döljer sedan 4.22 felmeddelanden i SOAP-fel från CXF-konsumenter som standard. AGP:s inkommande
  tjänster sätter `muteException=false`, så konsumenten får samma felorsak (t.ex. timeout eller fel från EI) som tidigare.

 ## Helm
Källkoden innehåller även Helm chart som kan användas som grund för konfiguration i Kubernetes.

 ## Dokumentation referenser
 - [Konfigurering]
 
 [//]: # (These are reference links used in the body of this note and get stripped out when the markdown processor does its job. There is no need to format nicely because it shouldn't be seen. Thanks SO - http://stackoverflow.com/questions/4823468/store-comments-in-markdown-syntax)
 
 
   [Konfigurering]: <doc/config/config.md>
