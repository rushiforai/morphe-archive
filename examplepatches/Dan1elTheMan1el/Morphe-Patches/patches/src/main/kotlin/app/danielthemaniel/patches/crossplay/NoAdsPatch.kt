package app.danielthemaniel.patches.crossplay

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

// =====================================================================================
// No Ads (com.nytimes.wordgame 2.39.0)
//
// The only intrusive ads in the NYT Games app are the interstitials shown between
// puzzles for non-subscribers, driven by NYT's own layer:
//   com.nytimes.android.ads.interstitial.manager.InterstitialAdManager  (kept unobfuscated)
//
// Its show() is already written so that no ad = clean skip:
//
//   public boolean show(c50 host) {
//       if (isAdAvailable$interstitial()) {
//           launchInterstitialDialog$interstitial(host);   // <- the dialog we don't want
//           return true;
//       }
//       clearInterstitialAd$interstitial();                // <- app's own "no ad" path
//       return false;
//   }
//
// So the narrowest possible gate is isAdAvailable$interstitial() -> false. show() then
// always takes its own else-branch (clears any cached ad, returns false), the dialog is
// never launched, and no caller is left awaiting an ad callback — the app already handles
// "no ad available" gracefully as its normal path.
//
// show() -> false is also stubbed as belt-and-suspenders in case a future caller invokes
// launchInterstitialDialog directly.
// =====================================================================================

private const val INTERSTITIAL_AD_MANAGER =
    "Lcom/nytimes/android/ads/interstitial/manager/InterstitialAdManager;"

@Suppress("unused")
val noAdsPatch = patch(
    name = "No Ads",
    description = "Disables the between-puzzle interstitial ads by forcing NYT's interstitial " +
        "ad manager to report no ad available. The app's own built-in \"no ad\" path then runs, " +
        "so no ad dialog is ever shown.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CROSSPLAY)

    execute {
        val adManager = mutableClassDefBy(INTERSTITIAL_AD_MANAGER)

        // Primary gate: no interstitial is ever "available".
        adManager.methods
            .first { it.name == "isAdAvailable\$interstitial" && it.returnType == "Z" }
            .addInstructions(
                0,
                """
                const/4 v0, 0x0
                return v0
                """.trimIndent(),
            )

        // Belt-and-suspenders: show() never reports a shown ad.
        adManager.methods
            .first {
                it.name == "show" &&
                    it.parameterTypes.size == 1 &&
                    it.parameterTypes[0] == "Lc50;" &&
                    it.returnType == "Z"
            }
            .addInstructions(
                0,
                """
                const/4 v0, 0x0
                return v0
                """.trimIndent(),
            )
    }
}
