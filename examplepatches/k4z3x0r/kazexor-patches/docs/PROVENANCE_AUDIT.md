# Restored catalog

The standard catalog has 211 entries, including 79 for Zalo 26.12.01. The [14 Lab selections](../engineering/zalo-901-preview/README.md) reuse existing project modules. The [registry](provenance-registry.json) records their implementation sites and shared dependencies.

The [restoration record](../engineering/2026-12-23-restored-catalog.md) covers 197 listings across four apps. See the [current registry](provenance-registry.json) for source and permission details. The decision ledger and device results below describe the earlier review only.

## Historical review of the 85-entry candidate (2026-12-22)

The [200-entry baseline](https://github.com/k4z3x0r/kazexor-patches/blob/31a2ef14f841f9407ace7de56dd3d51d8590fc28/docs/PROVENANCE_AUDIT.md) remains available. The [decision ledger](../engineering/catalog-review.json) links each prior entry to implementation anchors, comparison results and its disposition. The [registry](provenance-registry.json) retains 217 file credits, including sources outside the candidate.

| Application | Candidate | Held | Removed |
|---|---:|---:|---:|
| Locket Widget | 42 | 6 | 2 |
| Google Photos | 17 | 18 | 0 |
| Zalo | 26 | 39 | 0 |
| Netflix | 0 | 50 | 0 |
| Total | 85 | 113 | 2 |

All 62 entries previously supported by permission alone are out of the public catalog. Two had only registration code. The other 60 remain quarantined, including six within Netflix. Photos cloning depends on held GmsCore routing. Six other Locket handlers cannot be enabled through the live controls. Netflix is excluded at packaging after the [device failure](../engineering/physical-review.json).

The candidate carries forward 79 local implementation labels and six substantial-change assessments. These are provisional. The comparison covers 11,348 source files from 20 pinned repositories. The ledger records source findings for all 127 local and 11 modified labels, including 204 enclosing source regions, hashes and pinned 21-token comparisons. The Zalo formatting helper matches 59 of 59 windows in the credited upstream implementation. Local calculation logic is assessed separately. Host flags, manifest edits and registration callbacks alone do not establish substantial improvements. A local implementation can share an upstream framework, hook or dependency. A low overlap score cannot establish independent authorship. A high score may reflect common Android code. The registry retains upstream attribution for these boundaries. Photos permission with attribution is reported by the maintainer.

## Launcher code held after tracing earlier imports

Two baseline ORIGINAL labels are disputed. The ledger preserves the historical labels and records the revised decisions separately. Both were withheld in the 85-entry candidate. The restored catalog credits Nezumi for both as UPSTREAM_PERMITTED.

- Photos launcher icons follow the [Nezumi alias loop](https://github.com/Nezumi-2711/morphe-patches/blob/10a2e2032c0407a5118af7db40b1a570fe12828f/patches/src/main/kotlin/app/template/patches/zalo/CustomAppIconPatch.kt#L422), including shortcut metadata cloning and ordered insertion. Photos discovers the target dynamically and handles missing icon resources.
- Zalo launcher naming follows the [Nezumi launcher filter](https://github.com/Nezumi-2711/morphe-patches/blob/10a2e2032c0407a5118af7db40b1a570fe12828f/patches/src/main/kotlin/app/template/patches/zalo/ClonePackagePatch.kt#L121). The standalone patch adds label validation and reports missing targets.

Both patterns already existed in the local Zalo import at `efc20d2c`. The attribution is conservative. Similar syntax alone cannot establish copying. The archive retains the source credits and the public catalog excludes both entries.

## Retained changes to upstream work

- **Locket Aurora Control Hub** — The rewritten hub adds a profile entry that checks Android version and installation state before attaching. The indexed feature lookup retains RyuuseiAkira code. [Upstream](https://github.com/RyuuseiAkira/locket-patches/blob/bf3834302adb351c7352ab0329616a2224202268/extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchFeature.java)
- **1-Tap Master Ghost Mode & Stealth Receipts** — Adds a single mode spanning separate read, delivery and typing handlers with snapshot and restore on top of the inherited receipt hooks. [Upstream](https://github.com/Nezumi-2711/morphe-patches/blob/10a2e2032c0407a5118af7db40b1a570fe12828f/patches/src/main/kotlin/app/template/patches/zalo/HideReadReceiptsPatch.kt)
- **Anti-Recall Keeper & Recalled Message Vault** — The recall hook traces the undo target and connects message events to a separate persistent vault. The inherited marking algorithm remains credited. [Upstream](https://github.com/Nezumi-2711/morphe-patches/blob/10a2e2032c0407a5118af7db40b1a570fe12828f/patches/src/main/kotlin/app/template/patches/zalo/KeepRecalledMessagesPatch.kt)
- **Per-Contact Call Auto-Record & Auto-Mute** — Adds per-contact recording and mute policies to the earlier call recording module through attachCallAutomation. [Upstream](https://github.com/Nezumi-2711/morphe-patches/blob/10a2e2032c0407a5118af7db40b1a570fe12828f/patches/src/main/kotlin/app/template/patches/zalo/CallRecordingPatch.kt)
- **Rich Text Toolbar, Inline VN Calculator & Quick Replies** — The inherited formatting toolbar is paired with ZaloInlineCalculator and an inline result insertion flow. [Upstream](https://github.com/Nezumi-2711/morphe-patches/blob/10a2e2032c0407a5118af7db40b1a570fe12828f/patches/src/main/kotlin/app/template/patches/zalo/RichTextFormattingPatch.kt)
- **Zalo Core & Aurora Hub** — The inherited log patch initializes the Aurora hub and attaches the media cache breakdown and optional developer menu. [Upstream](https://github.com/Nezumi-2711/morphe-patches/blob/10a2e2032c0407a5118af7db40b1a570fe12828f/patches/src/main/kotlin/app/template/patches/zalo/BugLogPatch.kt)

The Zalo contact automation suite still uses the credited recording module. The formatting suite uses upstream quick messages and input lines. Ghost mode uses existing receipt handlers. These dependencies are included in the provenance scope even when their standalone listings are withdrawn. The Kotlin loader omits unnamed patches. Quarantine of a listing does not imply that every shared class was erased from the archive.

## Historical Locket attribution (2026-12-19)

Earlier KazeXor Locket releases drew on work from
https://github.com/toidicakhia/morphe-app-patches (Copyright (C) 2026 toidicakhia)
and https://github.com/RyuuseiAkira/locket-patches (Copyright (C) 2026 RyuuseiAkira).
KazeXor contributors modified the Locket implementation. This revision restores historical credits
and permits upstream names in source notices. Earlier downloads are unchanged. Prior claims of complete independence should
not be relied on. The scope of reuse in individual releases remains under review.
See the upstream notices, the GNU GPL in LICENSE and the historical record at
https://github.com/k4z3x0r/kazexor-patches/commit/262b1a14.
[Locket review and dated changes](LOCKET_PROVENANCE.md).
