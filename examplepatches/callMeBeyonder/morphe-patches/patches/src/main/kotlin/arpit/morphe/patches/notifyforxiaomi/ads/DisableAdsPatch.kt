package arpit.morphe.patches.notifyforxiaomi.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import arpit.morphe.patches.notifyforxiaomi.shared.Constants.COMPATIBILITY_NOTIFYFORXIAOMI

/**
 * Disables banner and interstitial ads (Google AdMob only; no other ad SDK is present).
 *
 * - Banner creation (`Lnx9;->a(...)Z`) returns `false` without adding a view, and
 *   banner load (`Lnx9;->c()V`) returns immediately, so no banner is ever rendered.
 *   Callers only use the creation result for an analytics event, so `false` is safe.
 * - Interstitial: at the `InterstitialAd.show` site in the loaded callback
 *   (`kx9.onAdLoaded`), the ad is not shown; instead the stored one-shot
 *   continuation (`Lmn7;`, which implements `Runnable`) is run, mirroring the
 *   app's own throttled (<120 s) branch in the same method. Register `v3` was
 *   verified in smali to hold that continuation at the show site
 *   (`iget-object v3, p0, Lkx9;->a:Lmn7;` at `kx9.smali:1093`, consumed by
 *   `invoke-virtual {v3}, Lmn7;->run()` at line 1177, unchanged in between).
 *   The loaded ad object is still stored by the callback, so the pre-loaded
 *   dialog method below is also neutralized.
 * - The pre-loaded interstitial dialog (`Lnx9;->e(Activity)`) returns immediately,
 *   so the "ads_interstitial_before_show" confirmation dialog never appears.
 *
 * Smali-verified against classes3 `nx9.smali` / `kx9.smali` (see Fingerprints.kt).
 *
 * Known limits / device-test notes:
 * - The rewarded ad (`mx9.onAdLoaded` in AiSettings) is intentionally NOT patched:
 *   it grants AI-feature currency with server-side verification options attached,
 *   so suppressing it would remove the only way to earn the reward.
 * - On the pre-loaded interstitial path (ad already loaded, dialog shown via
 *   `nx9.e`), the post-ad action is normally triggered by the ad's paid-event
 *   listener; with the dialog suppressed that path no longer runs the action.
 *   The fresh-load path above does run the continuation. Verify on device.
 * - `MobileAds.initialize` in the manager constructor is left intact on purpose:
 *   other helpers (`nx9.d`, visibility/destroy) expect an initialized SDK and a
 *   possibly-null AdView field, both of which remain safe.
 */
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Disables banner and interstitial ads. Banners are never created or loaded, " +
        "interstitials are never shown (the post-ad action still runs), and the pre-ad " +
        "confirmation dialog is suppressed. The rewarded ad that grants AI credits is " +
        "left untouched because it is server-verified.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NOTIFYFORXIAOMI)

    execute {
        // Banner creation — return false without creating/adding the AdView.
        BannerCreationFingerprint.method.returnEarly(false)

        // Banner load — never load into the (now never created) AdView.
        BannerLoadFingerprint.method.returnEarly()

        // Pre-loaded interstitial dialog — never show the confirmation dialog.
        InterstitialPreShowDialogFingerprint.method.returnEarly()

        // Interstitial show site — replace `InterstitialAd.show` with running the
        // stored one-shot continuation held in v3 (see KDoc), exactly like the
        // app's own throttled branch. `mn7` implements Runnable, so the interface
        // call dispatches to its guarded run().
        val method = InterstitialLoadedCallbackFingerprint.method
        val showIndex = InterstitialLoadedCallbackFingerprint.instructionMatches.last().index
        method.replaceInstruction(showIndex, "nop")
        method.addInstructions(
            showIndex,
            """
                if-eqz v3, :morphe_skip_continuation
                invoke-interface {v3}, Ljava/lang/Runnable;->run()V
                :morphe_skip_continuation
                nop
            """,
        )
    }
}
