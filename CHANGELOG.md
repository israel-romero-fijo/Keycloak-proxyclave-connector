# Changelog - Cl@ve Keycloak Connector

All notable changes to this project are documented in this file.

## [1.2.0] - 2026-06-16

### Added
- **Intelligent DNI Extraction**: Automated stripping of eIDAS prefixes (e.g., `ESP/ES/`) in the `ClaveAttributeMapper`.
- **Configurable Requested Attributes**: Ability to specify which eIDAS attributes to request in the SAML AuthnRequest via the UI.
- **ProviderName Support**: Organizations can now display their official name in the Cl@ve gateway.
- **Advanced SAML Binding Support**: Full support for both Redirect and POST bindings for AuthnRequests.
- **CI/CD Workflow**: Added GitHub Actions for automated build and quality checks.

### Changed
- **Configuration Refactoring**: Implemented `ClaveSAMLIdentityProviderConfig` for cleaner and more robust property management.
- **Enhanced eIDAS Generator**: Support for `RequestedAttributes` in the SAML extensions block.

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
