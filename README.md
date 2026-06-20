# Keycloak Cl@ve Connector

Este proyecto proporciona un conector profesional (Identity Provider) para Keycloak que facilita la integración con la pasarela **Cl@ve 2.0 / EIDAS** de la Administración General del Estado de España.

## Características Profesionales

- **SAML 2.0 Nativo**: Implementación robusta basada en los estándares SAML 2.0 de Keycloak.
- **Soporte Cl@ve 2.0 / eIDAS**: Inyección automática de extensiones `eidas:SPType` y `eidas:RequestedAttributes`.
- **Configuración de LoA**: Selección visual del Nivel de Aseguramiento (Low, Substantial, High).
- **Nombre de Proveedor (ProviderName)**: Personalización del nombre de la organización mostrado en la pasarela Cl@ve.
- **Extracción Inteligente de DNI**: Mapeador de atributos que limpia automáticamente los prefijos eIDAS (ej. `ESP/ES/12345678Z` -> `12345678Z`).
- **Internacionalización**: Interfaz administrativa completamente traducida al Español e Inglés.
- **Multibinding**: Soporte tanto para HTTP-Redirect como HTTP-POST en las solicitudes de autenticación.

## Requisitos

- Java 17+ (Compatible con Java 21)
- Maven 3.x
- Keycloak 24.x o superior

## Compilación e Instalación

Para generar el artefacto:

```bash
mvn clean package
```

1. Copia `target/keycloak-clave-connector-1.2.0-SNAPSHOT.jar` al directorio `providers/` de Keycloak.
2. Ejecuta `kc.sh build` (si usas Keycloak en modo optimizado).
3. Reinicia Keycloak.

## Configuración Detallada

### 1. Configuración del Proveedor (Cl@ve)
Al crear un nuevo Identity Provider de tipo **Cl@ve**, dispondrá de las siguientes opciones profesionales:

- **eIDAS SP Type**: `public` (por defecto) para administraciones o `private` para empresas.
- **eIDAS Level of Assurance**: Define el nivel de seguridad mínimo exigido.
- **Provider Name**: El nombre oficial de su servicio que aparecerá en la pantalla de Cl@ve.
- **Requested Attributes**: Lista de atributos eIDAS a solicitar (por defecto incluye PersonIdentifier, GivenName y FamilyName).

### 2. Mapeo de Atributos y DNI
Para extraer el DNI correctamente:
1. Vaya a la pestaña **Mappers** de su proveedor Cl@ve.
2. Añada un mapper de tipo **Cl@ve Attribute Importer**.
3. Seleccione el atributo `http://eidas.europa.eu/attributes/naturalperson/PersonIdentifier`.
4. Asegúrese de que la opción **Intelligent DNI Extraction** esté activada. Esto eliminará los prefijos de país y dejará solo el número de documento limpio.

## Desarrollo y Calidad

El proyecto mantiene altos estándares de calidad:
- **Pruebas Unitarias**: Suite completa con JUnit 5 y Mockito.
- **Logging Profesional**: Uso de JBoss Logging para trazabilidad compatible con Keycloak.
- **Seguridad**: Configuración por defecto de firmas RSA_SHA256 y políticas de NameID persistentes.

---
*Desarrollado para garantizar integraciones seguras, eficientes y conformes a los estándares de la administración pública española.*
