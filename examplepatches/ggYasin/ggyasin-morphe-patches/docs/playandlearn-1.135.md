# PlayAndLearn 1.135 ARM64 local content-consumer patch

## Input

Google Play, no version override, served `com.bimiboo.playandlearn` 1.135 / 1281 on 2026-12-23. Complete publisher-signed base and ARM64 split; both signers SHA-256 `4ffd5fb0b29e017a1550f6513bf10b958cbf4cdf85af9747318be4743ff004e4`. Base SHA-256 `cd5ac5c4d82e468592fa5ad499c94acfda855295603d14dfe6e4aa1607397ec3`; split SHA-256 `1630e6cadace222b107639cec3573bb4392d25cc1f2b11347e701ebcdd97f116`. Original `libil2cpp.so`: 101312928 bytes, SHA-256 `e4b454ee32967bb67e04fbe36c52c2792fd4f174e401f6922970c7ad7a127e54`. IL2CPP metadata version 39. The account/device may receive a different staged release.

## Six local consumers

Each offset below is a **file offset**, obtained from the executable PT_LOAD mapping, not an IL2CPP virtual address. The exact full native SHA is checked after normalizing only these six sites; unknown bytes/other edits are rejected before writes.

- `0x28e7dbc` (`400b0036` → `1f2003d5`): `MainMenuStateSwitcher.iz.MoveNext` selects its existing all-button open menu presentation after calling the ownership helper. The original TBZ took the free-play timer/lock path for false.
- `0x28d7c40` (`20050036` → `29000014`): `MainMenuGameButton.cpy` routes click to its existing coroutine and `gameSceneName` scene loader instead of the locked/paywall branch, preserving drag/animation/launch-in-progress guards. The original `cya` result is a Boolean with **true=locked**, not an Opened=0 enum.
- `0x28a423c` (`f303012a` → `33008052`): `Counting.TurnOffColliders.biu` uses enabled=true for its serialized Collider2D list, including later event callbacks; false otherwise disables those colliders.
- `0x28e631c` (`a0040036` → `1f2003d5`): `MainMenuStateSwitcher.cyq` follows the owned-style camera path instead of free-rotation, to avoid using a rotating dictionary not initialized by the all-button menu path.
- `0x2887394` (`a0040036` → `1f2003d5`): per-scene `BuyFullVersionController.Start` selects the existing open-scene setup when the launched game is not in the rotating free list. That path sets the controller's local static access flag and disables its blocker Image via `ClickBlocker.dtq`; other purchase/restore methods remain intact.
- `0x2951a94` (`a0000036` → `1f2003d5`): `Bimiboo.Paywall.ClickBlocker.dtp` takes its existing true route on pointer-down, disabling its serialized blocker Image instead of tail-calling `BuyFullVersionController.ze` for a paywall. This keeps later tap/callback rechecks consistent without rewriting global ownership.

This is an opt-in app-specific native change. No global ownership, store receipt, subscription, cryptographic or signing routine is modified. Independent static trace and raw listings are retained outside the source tree in `playandlearn-2026-12-23/review/independent-report.md` and `independent-findings.json`.

## Verification and limits

The original v1.14 release was incomplete: opening a GameN from its menu still left a separately wired in-scene paywall overlay. Independent review identified enabled, reciprocal `ClickBlocker`/`BuyFullVersionController`/Image references in all 30 built GameN scenes. The in-scene branch and setup are separate from the earlier four edits; see `playandlearn-2026-12-23/review/scene-paywall-rootcause.md` and `scene-click-second-opinion.md` in the analysis workspace. A failing-first regression on the official v1.14 MPP recorded a missing fifth/sixth production edit; executing its actual native scene-setup branch with unowned/non-free results reached the blocked path (`0x288b428`) rather than the open setup (`0x288b398`).

The production validator test asserts exactly six instruction edits, idempotency, upgrade from the v1.14 four-site image, incremental completion from each one-site edit, and rejection of unknown sites, unrelated mutations, truncation and other-app images. A separate ARM64 branch regression requires local open-scene setup and pointer-down disable-Image paths for both modeled ownership results. Run both against the rebuilt official bundle and compare its APK against an independently merged no-patch baseline; require every other payload to match and verify ZIP alignment and package metadata. Record actual results in a build report, not this source document.

**Static asset inventory:** independent parsing of the original base APK found 30 serialized `MainMenuGameButton` instances whose `gameSceneName` values resolve to built-in `Game1`–`Game30`; all 30 game scenes and ten support scenes are present in Unity BuildSettings. Four `TurnOffColliders` components were found in three of those game scenes, not all 30. By contrast all 30 scenes serialize an enabled `ClickBlocker` and Image wired to their controller. The inspectable original evidence is retained in `playandlearn-2026-12-23/review/` outside this source tree.

**No Android/Unity gameplay test has been performed on the corrected build.** Static scene wiring and isolated native branch tests do not prove live raycast behavior, actual scene play, or absence of other dynamically instantiated blockers. A separate ownership-dependent `BackButtonsSwitcher` path exists in native code but no serialized instance was found in the included scenes; this patch does not change it. Other restore/prompt/session UX can remain. No legitimate private signing key matching an installed modded app has been identified; an unsigned verification APK cannot update an existing installation. Preserve the publisher originals and never replace the owner's signing identity with a new one.
