# Keycloak Cl@ve Connector

Este proyecto proporciona un conector profesional (Identity Provider) para Keycloak que facilita la integración con la pasarela **Cl@ve 2.0 / EIDAS** de la Administración General del Estado de España.

## Características Profesionales

- Implementación basada en SAML 2.0.
- Preparado para la integración como Service Provider (SP) en Keycloak.
- Nombre del proveedor: `Cl@ve`.
- ID del proveedor: `clave-saml`.
- **Soporte EIDAS**: Inyección automática de la extensión `SPType` (Public/Private) y `RequestedAttributes` requerida por el nodo eIDAS.
- **Extracción Inteligente de DNI**: Limpieza automática de prefijos eIDAS (ESP/ES/) en el mapeo de atributos.
- **Nombre del Proveedor (ProviderName)**: Personalización del nombre de la organización que se muestra en Cl@ve.
- **Nivel de Aseguramiento (LoA)**: Configuración configurable del LoA solicitado (Low, Substantial, High).
- **Mapeo de Atributos**: Incluye un `Clave Attribute Importer` optimizado.
- **Internacionalización**: Soporte completo para mensajes en Inglés y Español.
- **Seguridad**: Valores por defecto profesionales (firmas, RSA_SHA256, POST binding).

## Requisitos

- Java 17+ (Compatible con Java 21)
- Maven 3.x
- Keycloak 24.x o superior

## Compilación

Para generar el artefacto profesional:

```bash
mvn clean package
```

1. Copia `target/keycloak-clave-connector-1.2.0-SNAPSHOT.jar` al directorio `providers/` de Keycloak.
2. Ejecuta `kc.sh build` (opcional según el modo de despliegue).
3. Inicia Keycloak.

## Configuración Detallada

### Parámetros del Proveedor de Identidad

- **Nombre Oficial de la Organización**: Nombre que aparecerá en la pantalla de Cl@ve.
- **eIDAS SP Type**: `Public` (Admón. Pública) o `Private` (Entidades privadas).
- **eIDAS Level of Assurance**: `Substantial` (por defecto) o `High`.
- **Atributos eIDAS Solicitados**: Lista de URIs de atributos requeridos (ej. PersonIdentifier, GivenName).

### Mapeo de Atributos (Cl@ve Attributes)

Usa el **Cl@ve User Attribute Mapper** incluido para importar datos. Activa la **Extracción Inteligente de DNI** para limpiar automáticamente los valores recibidos de eIDAS.

Atributos comunes:
- `http://eidas.europa.eu/attributes/naturalperson/PersonIdentifier` (DNI/NIE)
- `http://eidas.europa.eu/attributes/naturalperson/CurrentGivenName` (Nombre)
- `http://eidas.europa.eu/attributes/naturalperson/CurrentFamilyName` (Apellidos)

## Desarrollo y Calidad

El proyecto sigue los estándares de desarrollo de Keycloak, utilizando:
- **JBoss Logging** para el sistema de trazas (soporta DEBUG para inspección de SAML).
- **JUnit 5 y Mockito** para pruebas unitarias (versión 5.11.0).
- **SPI de Keycloak** para la extensibilidad.

---
*Desarrollado para garantizar integraciones seguras y eficientes con la administración pública española.*
