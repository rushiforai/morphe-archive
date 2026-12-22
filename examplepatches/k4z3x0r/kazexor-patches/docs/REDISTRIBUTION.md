# KazeXor Patches · Redistribution & Licensing Guide

> 2026-12-20 · See [component notices](MORPHE_NOTICES.md) and the [Locket review](LOCKET_PROVENANCE.md) for the current scope. Earlier assessments do not establish release clearance.

> **License:** [GNU General Public License v3.0 or later (`GPL-3.0-or-later`)](../LICENSE)  
> **Legal Notices:** [`NOTICE`](../NOTICE) · [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md) · [`docs/LICENSE_COMPLIANCE.md`](LICENSE_COMPLIANCE.md)

## Licensing Terms

KazeXor Patches is distributed under the **GNU General Public License version 3 or later (`GPL-3.0-or-later`)**.

- **No KazeXor-specific GPL-3.0 §7(b) or §7(c) additional terms** are imposed by this repository.
- **Morphe's GPL-3.0 §7(c) Project Name Restriction** (preserved verbatim in [`NOTICE`](../NOTICE)) applies to use of the "Morphe" name and branding.
- **Original upstream copyrights and licenses** (including MIT notices from `QWEA0/Liquid-Glass-Android` and GPL-3.0 attributions for upstream Morphe/ReVanced contributors) remain in full effect and must be preserved in all redistributions.

## Standard GNU GPL-3.0 Redistribution Obligations

When copying, modifying, forking, or redistributing KazeXor Patches (source code, `.mpp` bundles, or `.mpe` extensions):

1. **Preserve License & Notices (GPL-3.0 §4):** Keep verbatim copies of [`LICENSE`](../LICENSE), [`NOTICE`](../NOTICE), [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md), and all existing copyright headers in source files.
2. **Mark Modifications (GPL-3.0 §5(a)):** Clearly mark modified files as changed (for example, adding a `Modified by <your-repo-url>` line beneath the existing copyright/attribution header).
3. **Share-Alike Copyleft & Corresponding Source (GPL-3.0 §5(c), §6):** Distribute modified works under `GPL-3.0-or-later` and provide the complete Corresponding Source for any distributed binary bundle (`.mpp` / `.mpe`).
4. **Preserve Upstream Attribution:** Never strip or replace copyright notices belonging to upstream authors (`Nezumi-2711`, `zeldrisho`, `semicoloncolonel`, `Akash-Sriram`, `bearinmindcat`, `SysAdminDoc`, `ShindouAris`, `pandadog`, `MorpheApp`, and other contributors documented in [`docs/UPSTREAM.md`](UPSTREAM.md)).

## Example File Header for Modified Upstream-Derived Files

```kotlin
/*
 * Portions derived from <upstream-repository-url> (GPL-3.0)
 * Modified by https://github.com/<your-username>/<your-repo>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
```
