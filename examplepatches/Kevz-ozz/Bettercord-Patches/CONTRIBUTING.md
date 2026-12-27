# Contributing to Bettercord

Thanks for helping improve Bettercord! Keep changes focused, honest about what was actually tested, and reversible when toggled off.

## Branch & Release Workflow

- **`main` (stable):** Matches the latest stable Morphe release (`v0.0.14`, Discord `359.24 - Stable`). Do not push experimental changes directly here.
- **`dev` (pre-release):** Powers Morphe Manager's **Pre-release patches** toggle (`refs/heads/dev/patches-bundle.json`, currently matching `v0.0.14`). Verified beta fixes land here first.
- **Private lab / fork testing:** Experimental builds and multi-iteration test APKs live in forks or the private lab sandbox until confirmed on a real device.

## Local & CI Checks

Requires **Python 3.10+**, **Java 21**, and **Node.js 24** (`.nvmrc`).

```bash
python3 scripts/sign_bundle.py --self-test    # Ed25519 MorpheSig1 vector check
python3 scripts/build.py                      # build bundle + regenerate PATCHES.md
python3 scripts/build.py --check-metadata     # verify patches-bundle.json & DEX linkage
python3 scripts/release_notes.py --check      # validate CHANGELOG.md format
python3 scripts/hbc/signature_audit.py        # check contracts vs Discord 359.24 HBC98
node scripts/hbc/runtime_audit.cjs --built    # AST scope, Rules of Hooks & UI render audit
```

Also run `python3 scripts/verify_apk.py <discord.apkm>` if you touch Kotlin bytecode hooks, manifest patches, or resource packaging.

## Pull Request Expectations

- **Target `dev`** for code changes (docs/config fixes may target `main` when approved).
- **Keep scope tight:** one fix or feature per PR; don't bundle unrelated refactors or formatting churn.
- **Keep toggles reversible:** new features should default **off** and restore stock Discord behavior when disabled.
- **Be honest about verification:** clearly separate automated checks (`runtime_audit`, `signature_audit`, `verify_apk`) from what you actually tested on a device. If a fix is unconfirmed on real quests, calls, or specific Android versions, state that plainly rather than claiming 100% pass.
- **Translations:** PRs fixing machine-translated strings in `patches/src/main/resources/bettercord/i18n/` are always welcome.

## Safety & Privacy

- Never commit tokens, keystores, private APKs, or personal logs.
- Never require regular users to run `adb` to report bugs; use Bettercord's in-app Troubleshooting report.
