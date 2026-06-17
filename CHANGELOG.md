# Changelog - Cl@ve Keycloak Connector

All notable changes to this project are documented in this file.

## [1.2.0] - 2024-05-24

### Added
- **Intelligent DNI Extraction**: Feature in `ClaveAttributeMapper` to automatically clean eIDAS-formatted document identifiers (e.g., removing 'ESP/ES/').
- **ProviderName Support**: New configuration to display the official organization name in the Cl@ve gateway.
- **Configurable Requested Attributes**: Administrators can now define which eIDAS attributes are requested in the SAML AuthnRequest via the UI.
- **Enhanced Configuration SPI**: Custom `ClaveSAMLIdentityProviderConfig` for cleaner, typed access to provider settings.

### Changed
- **Improved eIDAS Extensions**: `EidasNodeGenerator` now supports both `SPType` and `RequestedAttributes` elements.
- **Robustness**: Better handling of multi-valued attributes in the mapper and defensive checks in SAML request generation.
- **Testing**: Expanded unit test coverage for the mapper and SAML generators.

## [1.1.0] - 2024-05-05

### Added
- **Professional i18n Support**: Full translation to English and Spanish for the Keycloak administration console.
- **Level of Assurance (LoA) Configuration**: Capability to select required eIDAS LoA (Low, Substantial, High) from the UI.
- **Custom Attribute Mapper**: Added `ClaveAttributeMapper` to simplify mapping Spanish specific attributes.
- **Unit Testing Suite**: Implemented tests for `EidasNodeGenerator` and `ClaveIdentityProviderFactory`.

### Changed
- **Architecture Refactoring**: Moved `EidasNodeGenerator` to a top-level class.
- **Logging Upgrade**: Switched to `org.jboss.logging`.
- **Enhanced Documentation**: Overhauled `README.md` with integration guides.
- **SAML Security Defaults**: Refined default configuration (persistent NameID, signed requests).

### Technical Details
- Registered SPI services in `META-INF/services`.
- Added `theme-resources/messages` for localization.
- Validated with Keycloak 24 APIs.
