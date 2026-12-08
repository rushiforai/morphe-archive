# Tinder X0R — Third-Party Notices & Attributions (`THIRD_PARTY_NOTICES.md`)

Tinder X0R (`extensions/tinder/` and `patches/src/main/kotlin/app/zaxor/patches/tinder/`) is licensed under the **GNU General Public License v3.0 (GPL-3.0)**, consistent with the root `kazexor-patches` repository and Morphe patch ecosystem.

---

## Upstream Open-Source Credits (GPL-3.0)

1. **WaggBR — `Wagg13Patch_Morphe`**  
   - URL: https://github.com/WaggBR/Wagg13Patch_Morphe  
   - License: GPL-3.0  
   - Attribution: Original Morphe research and concepts for Tinder Unlimited Rewind, Distance First on swipe cards, Block User Button (repurposing First Impression), Swipe/AdRec/Nimbus ad removal, Sponsored chat message filtering, Offer Pill & Plan Banner hiding, Upsell Dialog dismissal, Google Ads WebView `Profile.preconnect` crash fix, App Info Version Badge, and official certificate signature spoofing for FCM push notifications. Re-implemented in Tinder X0R with zero hardcoded R8 descriptors, live runtime toggles, and strict own-UID isolation.

2. **Kirby1997 — `morphe-patches`**  
   - URL: https://github.com/Kirby1997/morphe-patches  
   - License: GPL-3.0  
   - Attribution: Original Morphe research and concepts for Tinder `17.41.0` Likes You Gold upsell modal suppression, Watch-an-Ad rewarded video bottom sheets (Bouncer & Rewind), `LaunchPaywallFlow` & `PaywallDialogFragment` opt-in paywall suppression, and manual-settings-safe CMP/TCF consent prompt suppression. Ported and upgraded to Tinder `17.45.0` with dynamic resource/string anchoring and live toggleability.

3. **AWTMODS — `AWT-Patches`**  
   - URL: https://github.com/AWTMODS/AWT-Patches  
   - License: GPL-3.0  
   - Attribution: Early community Tinder ad, banner, and paywall surface discovery references.

4. **MorpheApp — `morphe-patches`**  
   - URL: https://github.com/MorpheApp/morphe-patches  
   - License: GPL-3.0 (with Section 7c Project Name Restriction — see root [`NOTICE`](../../NOTICE))  
   - Attribution: Morphe Patcher 2.7 framework, universal `Disable Play Store auto-updates` (`Int.MAX_VALUE` + `PackageInfo` restoration) pattern, `Change package name` manifest rewriting concepts, and link sanitization / display refresh / haptics patterns.

5. **SysAdminDoc — `HushThreads` / `HushGram` / `HushMessenger`**  
   - License: GPL-3.0  
   - Attribution: Inspiration for non-root in-app settings hub ergonomics, `Master Pause`, CrashGuard Safe Mode, allowlisted JSON backup/restore, and hardened PBKDF2/Biometric App Lock design patterns.
