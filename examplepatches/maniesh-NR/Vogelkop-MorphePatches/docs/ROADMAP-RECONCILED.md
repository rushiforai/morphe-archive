# Roadmap reconciliation — 2026-11-30 audit

This document reconciles every roadmap, patch-note and planning document in
the repository against the current source code, patch definitions, tests,
release artifacts, commit history and documentation. It assigns each item
exactly one status and distinguishes the two development tracks.

**Status legend:**
- **Implemented and verified** — implementation exists AND adequate verification evidence exists.
- **Implemented, verification pending** — implementation exists, but required testing has not been completed.
- **Partially implemented** — some requirements are fulfilled, others remain.
- **Not implemented** — no adequate implementation exists.
- **Deferred** — intentionally postponed, with a reason.
- **Superseded** — replaced by a newer implementation or approach, with a reference.
- **Blocked** — cannot proceed due to a specific external or technical blocker.

---

## 1. The two development tracks (must not be conflated)

| Track | Lives in | Latest artifact | Patches | Loaded by Morphe Manager? | Device-verified? |
|---|---|---|---|---|---|
| **A — Morphe `.mpp` bundle** (current, live) | `patches/src/main/kotlin/…`; releases v1.0.0 → **v1.3.0** | `patches-1.3.0.mpp` (release v1.3.0) | 10 Kotlin patches | **Yes** (this is the public patch source) | No — v1.3.0 is a faithful rebuild from committed sources; no device test since the rebuild (STATE.md §9). The v1.2.x lineage was device-tested via the on-host ladder (B0→X2). |
| **B — custom universal APK** (historical) | `sandbox-backup/v14/` + `sandbox-storage` release | `OperaBeta-…-custom-v14-universal.apk` (sha256 `0bab9fa5…329a1`) | 44 smali patches (40 enabled, 4 disabled) | No (pre-built signed APKs, not a Morphe source) | **v14 pending**; v10 is the last device-proven floor (sha256 `44a70d1c…29ecd`). v11/v12/v13 are convicted unbootable (v11 asset corruption; v12/v13 `bo3` VerifyError). |

**Critical rule:** a Track-B (custom APK) feature is NOT included in the
Track-A (Morphe bundle) release unless it is demonstrably implemented as a
Kotlin patch in `patches/src/main/kotlin/…`. The Track-B smali patches (P1
onboarding skip, PD.* defaults, PT.* menu rows, PV.* VPN surfaces, PA.1
unlock, etc.) are NOT in the Morphe bundle. The Morphe bundle's feature set
is the 10 patches listed in [`patches-list.json`](../patches-list.json)
(the README's "Patches" table shows the 9 feature patches; the 10th —
*Startup diagnostics* — is documented in its own README section).

---

## 2. Roadmap item status table

Sources cross-referenced: `docs/v1.3.2-ROADMAP.md`, `docs/v13-ROADMAP.md`,
`docs/PATCH-NOTES-v14.md`, `docs/PATCH-NOTES-v13.md`, `STATE.md`,
`CHANGELOG.md`, `harness/state/NEXT_SESSION.md`, the live `patches/src/main/kotlin/…`
source, the `sandbox-backup/v14/patches/` registry, the release tags, and the
`docs/audit/2026-11-16-adversarial-review/` reports.

### RD.1 — v12/v14 device test protocol (S) — gates everything
- **Track:** B
- **Status: Implemented, verification pending.** The exact adb protocol is
  written in `docs/v13-ROADMAP.md` RD.1 and re-stated in
  `docs/v14-DEVICE-TEST-CHECKLIST.md`. The formal checklist procedure has
  never been executed, but the device evidence must not be understated:
  **v12 was device-run and produced the first real crash stack** — the
  load-time `bo3` `VerifyError` captured by the user on 2026-11-16, the
  decisive evidence in
  `docs/moe/2026-11-16-v14-logcat/ROOT-CAUSE-ADJUDICATION.md`.
  **v13 has static evidence of the same defect** (bo3 byte-identical across
  v11/v12/v13; miniverify REJECT) and was never device-run — convicted
  unbootable on static grounds. **v14 runtime verification remains pending**
  (verifier-clean on static gates only). **v10 remains the historical
  device-proven baseline** (the last device-proven floor).
- **Evidence:** `STATE.md` device-verdict table (v10 boots; v11/v12 crash
  every launch; v13 not tested, convicted by miniverify; v14 pending);
  `docs/v14-DEVICE-TEST-CHECKLIST.md`.

### RD.2 — Bisection tooling + ledger provenance fix (S)
- **Track:** B
- **Status: Partially implemented.** The patch registry (`sandbox-backup/v14/patches/common.py`,
  `apply.py`) supports `enabled=False` per patch (used to disable AB.1–AB.4 in
  v13/v14) and a `--only`/`--disable` CLI is sketched in the roadmap but the
  `apply.py` in the tree does NOT parse `--disable`/`--only` flags (it only
  reads `apply|verify <c1> <c3> <version>`). The ledger provenance defect
  (all 44 rows claim `version_introduced: v14` instead of the true per-patch
  version) is still present in `sandbox-backup/v14/patches/manifest.json` /
  `PATCHES.md` — every row says `v14`.
- **Evidence:** `sandbox-backup/v14/patches/apply.py` (no flag parsing);
  `sandbox-backup/v14/patches/PATCHES.md` (all "Since = v14").
- **Remaining:** add `--disable`/`--only`/`--list` to `apply.py`; hardcode the
  true `version_introduced` per patch (P1="v5", P6/P7="v6",
  P2.1–P2.9/P3/P4/P5*="v10", PD.6/PD.8/PD.9/PD.10/PV.6/PV.7/PT.3/PN.1="v11",
  AB.1–AB.4="v12", PT.1/PT.3-v14-rewrite="v14").

### RD.3 — Updater hardening pack AB.5–AB.8 (M)
- **Track:** B
- **Status: Partially implemented — design + host-only reference logic done;
  AB.5–AB.8 smali patches BLOCKED on target dex access.**
  AB.1–AB.4 are DISABLED (reverted in v13 after the v12 crash; that causation
  hypothesis was later rejected by the logcat adjudication — they stay
  disabled for the separately documented `k9d` content-hash integrity
  defect, see `updater-hardening-spec.md` §1). AB.5–AB.8 are NOT implemented.
  See [`docs/updater-hardening-spec.md`](updater-hardening-spec.md) for the
  full status, design and blocker; `test_updater_hardening.py` validates the
  reference logic host-only.
- **Evidence:** `sandbox-backup/v14/patches/adblock/updater_redirect.py`
  (`ENABLED = False`); `docs/updater-hardening-spec.md`;
  `sandbox-backup/v14/scripts/test_updater_hardening.py` (GREEN).

### RD.4 — Doc corrections + release hygiene (S)
- **Track:** B (mostly); A (README/CHANGELOG)
- **Status: Implemented and verified.** The 2026-11-16 audit corrected the
  signature scheme (v3-only, was claimed v1+v2+v3) in PATCH-NOTES; pinned v10
  with full sha256 + rollback command; published the audit. The two
  PATCH-NOTES copies (`docs/PATCH-NOTES-v14.md` and
  `sandbox-backup/v14/PATCH-NOTES-v14.md`) are byte-identical. One residual
  doc-accuracy issue is fixed in this audit: `docs/PATCH-NOTES-v14.md` and
  `STATE.md` referenced `scripts/miniverify.py` as a live gate, but the file
  lives at `sandbox-backup/v14/scripts/miniverify.py` (corrected in the
  README "Verification & development tracks" section added by this audit).
- **Evidence:** `docs/PATCH-NOTES-v14.md`, `STATE.md`, README (this audit).

### RD.5 — Close stale open items (S)
- **Track:** B
- **Status: Partially implemented.** STATE.md carries the X1/X2
  retired-superseded verdict (Era-B P1 achieves the first-run skip differently
  and is device-proven in v10). The v12/v13/v14 device-result verdict lines
  are present (v12 CRASH, v13 CONVICTED UNBOOTABLE, v14 pending). Open issues
  #1–#4 on GitHub are NOT triaged in STATE.md (Issues #1 "Force close", #2/#3
  abusive, #4 "Broken startup" — the subject of this audit's Execution 1).
- **Evidence:** `STATE.md`; GitHub issues list.
- **Remaining:** triage Issue #4 (comment posted pointing to
  `docs/issue-4-analysis.md`); close or mark won't-fix on #1/#2/#3.

### RD.6 — arm64-only variant (M)
- **Track:** B
- **Status: Not implemented.** No arm64-only build exists in the sandbox-backup
  or sandbox-storage release. The v9–v14 lineage ships both `armeabi-v7a` and
  `arm64-v8a` libs (the 84 MB 32-bit `libopera.so` cold-start cost remains).
  Gated on RD.3 (must carry the full patch set — the v9 lesson).
- **Evidence:** `STATE.md` (no arm64-only row); `sandbox-storage` release
  assets.

### RD.7 — Externalized updater map + smarter TTL (M, v14+)
- **Track:** B
- **Status: Not implemented / Deferred.** AB.9 (asset override map
  `assets/op/updater_map.json` checked by `f9.u`) and AB.10 (`! Expires:`
  header parsing) are neither implemented nor registered. Deferred until the
  dex-side map proves to be the maintenance bottleneck (per the roadmap note).
- **Evidence:** `docs/v13-ROADMAP.md` RD.7; no implementation in
  `sandbox-backup/v14/patches/`.

### RD.9 — Feature backlog (L, unscheduled)
- **Track:** B
- **Status: Not implemented (backlog).** Custom blocklist UI, news banner ads,
  VPN padlocked rows confirmation, MiniPay full strip, optional
  news/live-scores strips, NTP first-paint freeze, preseeded speed-dial third
  source, VPN location-menu latency. None are registered as patches. The
  `strip.strip_patches` hook is stubbed in `apply.py` but the module does not
  exist.
- **Evidence:** `docs/v13-ROADMAP.md` RD.9; `sandbox-backup/v14/patches/apply.py`
  (commented-out import).

### v1.3.2-ROADMAP items (Track A Morphe bundle, 2026-11-11)
These were requested patches for the Morphe bundle, recon'd against the C1
jadx/smali dumps. None are implemented as Kotlin Morphe patches in the v1.3.0
bundle.

| # | Requested patch | Status | Note |
|---|---|---|---|
| 1 | Remove splash screen | Not implemented (Track A) | Track-B P6/P7 achieve this in the custom APK; not ported to the Morphe bundle. |
| 2 | Remove Rewards button + menu | Not implemented (Track A) | Track-B PT.1/P4 achieve this; not ported. |
| 3 | Unlock all icons + wallpapers | Not implemented (Track A) | Track-B PA.1 achieves this; not ported. |
| 4 | Remove eSIM button + menu | Not implemented (Track A) | Track-B P5/PV.5 achieve this; not ported. |
| 5 | Remove "Set as default" notice | Not implemented (Track A) | Track-B PT.3 achieves this; not ported. |
| 6 | Disable trending searches | Not implemented (Track A) | Track-B PD.3 achieves this; not ported. |
| 7 | Remove premium VPN locations | Not implemented (Track A) | Track-B PV.1 achieves this; not ported. |
| 8 | Adblock defaults + tracker blocker ON + Secure DNS | Not implemented (Track A) | Recon complete (`evidence/adblock-defaults-recon.md`, `scripts/abp_manifest_patch.py`); Track-B PD.1/PD.4/PD.5/PD.6/PD.7/PD.9 achieve this; not ported to the Morphe bundle. |

**The v1.3.2-ROADMAP is a Track-A wishlist that was realised in Track B
(custom APK) instead.** This is the single biggest track-confusion risk in
the documentation: a reader of `docs/v1.3.2-ROADMAP.md` could believe the
Morphe bundle does these things. It does not. The README (updated by this
audit) now states this explicitly.

---

## 3. Duplicate / contradictory / outdated entries found

1. **`scripts/miniverify.py` path mismatch** — `docs/PATCH-NOTES-v14.md`,
   `STATE.md` and `harness/state/NEXT_SESSION.md` cite `scripts/miniverify.py`;
   the file is at `sandbox-backup/v14/scripts/miniverify.py`. **Fixed** in the
   README "Verification & development tracks" section (this audit).
2. **v1.3.2-ROADMAP vs Morphe bundle scope** — the roadmap lists 8 patches as
   if planned for the Morphe bundle; they were actually built in Track B.
   **Clarified** in §2 above and in the README.
3. **Ledger provenance** — every patch in `sandbox-backup/v14/patches/PATCHES.md`
   claims `Since = v14`; the true per-patch versions differ (RD.2). **Documented**
   as a Partially-implemented RD.2 residual.
4. **Issue #4 vs Issue #1** — both report a startup crash; Issue #4 has detail
   + screenshots, Issue #1 is a bare "Force close." **Triaged** in Execution 1
   (comment on #4; #1 is low-information).

Historical records are preserved — no roadmap item was deleted.

---

## 4. Remaining work (priority order)

1. **Collect the v14 device verdict** (RD.1) — install v14, run the
   `docs/v14-DEVICE-TEST-CHECKLIST.md` procedure, record PASS/FAIL per row.
   This gates every downstream item.
2. **Collect the Issue #4 reporter's `vogelkop-diag.log`** (Track A) — the
   diagnostics patch writes it; it pins the Track-A crash root cause the way
   the v12 logcat pinned the Track-B `bo3` defect. See
   `docs/issue-4-analysis.md` §5.
3. **Implement RD.2** — add `--disable/--only/--list` to `apply.py`; fix the
   ledger `version_introduced` provenance. Small (S).
4. **Implement AB.5–AB.8** (RD.3) — blocked on target dex access; the design
   and host-only reference logic are ready (`docs/updater-hardening-spec.md`,
   `test_updater_hardening.py`).
5. **Triage Issues #1–#3** — #1 (Force close) needs a diag log; #2/#3 are
   abusive (close or mark won't-fix).
6. **RD.6 arm64-only variant** — after RD.3 and the v14 verdict.
7. **Track-A feature port** — if the Morphe bundle should gain the v1.3.2
   wishlist features, port the Track-B smali patches to Kotlin Morphe patches
   (large effort; separate decision).
