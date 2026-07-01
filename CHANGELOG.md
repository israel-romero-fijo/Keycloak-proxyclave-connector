# Changelog

## [1.3.0] - 2026-05-20

### Added
- Comprehensive Javadocs for all SPI components.
- Strategic debug logging in `ClaveIdentityProvider` for better production troubleshooting.
- New `ClaveIdentityProviderConfig` for type-safe configuration management.
- Defensive security checks for signing keys and SSO endpoints.

### Improved
- **Intelligent DNI Extraction**: Now handles whitespace, case-insensitivity, and ensures the resulting identifier is consistently uppercase.
- Refactored `ClaveIdentityProvider` for better maintainability and cleaner SAML generation.
- Updated project to version 1.3.0-SNAPSHOT.

## [1.2.0] - 2026-04-15

### Added
- Support for `ProviderName` SAML attribute.
- eIDAS extensions (SPType and RequestedAttributes) in AuthnRequests.
- Custom `ClaveAttributeMapper` with DNI extraction logic.
- Support for multiple LoA (Level of Assurance) levels.

### Changed
- Refactored `EidasNodeGenerator` to support multiple extensions in a single node.
- Defaulted to RSA_SHA256 for signatures.

## [1.1.0] - 2026-03-10

### Added
- Support for POST binding in AuthnRequests.
- Internationalization (i18n) for Spanish and English.
- Professional defaults for Cl@ve 2.0.

## [1.0.0] - 2026-02-01

### Added
- Initial release of the Keycloak Cl@ve Connector.
- Basic SAML 2.0 Identity Provider implementation.
