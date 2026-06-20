# Changelog - Cl@ve Keycloak Connector

All notable changes to this project are documented in this file.

## [1.2.0] - 2026-06-20

### Added
- **Intelligent DNI Extraction**: Automated cleaning of eIDAS PersonIdentifier (removing prefixes like ESP/ES/) in `ClaveAttributeMapper`.
- **RequestedAttributes Support**: Automated injection of requested eIDAS attributes in the SAML AuthnRequest.
- **ProviderName Support**: Added configuration for the SAML `ProviderName` attribute, allowing custom branding in the Cl@ve gateway.
- **Dynamic SAML Binding**: The connector now respects the administrator's choice of POST or Redirect binding for AuthnRequests.

### Changed
- **Config Refactoring**: Introduced `ClaveSAMLIdentityProviderConfig` for better encapsulation of Cl@ve-specific properties.
- **Improved Logging**: Added detailed debug logging in `ClaveIdentityProvider` for easier troubleshooting.
- **Enhanced Test Suite**: Added unit tests for DNI cleaning, SAML extension generation, and configuration factory logic.
- **Documentation Overhaul**: Updated README with professional integration guides for the new features.

## [1.1.0] - 2026-06-05

### Added
- **Professional i18n Support**: Full translation to English and Spanish for the Keycloak administration console.
- **Level of Assurance (LoA) Configuration**: Capability to select the required eIDAS LoA (Low, Substantial, High).
- **Custom Attribute Mapper**: Added `ClaveAttributeMapper` to simplify mapping Spanish specific attributes.
- **Unit Testing Suite**: Implemented tests for `EidasNodeGenerator` and `ClaveIdentityProviderFactory`.

### Changed
- **Architecture Refactoring**: Moved `EidasNodeGenerator` to a top-level class.
- **Logging Upgrade**: Switched to `org.jboss.logging`.
- **SAML Security Defaults**: Refined configuration for persistent NameID and mandatory signatures.
