# Craft release readiness

## Current release — v1.5.0 (December 19, 2026)

- [Craft v1.5.0](https://github.com/Idoatelunch/Craft/releases/tag/v1.5.0) is published with `patches-1.5.0.mpp`.
- [Main branch CI](https://github.com/Idoatelunch/Craft/actions/runs/50519762033) and the [release workflow](https://github.com/Idoatelunch/Craft/actions/runs/50519815201) succeeded.
- The generated release feed points to the published v1.5.0 asset. The maintainer reported that the Morphe community catalog updated and the existing source updated automatically after the rename.
- The historical preparation checkpoint below is retained as a record of the release process. See [testing](TESTING.md) for recorded test results and [installation](INSTALLATION.md) for source migration if needed.

## Historical v1.5.0 preparation checkpoint — December 19, 2026

Scope: one unified bundle with eight existing NeoFilm patches and two SongCraft Spotify patches. Unfinished NeoFilm changes on `dev` are outside this release. The repository was renamed to `Idoatelunch/Craft`; prior tags and downloads are retained.

- [Integration CI](https://github.com/Idoatelunch/Craft/actions/runs/50514552177) passed on `8e46015`; native build, host tests, both bundle variants, API check and ten-patch/asset assertions succeeded.
- The build-agent report confirms unified Spotify APK patching and prior SongCraft device testing. The exact final integrated Spotify device launch and fresh unified NeoFilm APK regression were not recorded. See [testing](TESTING.md).
- Public documentation describes both families, the source migration, authorization and data-protection cautions and verification limits.
- Release gate at this checkpoint: verify final branch CI and PR target (`release/craft-v1.5.0` → `main`), complete available regression checks, obtain maintainer merge and release approval, then dispatch the Release workflow on `main`. Do not merge `dev` or manually change the version, tags, catalog or release feed. Verify the published asset and metadata and update the Morphe catalog listing; test adding the new source before removing the old one.
- This dated preparation record is not a claim that v1.5.0 has been published. See [releases](https://github.com/Idoatelunch/Craft/releases) for publication status.

---

## Historical release — v1.4.0 (December 6, 2026)

Targets: NeoFilm 1.6.5 (build 52), 1.6.6 (build 53), and 1.7.1 (build 55); Android 8.0+.

### Verified or reported complete

- The [stable v1.4.0 release](https://github.com/Idoatelunch/Craft/releases/tag/v1.4.0) is published, not a draft or prerelease, and contains `patches-1.4.0.mpp`.
- The [December 6 release workflow](https://github.com/Idoatelunch/Craft/actions/runs/47631155842) and [CI build and Android API 26 check](https://github.com/Idoatelunch/Craft/actions/runs/47631088971) succeeded.
- The [tagged patch catalog](https://github.com/Idoatelunch/Craft/blob/v1.4.0/patches-list.json) declares all three supported targets for the eight user-facing patches.
- The maintainer reported personal-device testing succeeded on 1.6.5 and 1.6.6 and reported 1.7.1 working after UI compatibility fixes.
- The repository is public. The maintainer previously reported permission for public distribution; the underlying permission record was not independently reviewed.
- The release documentation identifies the supported targets, navigation differences, signing and data-protection limitations, and the scope of verification.

### Remaining verification

- Individual v1.4.0 device regression checks were not separately recorded. See [TESTING.md](TESTING.md) for the full checklist.
- Clean installations and same-key upgrades were reported successful for the historical baseline; do not assume equivalent detailed evidence for every v1.4.0 target.
- Legitimate purchases, Restore Purchases, other devices, and performance measurements are not fully verified.
- Historical security and history-review findings below are retained as records of the earlier review, not evidence of a new comprehensive audit of v1.4.0.

---

## Historical release checklist — v1.3.0

Target: NeoFilm 1.6.5 (build 52). The following records the earlier release review, not the current release status.

### Verified or reported complete

- CI, host tests, Android API 26 and generated catalog validation passed after the history rewrite ([CI](https://github.com/Idoatelunch/Craft/actions/runs/46166186448)).
- The rewritten candidate has the same source tree as the previous candidate. No functional code changes were introduced by the rewrite.
- Device owner confirmed exercised features, the 50% Analog reset, same-key upgrade and final candidate clean installation.
- Maintainer confirms having public distribution permission; the underlying authorization has not been independently inspected.
- Gitleaks reported no leaks across 42 reachable commits before the rewrite. Historical filename review found no APK/XAPK, compiled patch bundle or signing-key files.
- All 15 remote branch histories were checked after the rewrite. The personal email is absent from those histories. Old commits remain accessible through closed pull requests #7, #8 and #9. The maintainer chose to retain the repository despite this remaining risk.
- Public-facing documentation, compatibility page, issue forms and feature descriptions reviewed.
- No private attachment-link indicators found in the inspected PR descriptions or accessible discussion results.

### Historical outstanding items and publication notes

- The v1.3.0 catalog and release feed are populated. The stable release asset exists in the private repository.
- The maintainer created the stable v1.3.0 release manually. The automatic release workflow was not used.
- Purchase and Restore Purchases behavior remains not fully verified.

At the time of the v1.3.0 review the repository was private and public access had not been verified. This is historical; the repository is now public. No functional patch changes were made by that review.
