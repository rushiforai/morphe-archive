# Restored catalog

The [registry](provenance-registry.json) records the current catalog, implementation sites and shared dependencies. The [14 Zalo Lab selections](../engineering/zalo-901-preview/README.md) reuse existing project modules.

The [restoration record](../engineering/2026-12-23-restored-catalog.md) covers 197 listings across four apps. See the [current registry](provenance-registry.json) for source and permission details. The decision ledger and device results below describe the earlier review only.

## Locket legacy Studio features

The [Locket port record](../engineering/locket-688-legacy-ports.md) documents the legacy film-strip concept and cross-share request. KazeXor added bounded local photo composition and a read-only handoff of a user-saved JPEG through the Android share sheet. The port uses the existing Studio and keeps the project's [Locket upstream attribution](LOCKET_PROVENANCE.md).

Legacy monthly ZIP export was reimplemented using user-selected Android folders. The port adds month matching, count preview and bounded output. The original fixed-folder writer is recorded in the [port record](../engineering/locket-688-legacy-ports.md).

The Profile Contact Mask uses independently resolved copy-only display hooks for the two profile contact rows in archived build 688. See the [port record](../engineering/locket-688-legacy-ports.md) for scope and verification limits.

## Zalo source and modification notes

The [notification sound changes](../engineering/2026-12-24-zalo-notification-sound-access.md) retain the credited Nezumi sound hooks. KazeXor renews read access for retained app sound URIs and adds a bounded preview and Android channel settings to the existing per-conversation sound dialog.

| File | Upstream contribution | Changes in KazeXor |
|---|---|---|
| `ChatBubbleGlass.java` | [MrZen287, `2f24ba8`](https://github.com/MrZen287/zensetting-patches/commit/2f24ba8042180b69402e8298d830068fab5c98f8). Drawable discovery, field traversal, wrapping and restoration. | Bubble size filtering and avatar exclusions, separate fill and rim colors, optional tint, frosted rendering and targeted row redraw. Default frosting requires the chat glass patch and respects a saved OFF value. |
| `VietnameseLunarCalendar.java` | [MrZen287, `59664c4`](https://github.com/MrZen287/zensetting-patches/commit/59664c4cf172b0c0a1c2979282a7f3743f675703). `LunarDate`, formatting, month range and solar-to-lunar conversion. Astronomical algorithm credited to Hồ Ngọc Đức and Jean Meeus. | Interactive month dialog with previous and next navigation, solar and lunar labels, highlighting of key lunar dates, theme and language options, and a settings toggle. |

The [historical comparison](../engineering/2026-12-20-zalo-lineage.md) identifies the first KazeXor revision and the upstream comparison points. Comparing those upstream files with current code found contiguous runs of 25 and 54 normalized code lines respectively. The calendar also shares a 31-line `fromSolar` run and a 15-line `LunarDate` run. These are observations for the cited revisions. The exact original distribution of the astronomical source remains unresolved. The pinned MrZen287 repository license is GPL v3, and its [upstream notice](../licenses/upstream-MrZen287-zensetting-patches.txt) is preserved.

Both KazeXor files previously carried this SPDX declaration, preserved here for the historical source record.

```text
SPDX-License-Identifier: GPL-3.0-or-later
```

The current headers describe the combined files as `GPL-3.0-only`. The repository license and the prior grants on KazeXor-authored material retain their existing terms.

The lineage report also tracks remaining candidates with inconclusive source evidence. The Locket [historical bundle review](LOCKET_PROVENANCE.md) tracks earlier releases separately from the current source tree.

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

<a id="attribution-corrections"></a>

## Báo sai hoặc thiếu ghi công / Attribution corrections

Chọn **Báo sai hoặc thiếu ghi công** trong [GitHub Issues](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose). Kèm tên bản vá hoặc tệp, tag bị ảnh hưởng và phần mã nguồn cần đối chiếu. GitHub lấy mẫu từ nhánh mặc định. Trong lúc mẫu chưa xuất hiện, dùng mẫu báo lỗi và ghi `attribution` trong tiêu đề.

Choose **Attribution correction** in [GitHub Issues](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose). Include the patch or file, affected tag and upstream material in question. GitHub loads forms from the default branch. Until this form appears, use the bug form with `attribution` in the title.

Sau khi xác minh, cập nhật sổ nguồn và các chỗ ghi công liên quan. Ghi lại bằng chứng, commit sửa, các tag bị ảnh hưởng và tag đầu tiên đã phát hành bản sửa.

After verification, update the registry and affected credits. Record the evidence, fix commit, affected tags and first published tag containing the correction.

| Mục / Item | Bằng chứng / Evidence | Phiên bản bị ảnh hưởng / Affected versions | Bản phát hành đầu tiên có bản sửa / First fixed release |
|---|---|---|---|
| Cách ghi tên bản quyền Locket trong README khớp với các thông báo phân phối. / Aligned the spelling of Locket copyright credits in README and the distributed notices. | [NOTICE](../NOTICE) · [THIRD_PARTY_NOTICES.md](../THIRD_PARTY_NOTICES.md) · [README](../README.md#locket-credits) | Các bản README trước bản sửa, ví dụ [mốc `46773f34`](https://github.com/k4z3x0r/kazexor-patches/blob/46773f34925032b0b1a4fe694d9d650cb1bcab68/README.md#locket-credits). Chưa xác định dải tag. / Affected README revisions include `46773f34`. Tag range unverified. | [`v1.163.0-dev.52`](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.163.0-dev.52) |
