# Keycloak Cl@ve Connector

Este proyecto proporciona un conector profesional (Identity Provider) para Keycloak que facilita la integración con la pasarela **Cl@ve 2.0 / EIDAS** de la Administración General del Estado de España.

## Características Profesionales

- **Implementación SAML 2.0 Estándar**: Basado en el protocolo SAML 2.0, compatible con los requisitos técnicos de Cl@ve 2.0.
- **Soporte eIDAS Completo**: Inyección automática de las extensiones `SPType` y `RequestedAttributes` en las solicitudes de autenticación.
- **Extracción Inteligente de DNI**: Mapeador de atributos que limpia automáticamente los prefijos eIDAS (`ESP/ES/`, `ES/ES/`) para obtener un DNI/NIE limpio, con soporte para múltiples formatos y robustez ante mayúsculas/minúsculas.
- **Configuración Tipada**: Arquitectura profesional con acceso tipado a la configuración del proveedor.
- **Seguridad Defensiva**: Validaciones estrictas en tiempo de ejecución para garantizar solicitudes SAML válidas y seguras.
- **Control de Binding**: Soporta tanto bindings **POST** como **Redirect** para las solicitudes de autenticación.
- **Personalización de Interfaz**: Soporte para el atributo `ProviderName`, permitiendo mostrar el nombre de su organización en la pasarela de Cl@ve.
- **Nivel de Aseguramiento (LoA)**: Configuración sencilla del LoA solicitado (Low, Substantial, High).
- **Internacionalización**: Soporte completo para Inglés y Español en la consola de administración.
- **Calidad de Código**: Documentación técnica (JavaDoc), registros de depuración detallados y suite de pruebas unitarias exhaustiva.

## Requisitos

- Java 17+ (Compatible con Java 21)
- Maven 3.x
- Keycloak 24.x o superior

## Compilación

Para generar el artefacto profesional:

```bash
mvn clean package
```

El archivo JAR se generará en `target/keycloak-clave-connector-1.3.0.jar`.

## Instalación

1. Copia el archivo JAR al directorio `providers/` de tu instalación de Keycloak.
2. Ejecuta `kc.sh build` (si utilizas la distribución basada en Quarkus).
3. Inicia o reinicia Keycloak.

## Configuración Detallada

### Parámetros del Proveedor de Identidad (Cl@ve)

Al crear un nuevo Identity Provider de tipo **Cl@ve**, encontrarás las siguientes opciones profesionales:

- **Provider Name**: El nombre oficial que aparecerá en Cl@ve.
- **eIDAS SP Type**: `Public` (Administración) o `Private` (Entidad Privada).
- **eIDAS Level of Assurance**: Nivel mínimo de seguridad requerido.
- **Requested Attributes**: Lista de URIs de atributos a solicitar (por defecto incluye PersonIdentifier, GivenName, FamilyName y DateOfBirth).
- **HTTP Post Binding for AuthnRequest**: Actívalo para usar el binding POST (recomendado para Cl@ve 2.0).

### Mapeo Inteligente de Atributos (Cl@ve Attribute Importer)

Para importar datos como el DNI, añade un "Mapper" de tipo **Cl@ve Attribute Importer**:

1. Ve a la pestaña **Mappers** de tu proveedor Cl@ve.
2. Crea un nuevo mapper y selecciona **Cl@ve Attribute Importer**.
3. **Intelligent DNI Extraction**: Si está activado, transformará valores como `ESP/ES/12345678Z` en `12345678Z` automáticamente.

## Atributos Comunes eIDAS

| Atributo | URI |
| :--- | :--- |
| **Identificador (DNI/NIE)** | `http://eidas.europa.eu/attributes/naturalperson/PersonIdentifier` |
| **Nombre** | `http://eidas.europa.eu/attributes/naturalperson/CurrentGivenName` |
| **Apellidos** | `http://eidas.europa.eu/attributes/naturalperson/CurrentFamilyName` |
| **Fecha de Nacimiento** | `http://eidas.europa.eu/attributes/naturalperson/DateOfBirth` |

---
*Desarrollado para garantizar integraciones seguras, eficientes y de alta calidad con la administración pública española.*
