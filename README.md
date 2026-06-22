# Cl@ve SAML Identity Provider for Keycloak

Professional-grade Keycloak Identity Provider connector for the Spanish Government's Cl@ve system (Cl@ve 2.0 / EIDAS) using SAML 2.0.

## Features

- **eIDAS 2.0 Support**: Fully compliant with eIDAS extensions (SPType and RequestedAttributes).
- **Configurable LoA**: Support for Low, Substantial, and High Levels of Assurance.
- **Intelligent DNI Extraction**: Automatically cleans eIDAS identifiers (e.g., removing `ESP/ES/`) to obtain a clean DNI/NIE.
- **Provider Name Customization**: Set your official organization name to be displayed in the Cl@ve gateway.
- **Flexible Attribute Mapping**: Request and map any standard eIDAS attribute.
- **Professional Observability**: Detailed debug logging for easier troubleshooting.

## Configuration

When adding the Cl@ve Identity Provider in Keycloak, you can configure the following professional settings:

- **SP Type**: `public` (default) or `private`.
- **Level of Assurance (LoA)**: The minimum security level required.
- **Requested Attributes**: A comma-separated list of eIDAS attribute URIs.
- **Provider Name**: The name displayed to the user during the Cl@ve login process.
- **Extract DNI**: Toggle to automatically clean the person identifier prefix.

## Installation

1. Build the project: `mvn clean package`.
2. Copy the resulting JAR from `target/keycloak-clave-connector.jar` to the Keycloak `providers/` directory.
3. Restart Keycloak.

## License

Apache License 2.0
