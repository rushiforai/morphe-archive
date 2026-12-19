---
name: port-app
description: Port an Android app’s patches to another APK or bundle version, including compatibility, analysis notes, specs and regression evidence.
---

# Port an app

1. **Scope.** Read repository rules. Check status, branches and remote heads. Preserve unrelated edits. Bring current dev work into the port branch. Run `npm run brief -- <feature>`. Locate the app dossier, version policy, compatibility constant and affected specs. Track one row per version code and ABI with input, selected patches, validation run, device result and gaps.
2. **Identify inputs.** Verify package, version name/code, SDK, signer and splits from the actual package. Compare DEX hashes before sharing analysis. Keep outputs separate. Reuse matching decompiles or run `scripts/decompile.sh <input>`. Keep raw evidence under ignored analysis or artifacts.
3. **Compare.** Run `npm run anchors:check -- <package> <new> --compare <old> --app <app>` into a local log. Inspect changed and missing anchors with `npm run apk:slice`. Confirm against smali. Check resources, models, storage, API operations, lifecycle and shared bridges even when signatures match.
4. **Adapt.** Update interaction contracts before behaviour changes. Use stable types, strings and resource names. Require one match. Gate incompatible shapes by version with explicit legacy fingerprints. Preserve defaults, earlier targets, account boundaries and stored choices. Pin only validated inputs.
5. **Prove.** Follow [verify-loop](../verify-loop/SKILL.md). Build once per change, serialize Gradle jobs, reuse the bundle with `--no-build`. Validate selected patches alone, together and off across affected builds. Compare off behaviour to stock. Check upgrade, controls, negative cases and return paths read-only. Record actual effects and untested cases separately.
6. **Carry knowledge forward.** Inventory old local topics. Rebuild current locations, counts, schema checks and replay fixtures. Link historical evidence and label unresolved facts. Update dossier, impacted specs, verification records, dead ends, journal and TODO. Preserve IDs, links, exceptions and prior results. Split independent topics behind a short index, deduplicate by linking to one owner, then check coverage against the inventory. Never mass-relabel old evidence.
7. **Finish.** Run `npm run verify` and `npm run verify:behavior`. Review generated references and staged paths. Follow [release policy](../../../docs/guides/release-process.md) only with authorization. Verify CI, published version, asset, manifest and branch sync.

Keep full logs local. Read targeted sections and report only deltas, evidence and gaps.
