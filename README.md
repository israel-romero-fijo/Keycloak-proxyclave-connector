# Keycloak Cl@ve Connector

Este proyecto proporciona un conector profesional (Identity Provider) para Keycloak que facilita la integración con la pasarela **Cl@ve 2.0 / EIDAS** de la Administración General del Estado de España.

## Características Profesionales

- **Implementación SAML 2.0 Robusta**: Basada en los estándares oficiales de integración de Cl@ve 2.0.
- **Soporte EIDAS Avanzado**: Inyección automática de extensiones `SPType` (Public/Private) y `RequestedAttributes`.
- **Identidad Corporativa**: Soporte para el atributo `ProviderName` para mostrar el nombre oficial de tu organismo en la pasarela.
- **Nivel de Aseguramiento (LoA)**: Selección configurable de LoA (Bajo, Sustancial, Alto) con comparación `minimum`.
- **Mapeo de Atributos Inteligente**: `Clave Attribute Importer` con limpieza automática de prefijos de DNI (ESP/ES/).
- **Internacionalización Completa**: Soporte nativo para mensajes en Inglés y Español en la consola de administración.
- **Configuración Optimizada**: Valores por defecto profesionales (firmas RSA_SHA256, Persistent NameID, POST Binding).

## Requisitos

- Java 17+
- Maven 3.x
- Keycloak 24.x o superior

## Compilación y Despliegue

Para generar el artefacto profesional:

```bash
mvn clean package
```

1. Copia `target/keycloak-clave-connector-1.2.0-SNAPSHOT.jar` al directorio `providers/` de Keycloak.
2. Ejecuta `kc.sh build` (si usas la distribución Quarkus).
3. Inicia Keycloak.

## Configuración Detallada

### Parámetros del Proveedor de Identidad
Al crear un Identity Provider de tipo **Cl@ve**, dispondrás de las siguientes opciones profesionales:

- **Nombre del Proveedor (ProviderName)**: El nombre oficial que se mostrará al usuario en Cl@ve.
- **eIDAS SP Type**:
  - `Public`: Para organismos de la Administración Pública.
  - `Private`: Para entidades privadas autorizadas.
- **eIDAS Level of Assurance**:
  - `Substantial`: Valor por defecto, recomendado para la mayoría de trámites.
  - `High`: Para trámites que requieran el máximo nivel de seguridad.
- **Atributos eIDAS Solicitados**: Lista separada por comas de los atributos requeridos (ej. PersonIdentifier, CurrentGivenName).

### Mapeo de Atributos (Cl@ve Attributes)

Cl@ve devuelve atributos eIDAS firmados. El conector incluye un **Cl@ve Attribute Importer** que permite:

1. **Extracción Inteligente de DNI**: Si se activa, elimina automáticamente los prefijos `ESP/ES/` o `ES/ES/` del identificador de persona, dejando solo el DNI/NIE puro.
2. **Constantes eIDAS**: Soporte predefinido para:
   - `http://eidas.europa.eu/attributes/naturalperson/PersonIdentifier`
   - `http://eidas.europa.eu/attributes/naturalperson/CurrentGivenName`
   - `http://eidas.europa.eu/attributes/naturalperson/CurrentFamilyName`
   - `http://eidas.europa.eu/attributes/naturalperson/DateOfBirth`

## Desarrollo y Calidad

El proyecto sigue los estándares de desarrollo de Keycloak:
- **JBoss Logging** para un sistema de trazas profesional.
- **JUnit 5 y Mockito** para validación lógica.
- **XSD Compliance**: Generación de extensiones XML compatibles con los nodos eIDAS españoles.

---
*Desarrollado para garantizar integraciones seguras, eficientes y conformes a la normativa con la administración pública española.*
