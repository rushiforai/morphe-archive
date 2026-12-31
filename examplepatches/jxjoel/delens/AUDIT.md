# Release review notes

The previous audit covered a different build and application ID.
This clean snapshot excludes the development Git history and private test
artifacts. Do not import the old history into the public repository.

- **VERIFIED** — The local v1.0.1 build passed 64 unit tests and 27
  patching and output checks. Morphe verified the signed bundle.
  All archive entries except the version manifest matched v1.0.0.
- **STATIC ONLY** — The v1.0.1 OSV rescan found no matches among 183
  selected build and design dependencies after updates to Bouncy Castle,
  Guava, jose4j, JDOM and Commons Lang. This excludes Manager's own libraries.
  Separate release tooling still includes advisories in npm's bundled glob,
  minimatch, postcss-selector-parser, promzard and tar dependencies.
  DeLens does not publish to npm or ship these tools inside the bundle.
- **STATIC ONLY** — External receiver identity is based on the Google app
  package and matching activities. The browser and receiver control data
  after handoff. Review [provider boundaries](docs/providers.md).
- **NOT TESTED** — Android device installation, camera, provider handoff,
  real traffic and browser behavior for this version. Complete the
  [checklist](docs/testing.md) before recommending public use.
- **NOT TESTED** — GitHub publishing and live source import. Use a trusted
  signing key for long-term distribution. A source snapshot alone does
  not establish publisher identity.
