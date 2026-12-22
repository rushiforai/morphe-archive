# KazeXor Patches — License Compliance Report

> 2026-12-20 · See [component notices](MORPHE_NOTICES.md) and the [Locket review](LOCKET_PROVENANCE.md) for the current scope. Earlier assessments do not establish release clearance.

> **Repository License:** GNU General Public License v3.0 or later (`GPL-3.0-or-later`) — [`LICENSE`](../LICENSE)  
> **Companion Notices:** [`NOTICE`](../NOTICE) · [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md) · [`docs/REDISTRIBUTION.md`](REDISTRIBUTION.md)

## 1. Removal of Improperly Imposed KazeXor GPL-3.0 §7(b) & §7(c) Terms

Prior revisions improperly appended KazeXor-specific GPL-3.0 Section 7(b) and 7(c) additional terms to `NOTICE`, `README.md`, `THIRD_PARTY_NOTICES.md`, `docs/REDISTRIBUTION.md`, and **1,619 source files** — including files derived from upstream GPL-3.0 and MIT projects where KazeXor has no authority to impose additional §7 restrictions.

**Remediation Completed:**
- Removed the KazeXor-specific `Section 7(b)` and `Section 7(c)` clauses from `NOTICE`, `README.md`, `THIRD_PARTY_NOTICES.md`, `docs/REDISTRIBUTION.md`, and all **1,619** source files.
- Removed `scripts/downstream_reuse_watch.py`, `scripts/test_downstream_reuse_watch.py`, and `.github/workflows/downstream-reuse-watch.yml`, which policed the improper §7(b)/(c) clauses.
- Preserved **Morphe's valid GPL-3.0 §7(c) Project Name Restriction** verbatim in [`NOTICE`](../NOTICE).
- Standardized original KazeXor source headers to clean `SPDX-License-Identifier: GPL-3.0-or-later` without additional §7 clauses.

## 2. Historical license compatibility matrix

The counts and removed applications below describe an earlier tree. See the [current review](LOCKET_PROVENANCE.md) and [registry](provenance-registry.json) for scope and unresolved questions.

| Component / Upstream | License | GPL-3.0 Compatible? | Compliance Action Taken |
| :--- | :--- | :---: | :--- |
| KazeXor original code (`shared-ui`, `native/kxguard`, original patches) | `GPL-3.0-or-later` | Yes | Standard GPL-3.0-or-later headers; no §7(b)/(c) clauses. |
| Morphe Patcher & Morphe Patches (`MorpheApp/*`) | `GPL-3.0` + Morphe §7(c) | Yes | Morphe §7(c) Project Name Restriction preserved verbatim in `NOTICE`. |
| Upstream GPL-3.0 Morphe/ReVanced patch suites (`Nezumi-2711`, `zeldrisho`, `semicoloncolonel`, `Akash-Sriram`, `bearinmindcat`, `lokesh-sparrow`, `SysAdminDoc`, `ShindouAris`, `mnhqngl`, `spicetify`, `Allvoid`, etc.) | `GPL-3.0` | Yes | Restored upstream source attribution + `Modified by https://github.com/k4z3x0r/kazexor-patches` (GPL-3.0 §5(a)) across all 340 derived files. |
| `QWEA0/Liquid-Glass-Android` (`LiquidGlassView.java`, `MessengerLiquidGlassView.java`) | `MIT` | Yes (one-way into GPL-3.0) | Restored verbatim MIT license text and `Copyright (c) 2025-2026 pandadog` + `Modified by` in both active files. |
| `MorpheApp/MicroG-RE` | `Apache-2.0` | Yes (compatible with GPL-3.0) | Credited in `NOTICE`, `THIRD_PARTY_NOTICES.md`, `docs/UPSTREAM.md`. |
| `ClearURLs/Rules` | `LGPL-3.0` | Yes | Credited as tracking-parameter reference taxonomy. |
| Unicode CLDR Data | `Unicode-3.0` | Yes | Credited with Unicode, Inc. copyright in `NOTICE` and `THIRD_PARTY_NOTICES.md`. |
| SponsorBlock API / LRCLIB.net | Runtime public HTTP APIs (`CC BY-NC-SA 4.0` / `MIT`) | Yes (external optional runtime queries; no embedded dataset code) | Documented in `NOTICE` and `docs/UPSTREAM.md`. |

## 3. Automated Enforcement

Review CI uses `--strict --review-only` to allow work on the unresolved Locket classification. Release validation uses `--strict` without that exception. A passing review cannot authorize distribution. The built MPP must contain exactly one copy of each project license, notice, third-party notice and Liquid Glass MIT notice, matching the source files byte for byte.

`scripts/provenance_attribution_gate.py --strict` (wired into `.github/workflows/ci.yml` and `.github/workflows/release.yml`, covered by `scripts/test_provenance_attribution_gate.py`) permanently blocks releases if:
- Any KazeXor-specific GPL-3.0 §7(b)/(c) clause is re-introduced.
- Morphe's §7(c) Project Name Restriction is removed from `NOTICE`.
- Any registered upstream-derived file loses its `Modified by` or MIT copyright header.
- Any unsupported `100% clean-room` or `modified_by = 0` claim appears in governance docs or derived source headers.
- The catalog contains an unclassified app, incompatible license or explicit deferred registration marker. Runtime behavior needs separate verification.
