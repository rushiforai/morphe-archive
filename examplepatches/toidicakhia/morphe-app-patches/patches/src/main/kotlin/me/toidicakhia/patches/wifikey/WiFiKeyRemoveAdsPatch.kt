package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeyRemoveAdsPatch = patch(name = "Remove ads",
    description = "Removes splash, interstitial, banner and native ads, including ads triggered from WebView pages.",
    default = true) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Native slots: force every AdManagerConfig switch off so the app
        // takes its built-in ads-disabled paths.
        listOf(WiFiKeyShowAccessAdFingerprint, WiFiKeyShowBrowserAdFingerprint, WiFiKeyShowBrowserTabAdFingerprint,
            WiFiKeyShowColdAdFingerprint, WiFiKeyShowConBannerAdFingerprint, WiFiKeyShowConSucAdFingerprint,
            WiFiKeyShowDialogAdFingerprint, WiFiKeyShowHotAdFingerprint, WiFiKeyShowMineBannerAdFingerprint,
            WiFiKeyShowPointsBannerAdFingerprint,
            WiFiKeyShowToolTabAdFingerprint, WiFiKeyShowToolTabAd2Fingerprint).forEach { fingerprint ->
            fingerprint.matchSingle().method.addBoolSwitchGate(
                "removeAds",
                false,
                "wifikey_extra_ads_continue",
            )
        }

        // WebView/JS-bridge ads load through BaseView.d without consulting
        // AdManagerConfig. Fail the load with the same code the app itself
        // uses for a missing ad view, so callers (splash screens, banners
        // and the JS bridge) take their existing no-ad handling instead of
        // waiting for an ad that will never arrive.
        WiFiKeyAdLoadFingerprint.matchSingle().method.addInstructions(
            0,
            wrapEarlyReturnBlock(
                "removeAds",
                """
                if-eqz p3, :wifikey_skip_fail
                const/16 v0, -0x9
                const-string v1, "adview is null"
                invoke-virtual {p3, v0, v1}, Lcom/halo/wk/ad/listener/WkAdListener;->onAdFailedToLoad(ILjava/lang/String;)V
                :wifikey_skip_fail
                return-void
                """.trimIndent(),
                "wifikey_extra_ads_continue",
            ),
        )
    }
}
