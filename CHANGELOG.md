# Changelog - Cl@ve Keycloak Connector

All notable changes to this project are documented in this file.

## [1.2.0-SNAPSHOT] - 2026-06-14

### Added
- **Intelligent DNI Extraction**: Automated cleaning of eIDAS PersonIdentifier (removes 'ESP/ES/') during attribute mapping.
- **Configurable Requested Attributes**: Support for injecting `eidas:RequestedAttributes` into the SAML AuthnRequest.
- **ProviderName Support**: Added configuration to send the official SP name to the Cl@ve gateway.
- **GitHub Actions**: Automated CI workflow for building and testing on every push.
- **Enhanced Configuration SPI**: Refactored to use a custom `ClaveSAMLIdentityProviderConfig` for typed access to properties.

### Changed
- **SAML Request Logic**: Improved extension generation in `EidasNodeGenerator` to handle multiple eIDAS extensions robustly.
- **Attribute Mapper Refactoring**: Implemented logic in `preprocessFederatedIdentity` and `updateBrokeredUser` for consistent data processing.
- **i18n Expansion**: Added new labels and tooltips for professional configuration settings in English and Spanish.

## [1.1.0] - 2026-06-05

### Added
- **Professional i18n Support**: Full translation to English and Spanish for the Keycloak administration console.
- **Level of Assurance (LoA) Configuration**: UI selection for eIDAS LoA.
- **Custom Attribute Mapper**: Added `ClaveAttributeMapper`.
- **Unit Testing Suite**: Implemented tests for core components.

### Changed
- **Architecture Refactoring**: Moved `EidasNodeGenerator` to a top-level class.
- **Logging Upgrade**: Switched to `org.jboss.logging`.
- **SAML Security Defaults**: Refined default configuration (RSA_SHA256, Persistent NameID).
