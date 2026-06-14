# Keycloak Cl@ve Connector

Este proyecto proporciona un conector profesional (Identity Provider) para Keycloak que facilita la integración con la pasarela **Cl@ve 2.0 / EIDAS** de la Administración General del Estado de España.

## Características Profesionales

- **Implementación SAML 2.0 Nativa**: Basado en los estándares de Keycloak para una máxima compatibilidad.
- **Soporte eIDAS Completo**:
    - Inyección automática de la extensión `SPType` (Public/Private).
    - Inyección de `RequestedAttributes` configurables.
- **Nivel de Aseguramiento (LoA)**: Configuración dinámica del LoA solicitado (Low, Substantial, High).
- **Extracción Inteligente de DNI**: Capacidad para limpiar automáticamente el identificador eIDAS (ej. eliminando el prefijo `ESP/ES/`).
- **Personalización del SP**: Soporte para `ProviderName` oficial en las peticiones de autenticación.
- **Mapeo de Atributos Simplificado**: Incluye un `Cl@ve Attribute Importer` con constantes predefinidas para atributos eIDAS comunes.
- **Internacionalización**: Soporte completo para Inglés y Español en la consola de administración.
- **Seguridad**: Valores por defecto robustos (RSA_SHA256, Persistent NameID, Autenticación forzada).
- **CI/CD**: Integración continua con GitHub Actions para garantizar la calidad del código.

## Requisitos

- Java 17+
- Maven 3.x
- Keycloak 24.x o superior (Jakarta EE)

## Compilación

Para generar el artefacto profesional:

```bash
mvn clean package
```

El archivo JAR se generará en `target/keycloak-clave-connector-1.1.0-SNAPSHOT.jar`.

## Instalación

1. Copia el archivo JAR al directorio `providers/` de tu instalación de Keycloak.
2. Si usas Keycloak en modo optimizado, ejecuta `kc.sh build`.
3. Inicia o reinicia Keycloak.

## Configuración Detallada

### Parámetros del Proveedor de Identidad

Al crear un nuevo proveedor de tipo **Cl@ve**, encontrarás las siguientes opciones profesionales:

- **eIDAS SP Type**: `Public` (Administración Pública) o `Private` (Entidades Privadas).
- **eIDAS Level of Assurance**: Selecciona el nivel de seguridad mínimo requerido por tu trámite.
- **Requested Attributes**: Lista separada por comas de atributos adicionales requeridos (ej. `http://eidas.europa.eu/attributes/naturalperson/CurrentGivenName`).
- **Provider Name**: El nombre oficial de tu organización que aparecerá en el portal de Cl@ve.
- **Intelligent DNI Extraction**: Si se activa, procesa automáticamente el DNI/NIE para eliminar prefijos técnicos de eIDAS.

### Mapeo de Atributos

Utiliza el **Cl@ve Attribute Importer** para mapear los datos recibidos. Los URIs estándar soportados son:
- `http://eidas.europa.eu/attributes/naturalperson/PersonIdentifier` (DNI/NIE)
- `http://eidas.europa.eu/attributes/naturalperson/CurrentGivenName` (Nombre)
- `http://eidas.europa.eu/attributes/naturalperson/CurrentFamilyName` (Apellidos)
- `http://eidas.europa.eu/attributes/naturalperson/DateOfBirth` (Fecha de Nacimiento)

## Desarrollo y Calidad

El proyecto se adhiere a los estándares de desarrollo de Keycloak:
- **JBoss Logging**: Sistema de trazas unificado.
- **Pruebas Unitarias**: Suite de tests con JUnit 5 y Mockito.
- **Typed Config**: Configuración fuertemente tipada para evitar errores en tiempo de ejecución.

---
*Desarrollado para garantizar integraciones seguras, eficientes y conformes a la normativa de la administración pública española.*
