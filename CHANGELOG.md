# Changelog - Cl@ve Keycloak Connector

All notable changes to this project are documented in this file.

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

## [1.2.0] - 2026-06-15

### Added
- **Intelligent DNI Extraction**: `ClaveAttributeMapper` now automatically cleans eIDAS-formatted document identifiers (e.g., extracting `12345678Z` from `ESP/ES/12345678Z`).
- **Dynamic Requested Attributes**: Administrators can now configure which eIDAS attributes to request directly from the Keycloak UI.
- **ProviderName Support**: Added support for the `ProviderName` SAML attribute, allowing organizations to display their official name in the Cl@ve gateway.
- **Advanced Configuration SPI**: Implemented `ClaveSAMLIdentityProviderConfig` for better management of Cl@ve-specific properties.
- **Enhanced Debugging**: Added detailed trace logging for SAML AuthnRequest generation.

### Changed
- **XML Stream Processing**: Refined eIDAS XML generation with robust namespace handling using `javax.xml.stream`.
- **Binding Flexibility**: Improved handling of AuthnRequest bindings, correctly respecting POST/Redirect configuration.

### Technical Details
- Registered SPI services in `META-INF/services`.
- Added `theme-resources/messages` for localization.
- Validated with Keycloak 24 APIs.
