# Instagram patches

A standalone [Morphe](https://morphe.software/) bundle for Instagram. Patches are individually optional and target different validated APK versions.

## Hide notification prompts

Removes Instagram notification opt-in prompts **without disabling notifications**. It does not touch permission APIs, push delivery, or per-account notification settings.

## What is hidden

- Feed and Direct inbox notification opt-in nudges
- Activity-feed notification upsell row
- Onboarding permission upsell
- The notification_permission_prompt Quick Promotion (other promotions remain)
- Direct-thread reachability banner
- Shared notification reachability reminders in Direct, activity, and profile
- Delayed permission prompts and re-foreground reachability toast
- Profile notification ViewStub

### Notification patch compatibility

- **Instagram 454.0.0.13.77** (com.instagram.android) — pinned to the FeurStagram 454.0.0.13.77 APK against which the original implementation has been verified.
- **Instagram 456.0.0.53.78** — ported all eleven notification-specific classes from GramForge, including shared reachability gates, Direct empty-state and Reel sharing prompts.
- Other Instagram builds are **not** claimed compatible. Class names are obfuscated; patch matching must fail rather than change unrelated methods when they move.

## Installation

Add [this repository](https://morphe.software/add-source?github=brandonp2412/instagram-patches) as a patch source in [Morphe Manager](https://morphe.software/). Select **Hide notification prompts** while patching the matching APK.

## Source and validation

Ported from [GramForge's notification-nudge patch](https://github.com/brandonp2412/GramForge/blob/dc7eceb33c5761d40cd10d3473f5e5867a3ac6b7/tools/patch-notification-nudges.py). The original Python patch checks a decoded APK for all expected notification-specific anchors before touching anything. The Kotlin implementation uses targeted method fingerprints and preserves unrelated Quick Promotions, Direct-thread banners, and profile UI.

### Verification status

- The official Morphe Desktop 2.1.1 CLI applied the patch to the 454.0.0.13.77 APK with --validate enabled and modified exactly 12 expected classes.
- Morphe Desktop 2.4.0 applied the 456 patch with validation enabled and modified eleven classes.
- Decompiled smali comparison confirms only the expected notification presentation checks and branch guards were modified.
- A disposable Android 15 emulator installed the patched APK, displayed the Instagram welcome screen, and produced no crash reports.
- **Authenticated feed/DM notification-prompt behavior and push delivery have not been verified on a logged-in account**; please report any remaining opt-in prompts or regressions.

For reproducing verification:

1. Use the original 454.0.0.13.77 FeurStagram APK, legally obtained separately.
2. Build the Morphe bundle with ./gradlew :patches:buildAndroid.
3. Apply only **Hide notification prompts** in Morphe Desktop/CLI.
4. Validate no notification API code was patched, confirm all listed UI nags are hidden, and test real message notifications.

No APK, signing key, or third-party application code is included.

## Hide follow recommendations

An independent [Morphe](https://morphe.software/) patch bundle to hide suggested accounts to follow, profile recommendation carousels and suggestions in follow requests.

Requires **FeurStagram 456.0.0.53.78** (com.instagram.android). It does not require GramForge or the notification patch. Stock Instagram is not supported: the feed filter uses FeurStagram hooks.

The original [GramForge implementation](https://github.com/brandonp2412/GramForge/blob/main/tools/patch-follow-recommendations.py) was confirmed working on a Samsung Galaxy S25. This port uses the same four hooks; normal posts, Reels, sharing and real follow requests are not targeted.


Select **Hide follow recommendations** on the matching FeurStagram APK. Morphe Desktop 2.1.1 with `--validate` successfully applied the standalone patch to FeurStagram 456, modifying exactly four classes and rebuilding and signing successfully. The standalone port has not yet been exercised in a logged-in account.

## Hide reel author comments

Filters comments and loaded replies written by the owner of a Reel, including pinned comment rows. Compares account IDs on the display list rather than matching text or usernames. Non-Reel posts and reply controls are not targeted. Compatible with stock Instagram 456.0.0.53.78.

Morphe Desktop applied this patch with `--validate`, modifying one class. Authenticated end-to-end testing on Waydroid used an isolated previous-generation clone and the same live [Reel](https://www.instagram.com/reel/DgOE3MQzubU/) before and after applying the patch. The author’s reply was visible without the patch, absent with it, restored when the baseline was reinstalled, and absent again when the patch was reapplied. Neighboring comments and both reply pagination controls remained visible. Android ART rejected the initial inline branch implementation; the corrected patch moves its control flow into a separate helper method and passed the live test. Pinned comments and ordinary non-Reel posts were not separately exercised in this run.

## Patch list

<!-- PATCHES_START EXPANDED -->
> **[v2.0.1](https://github.com/brandonp2412/instagram-patches/releases/tag/v2.0.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;3 patches total
<details open>
<summary>📦 Instagram (FeurStagram)&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**Package name:** `com.instagram.android`

**🎯 Supported versions:**

| 456.0.0.53.78 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide follow recommendations](#hide-follow-recommendations) | Hide suggested accounts to follow without hiding normal posts or sharing. Requires FeurStagram 456.0.0.53.78. |  |
| [Hide notification prompts](#hide-notification-prompts) | Hide Instagram's notification opt-in nags without disabling notifications. |  |
| [Hide reel author comments](#hide-reel-author-comments) | Hide comments written by the author of a Reel on their own Reel. |  |

</details>

<!-- PATCHES_END -->

## License

[GPL-3.0](LICENSE). Not affiliated with Instagram, Meta, Morphe, or HushGram.
