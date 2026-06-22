# Changelog

All notable changes to this project will be documented in this file.

## [1.2.0-SNAPSHOT] - 2024-03-22

### Added
- Professional configuration SPI with `ClaveSAMLIdentityProviderConfig`.
- Support for `eidas:RequestedAttributes` in SAML AuthnRequests.
- Support for `ProviderName` SAML attribute.
- Intelligent DNI Extraction in `ClaveAttributeMapper` to clean prefixes from eIDAS identifiers.
- New configuration properties: Requested Attributes, Provider Name, and DNI Extraction toggle.
- Comprehensive internationalization for English and Spanish.

### Improved
- Refactored `EidasNodeGenerator` to handle multiple eIDAS extensions.
- Enhanced `ClaveIdentityProvider` with detailed debug logging and cleaner logic.
- Updated documentation and README.

## [1.1.0-SNAPSHOT] - 2024-03-01
- Initial release with basic Cl@ve SAML support.
- Support for eIDAS SPType extension.
- Configurable Level of Assurance (LoA).
