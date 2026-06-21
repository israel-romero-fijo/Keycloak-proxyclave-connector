# Changelog - Cl@ve Keycloak Connector

All notable changes to this project are documented in this file.

## [1.2.0] - 2026-06-07

### Added
- **Intelligent DNI Extraction**: Automated cleaning of eIDAS-formatted document identifiers (removing 'ESP/ES/') during attribute mapping.
- **ProviderName Support**: Added support for the `ProviderName` SAML attribute, allowing organizations to show their official name in the Cl@ve gateway.
- **Configurable Requested Attributes**: New UI setting to define exactly which eIDAS attributes should be requested in the AuthnRequest.
- **Enhanced Configuration SPI**: Refactored the configuration management with a custom `ClaveSAMLIdentityProviderConfig` class for better maintainability.
- **Improved Logging**: Added detailed debug logging for SAML request parameters to aid in production troubleshooting.

### Changed
- **SAML Binding Flexibility**: The provider now respects the administrator's choice of POST or Redirect binding for AuthnRequests.
- **EidasNodeGenerator Refactor**: Consolidated extension generation logic to handle both SPType and RequestedAttributes robustly.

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
