# Changelog

Alla noterbara ändringar för AGP (skltp-agp) dokumenteras här.

Formatet följer [Keep a Changelog](https://keepachangelog.com/) och projektet
använder semantisk versionering.

## Unreleased

### Changed

- NTU-1844: Uppdaterad till Spring Boot 4.1.3, Spring Framework 7.0.11, Apache Camel 4.22.3, CXF 4.2.3 och Jetty 12.1.
- NTU-1844: Hawtio bytt till `hawtio-springboot4` 5.3.0.
- NTU-1844: Jackson 3 (`tools.jackson`) används i AGP:s egen kod.
- NTU-1844: Testbibliotek bytt till `camel-test-spring-junit6` (JUnit 6).
- NTU-1844: Inkommande SOAP-tjänster sätter `muteException=false` så att konsumenter får samma felorsak i SOAP-fel som tidigare (Camel 4.22 döljer annars felmeddelandet).
- NTU-1844: Plugins måste byggas om mot nya `agp-parent` och använda `CxfConstants.OPERATION_NAME` i stället för headern `"operationName"`.

### Fixed

- NTU-1844: Hawtio-inloggning med extern användarfil fungerar med Hawtio 5 (systemegenskaperna sätts innan webbservern startar och Jetty 12:s rollklass `org.eclipse.jetty.security.jaas.JAASRole` används).
