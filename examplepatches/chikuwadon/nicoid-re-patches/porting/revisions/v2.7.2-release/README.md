# v2.7.2 release preparation
- Candidate: stable version-only promotion of the device-approved v2.7.2-dev.1.
- Approved dev SHA-256: 541b1c5658991a5e1e5b435a1bc147fddb957d6e38839056c408ef8ee5279224
- Stable SHA-256: b617940948c72e23ea14cc536ff1400ea914a8967e928397958d550eac236c90 (12,014,018 bytes)
- Full helper disassembly: 4,279 classes, no added/removed class, only PatchVersion237 changed from approved dev.1 (one version string). SettingsBackup unchanged.
- MPP payload differences: manifest version and helper DEX version owner only. Existing libraries, feature code, UI and payloads unchanged.
- Build and validation use pinned immediately previous public v2.7.1; inherited actual-MPP regressions use the pinned public v2.7.0 fixture without rebuilding it.
- Release notes and Morphe metadata preview prepared; the fixed notes contract is authorized for the reviewed version/date.
- Before publication: all four exact-main CI checks must succeed, then use only the dedicated fixed gate. The dev CI has succeeded. No tag, release, or feed update before those checks and explicit workflow confirmation.

## Development dependency remediation (2027-01-01)

Dependabot #18 (GHSA-2xrw-5p2q-h55j / CVE-2026-162278) concerns the release tooling only. The old forced js-yaml 4.3.2 is replaced by the owning cosmiconfig-compatible 5.6.2; strict lockfile installation and the no-publish tools pass, and npm's advisory audit found no issues at verification time. This does not dismiss the default-branch alert before the authorized main update. The settings/plugin classpath now uses Protobuf 4.37.1 (core and util together) and SLF4J API 2.0.20 after scoped compatibility testing. These changes do not alter the reviewed MPP. Kotlin 2.4.21 and independent plugin/runtime pins remain for compatibility. Refer to the dependency security and toolchain compatibility documents for scope.

The shared MPP validator also rejects a stable candidate unless its exact reviewed digest and package member count match. The fixed notes contract is authorized; the dedicated release gate and all remaining publication checks stay mandatory.
