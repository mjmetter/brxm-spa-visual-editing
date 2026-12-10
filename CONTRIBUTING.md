# Contributing

Thanks for considering a contribution. Bug reports, fixes, docs and reports of which other
brXM or SPA SDK versions it works with are all welcome. This project follows a
[Code of Conduct](CODE_OF_CONDUCT.md). Please report security problems privately, as
described in [SECURITY.md](SECURITY.md).

## Before you start

- **Small fixes** (typos, docs, an obvious bug): open a pull request directly.
- **Bigger changes** (containers, menus, another brXM version, a change to the metadata
  format): open an issue first, so we can agree on the approach before you put in the work.

Two principles decide what gets merged:

- **The live Page Model API stays unchanged.** Everything the decorator adds is for
  Experience manager preview requests only.
- **The metadata format is what the SPA SDK reads.** A change to it, or to the install
  steps, is a breaking change and needs a new major version (see [CHANGELOG.md](CHANGELOG.md)).

## Licence

This project is licensed under the [MIT License](LICENSE). By submitting a contribution,
you agree that it is licensed under the same MIT License ("inbound = outbound"). You keep
the copyright to your work.

## Getting started

You need Java 17 and Maven. The brXM dependencies come from Bloomreach's Maven repository,
which `pom.xml` already lists.

```bash
# Fork the repository on GitHub, then:
git clone https://github.com/<your-username>/brxm-spa-visual-editing.git
cd brxm-spa-visual-editing
mvn -B verify       # build and unit tests, the same as CI
```

## Development loop

```bash
git checkout -b short-description-of-change
mvn -B verify
git commit
git push origin short-description-of-change   # then open a pull request
```

## Tests

The unit tests in `src/test/java` run the decorator against mocked brXM objects (JUnit and
Mockito); no brXM instance is needed. They cover the rule that matters most: nothing is added
outside Experience manager preview requests. `SpringRegistrationTest` checks the Spring override
that registers the decorator.

## Testing by hand

The unit tests can't show that the Experience manager accepts the metadata. Before opening a
pull request that changes behaviour, check it in a real project:

1. Create a brXM 16.1.0 community edition project from the archetype, with a headless (SPA)
   channel, and add the decorator as described under "Install" in the [README](README.md),
   including the preview URL on the channel.
2. Run a frontend that uses `@bloomreach/spa-sdk` 28.x and renders the meta comments and
   manage-content buttons (see "Also needed" in the README).
3. Open the channel in the Experience manager and check that the edit buttons appear, that
   editing a document in the side panel works, and that the preview refreshes after saving.
4. Request the live Page Model API (`/site/resourceapi/...` without a preview token) and
   check that the response has no channel-manager comments and no `MANAGE_CONTENT_LINK`.

Say in the pull request which brXM and SPA SDK versions you tested with.

## Pull request expectations

- CI must be green. `main` is protected: every change goes through a pull request with
  passing CI.
- Add or change unit tests for any change in behaviour, including a test that a live
  (non-preview) request is left alone.
- Keep changes focused: one concern per pull request.
- No new runtime dependencies beyond what brXM provides, without discussion.
- The README stays in line with the code, including "Limitations".
- Add a line under `[Unreleased]` in [CHANGELOG.md](CHANGELOG.md) for anything a user
  would notice.
