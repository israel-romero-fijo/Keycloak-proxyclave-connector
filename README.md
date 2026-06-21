# Keycloak Cl@ve Connector

Este proyecto proporciona un conector profesional (Identity Provider) para Keycloak que facilita la integración con la pasarela **Cl@ve 2.0 / EIDAS** de la Administración General del Estado de España.

## Características Profesionales

- **Implementación SAML 2.0 Robusta**: Basada en los estándares oficiales de integración de Cl@ve 2.0.
- **Soporte eIDAS Nativo**: Inyección automática de extensiones `SPType` (Public/Private) y `RequestedAttributes` requeridas por el nodo eIDAS.
- **Nivel de Aseguramiento (LoA)**: Configuración sencilla del LoA solicitado (Low, Substantial, High) vía consola de administración.
- **ProviderName Personalizable**: Permite configurar el nombre de la organización que se muestra en la pasarela de Cl@ve.
- **Mapeo de Atributos Inteligente**:
  - **Limpieza de DNI**: Extracción automática del número de documento eliminando prefijos eIDAS (ej. `ESP/ES/12345678Z` -> `12345678Z`).
  - **Atributos Configurables**: Define qué atributos eIDAS solicitar en la petición de autenticación.
- **Internacionalización completa**: Mensajes y descripciones disponibles en Español e Inglés.
- **Seguridad por defecto**: Configurado con algoritmos de firma modernos (`RSA_SHA256`) y políticas de NameID persistentes.

## Requisitos

- Java 17+ (Compatible con Java 21)
- Maven 3.x
- Keycloak 24.x o superior

## Instalación y Compilación

Para generar el artefacto profesional:

```bash
mvn clean package
```

1. Copia `target/keycloak-clave-connector-1.2.0-SNAPSHOT.jar` al directorio `providers/` de Keycloak.
2. Ejecuta `kc.sh build`.
3. Inicia Keycloak.

## Configuración Detallada

### Parámetros del Proveedor de Identidad

Al crear un nuevo proveedor de tipo **Cl@ve**, dispondrás de las siguientes opciones profesionales:

- **eIDAS SP Type**:
  - `Public`: (Por defecto) Para organismos de la Administración Pública.
  - `Private`: Para entidades privadas autorizadas.
- **eIDAS Level of Assurance**: Nivel mínimo de seguridad requerido. Recomendado: `Substantial`.
- **Atributos Solicitados**: Lista separada por comas de los URIs eIDAS que se solicitarán (ej. PersonIdentifier, CurrentGivenName, etc.).
- **Nombre del Proveedor (ProviderName)**: El nombre de tu aplicación que verá el ciudadano en la pantalla de Cl@ve.

### Mapeo de Atributos (Cl@ve Attribute Importer)

Para importar datos del ciudadano, utiliza el mapper **Cl@ve Attribute Importer**:

1. Ve a la pestaña **Mappers** de tu proveedor Cl@ve.
2. Añade un mapper de tipo **Cl@ve Attribute Importer**.
3. **Limpiar DNI eIDAS**: Activa esta opción para que el identificador llegue limpio a tu base de datos de usuarios (sin el prefijo `ESP/ES/`).

#### Atributos Comunes:
| Atributo eIDAS | Descripción |
| :--- | :--- |
| `http://eidas.europa.eu/attributes/naturalperson/PersonIdentifier` | DNI/NIE del usuario |
| `http://eidas.europa.eu/attributes/naturalperson/CurrentGivenName` | Nombre de pila |
| `http://eidas.europa.eu/attributes/naturalperson/CurrentFamilyName` | Apellidos |
| `http://eidas.europa.eu/attributes/naturalperson/DateOfBirth` | Fecha de nacimiento |

## Desarrollo y Calidad

El proyecto está diseñado siguiendo las mejores prácticas de Keycloak:
- **JBoss Logging**: Sistema de trazas integrado para depuración profesional.
- **Tests Unitarios**: Cobertura de lógica de configuración, generación de XML y transformación de atributos con JUnit 5 y Mockito.
- **SPI Nativo**: Extensión limpia de las clases base de Keycloak para garantizar compatibilidad futura.

---
*Desarrollado para garantizar integraciones seguras, eficientes y conformes con el esquema nacional de identidad en España.*
