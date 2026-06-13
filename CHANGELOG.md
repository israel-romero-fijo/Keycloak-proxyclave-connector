# Changelog - Cl@ve Keycloak Connector

All notable changes to this project are documented in this file.

## [1.2.0] - 2026-06-13

### Added
- **Intelligent DNI Extraction**: Automated removal of eIDAS prefixes (like `ESP/ES/`) from `PersonIdentifier` attribute, simplifying user profile management.
- **Enhanced Configuration SPI**: Introduced `ClaveSAMLIdentityProviderConfig` for type-safe access to Cl@ve specific settings.
- **Dynamic Requested Attributes**: Administrators can now configure which eIDAS attributes to request from the gateway via the Keycloak UI.
- **AuthnRequest Extension Support**: The provider now automatically injects eIDAS `SPType` and `RequestedAttributes` into SAML AuthnRequests.
- **Advanced Binding Support**: Added explicit support for selecting SAML POST or Redirect bindings for AuthnRequests.

### Improved
- **Logging & Traceability**: Enhanced debug logging for SAML flows, including issuer, destination, and locale information.
- **Professional Defaults**: Updated default requested attributes to include PersonIdentifier, GivenName, and FamilyName.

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
