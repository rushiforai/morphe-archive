# Security Policy

## Scope

Rov3r Patches is an independent collection of Android app patches distributed
as a Morphe-compatible patch bundle. This policy covers security issues in
this repository's patch definitions, injected Android runtime extensions,
dependencies, build and release automation, and officially published bundles.

Report vulnerabilities in the upstream Morphe tools or unmodified third-party
applications to their respective maintainers unless the issue is introduced
by Rov3r Patches.

Examples of issues in scope include:

- Unauthorized access to, exposure of, or modification of user data.
- Unsafe file handling, unintended network requests, or credential leakage.
- Exploitable behavior introduced by a bytecode or resource patch.
- Compromised dependencies, GitHub Actions, build artifacts, or release
  metadata that could affect the integrity of a distributed patch bundle.

Ordinary crashes, feature requests, and compatibility issues without a
security impact can be reported through the regular
[issue tracker](https://github.com/Rov3r/morphe-patches/issues).

## Supported versions

Rov3r Patches is currently under active development. Security fixes are
prioritized for the latest official release and the current development
branch. Earlier releases are not routinely maintained or backported to.

For the current bundle version and verified target application versions, see
the [release page](https://github.com/Rov3r/morphe-patches/releases) and
[patch list](patches-list.json). Prereleases are testing builds, and support
does not imply a guarantee of compatibility with every Android or app version.

## Reporting a vulnerability

Please report security vulnerabilities privately:

1. Open the repository's [Security advisories page](https://github.com/Rov3r/morphe-patches/security/advisories).
2. If **Report a vulnerability** is available, use it to submit a private
   report.
3. If private reporting is not available, open a minimal public issue asking
   the maintainer for a private security contact, without disclosing the
   vulnerability or any sensitive data.

Include the following information where applicable:

- A concise description of the suspected vulnerability and its potential
  impact.
- Affected patch bundle version, target app package/version, and Android
  version.
- Reproduction steps using an authorized test device or environment.
- Relevant source paths, commit identifiers, or sanitized logs.
- Any known limitations and suggested mitigations.

Do not include passwords, access tokens, private keys, personal information,
third-party account data, or unauthorized copies of proprietary APKs. Do not
post exploit details in public issues or pull requests before a coordinated
disclosure.

## Coordinated disclosure

Please give the maintainer a reasonable opportunity to investigate and
address a report before sharing technical details publicly. The maintainer
will assess impact and reproducibility, coordinate remediation as appropriate,
and may publish a GitHub security advisory or credit the reporter with their
consent.

Response and remediation times depend on severity, reproducibility, and
maintainer availability; this policy does not promise a fixed response or
resolution time.

Test only systems, applications, devices and accounts you are authorized to
use. Avoid accessing other users' data, disrupting services, or distributing
modified bundles as official Rov3r releases.

## Release integrity

Obtain official patch bundles from the
[Rov3r Patches GitHub releases](https://github.com/Rov3r/morphe-patches/releases)
or the official source URL documented in [README.md](README.md). Verify the
release tag, repository owner, and available build attestations when
downloading artifacts.

The project uses protected development and release branches, pull request
review, build checks, protected version tags and scoped release automation.
AI-generated suggestions and reviews are supplementary and do not replace
maintainer review or testing.

Contributors should follow [CONTRIBUTING.md](CONTRIBUTING.md) and
[AGENTS.md](AGENTS.md) for development, security and release practices.
