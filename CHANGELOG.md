# Changelog - Cl@ve Keycloak Connector

All notable changes to this project are documented in this file.

## [1.3.0] - 2026-06-28

### Added
- **Type-safe Configuration**: Introduced `ClaveIdentityProviderConfig` for structured access to Cl@ve settings.
- **Enhanced Validation**: Strategic checks for SSO URLs and signing keys before processing requests.
- **Improved DNI Extraction**: Robust cleaning logic in `ClaveAttributeMapper` supporting multiple prefixes, whitespace, and case-insensitivity.
- **Comprehensive JavaDocs**: Documentation added to all public SPI components for better maintainability.
- **Expanded Test Suite**: New unit tests for configuration parsing and improved mapper edge cases.

### Changed
- **Code Standards**: General cleanup and alignment with Keycloak's professional development standards.
- **Version Bump**: Incremented project version to 1.3.0-SNAPSHOT.

## [1.2.0] - 2026-06-25

### Added
- **Intelligent DNI Extraction**: New feature in `ClaveAttributeMapper` to automatically clean eIDAS-specific prefixes (`ESP/ES/`, `ES/ES/`) from identifiers.
- **Configurable Requested Attributes**: Support for defining which SAML attributes to request in the eIDAS extension via the Keycloak UI.
- **ProviderName Support**: Added support for the `ProviderName` attribute in the SAML `AuthnRequest` to display the organization name in the Cl@ve gateway.
- **Advanced SAML Binding Control**: Support for both POST and Redirect bindings for AuthnRequests, following administrator configuration.
- **Improved i18n**: Added comprehensive English and Spanish translations for all new professional configuration options.
- **Enhanced Debug Logging**: Strategic logging added to `ClaveIdentityProvider` to facilitate troubleshooting in production environments.

### Changed
- **XML Generation Overhaul**: `EidasNodeGenerator` now handles both `SPType` and `RequestedAttributes` with improved robustness.
- **Updated Dependencies**: Upgraded JUnit and Mockito to version 5.11.0 for better compatibility with Java 21+ environments.
- **SPI Refinement**: Updated `ClaveIdentityProviderFactory` with professional defaults and expanded configuration metadata.

## [1.1.0] - 2026-06-05

### Added
- **Professional i18n Support**: Full translation to English and Spanish for the Keycloak administration console.
- **Level of Assurance (LoA) Configuration**: Selectable eIDAS LoA (Low, Substantial, High) from the UI.
- **Custom Attribute Mapper**: Added `ClaveAttributeMapper` for eIDAS attributes.
- **Unit Testing Suite**: Implemented tests for `EidasNodeGenerator` and `ClaveIdentityProviderFactory`.

### Changed
- **Architecture Refactoring**: `EidasNodeGenerator` moved to top-level class.
- **Logging Upgrade**: Switched to `org.jboss.logging`.
- **Enhanced Documentation**: Detailed integration guides in `README.md`.
