# Changelog - Cl@ve Keycloak Connector

All notable changes to this project are documented in this file.

## [1.2.0] - 2026-06-19

### Added
- **Intelligent DNI Extraction**: New feature in `ClaveAttributeMapper` to automatically clean eIDAS-formatted identifiers (e.g., removing `ESP/ES/` prefix).
- **Advanced eIDAS Extensions**: Support for `RequestedAttributes` in SAML AuthnRequests, configurable via UI.
- **ProviderName Support**: Ability to set the official organization name to be displayed in the Cl@ve gateway.
- **CI/CD Integration**: Added GitHub Actions workflow for automated build and testing.
- **Professional Logging**: Enhanced debug-level logging for SAML request parameters to facilitate troubleshooting.

### Changed
- **Configuration Refactoring**: Introduced `ClaveSAMLIdentityProviderConfig` for a cleaner and more typed configuration management.
- **Improved UI**: Added new labels, tooltips, and default values for professional integrations.

## [1.1.0] - 2026-06-05

### Added
- **Professional i18n Support**: Full translation to English and Spanish for the Keycloak administration console, including labels, tooltips, and dropdown options.
- **Level of Assurance (LoA) Configuration**: New capability to select the required eIDAS LoA (Low, Substantial, High) from the UI, with automatic injection into SAML `RequestedAuthnContext`.
- **Custom Attribute Mapper**: Added `ClaveAttributeMapper` (`clave-user-attribute-mapper`) to simplify mapping Spanish specific attributes (DNI, given name, etc.) to user profiles.
- **Unit Testing Suite**: Implemented comprehensive tests for `EidasNodeGenerator` and `ClaveIdentityProviderFactory` using JUnit 5.

### Changed
- **Architecture Refactoring**: Moved `EidasNodeGenerator` to a top-level class for better maintainability and testability.
- **Logging Upgrade**: Switched from `java.util.logging` to `org.jboss.logging` to align with Keycloak's logging standards.
- **Enhanced Documentation**: Overhauled `README.md` with detailed integration guides, attribute tables, and configuration tips.
- **SAML Security Defaults**: Refined default configuration to include persistent NameID policy and mandatory signed requests.

### Technical Details
- Registered SPI services in `META-INF/services`.
- Added `theme-resources/messages` for localization.
- Validated with Keycloak 24 APIs.
