# Changelog

Notable changes to this project. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and versions follow [Semantic Versioning](https://semver.org/): a change to the metadata format
the SPA depends on, or to the install steps, needs a new major version.

## [Unreleased]

### Changed

- Verified with brXM 16.1.1 community edition (no changes needed). CI now also builds and tests
  against 16.1.1; the build itself still compiles against 16.1.0, the oldest supported version.
- Dependabot no longer proposes brXM updates: a new brXM version is tested by hand and then
  added to CI.

## [1.0.0] - 2026-12-10

First release. Tested with brXM 16.1.0 community edition and `@bloomreach/spa-sdk` 28.2.

### Added

- `ChannelManagerMetadataDecorator`: for Experience manager preview requests only, copies each
  component window's channel-manager comments into `meta.beginNodeSpan` / `meta.endNodeSpan`,
  and adds a `MANAGE_CONTENT_LINK` comment with the handle id to every document. The live Page
  Model API is unchanged.
- Spring override that registers the decorator on the Page Model API valve.

### Project

- Unit tests for the decorator (preview vs live requests, comment copying, manage-content
  links) and for the Spring registration, run in CI against brXM 16.1.0.
- Contribution guide, code of conduct, security policy and Dependabot.

[Unreleased]: https://github.com/mjmetter/brxm-spa-visual-editing/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/mjmetter/brxm-spa-visual-editing/releases/tag/v1.0.0
