package app.template.patches.fotmob.ads

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.fotmob.remoteconfig.RemoteConfigBooleanFingerprint
import app.template.patches.shared.Constants.COMPATIBILITY_FOTMOB
import app.template.patches.shared.addInstructionsWithLabelsChecked

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Turns off FotMob's ads, as for FotMob+ members."
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    // Rule 9 (2026-11-22 audit): 242 has no legacy com.google.android.gms.ads.MobileAds class
    // (apkanalyzer: class not found; the com.google.android.gms.ads package itself is there with 45
    // methods, but none of them is MobileAds), no "Initializing on calling thread" log line
    // and no call to that class; the ads come from the next-gen SDK (ads_mobile_sdk/*). So the shared
    // neutraliseMobileAdsStatics has nothing to act on. No MobileAds method is no-opped here: FotMob
    // itself skips the ads initialisation and the ad slots behind shouldShowAds().
    execute {
        // shouldShowAds() answers false, the path FotMob takes for FotMob+ subscribers. Its
        // callers (20 in 239) include the MobileAds initialisation, which then never runs, and
        // the screens that set up ad slots.
        val shouldShowAds = ShouldShowAdsFingerprint.method
        if (shouldShowAds.implementation == null) {
            throw PatchException("FotMob shouldShowAds() has no implementation")
        }
        shouldShowAds.returnEarly(false)

        // 2026-11-03 (startup): the Meta Audience Network and Vungle startup providers answer
        // "created" at once, so neither SDK initialises on cold start. Nothing loads their ads
        // once shouldShowAds() is false.
        listOf(AudienceNetworkProviderFingerprint, VungleProviderFingerprint).forEach { fingerprint ->
            val provider = fingerprint.method
            if (provider.implementation == null) {
                throw PatchException("${provider.definingClass}->onCreate has no implementation")
            }
            provider.returnEarly(true)
        }

        // 2026-11-29 (242): FotMob's own house ads (cross-promotion slots) come from the Remote Config
        // boolean "show_house_ads" (read by a10.invokeSuspend). The Remote Config boolean getter
        // answers false for that key before it asks Remote Config. Patch-time, no switch: the key is
        // compared with String.equals, so every other key runs the stock getter.
        val configGetter = RemoteConfigBooleanFingerprint.method
        val getterCode = configGetter.implementation
            ?: throw PatchException("FotMob Remote Config boolean getter has no implementation")
        if (getterCode.registerCount < 3 || getterCode.registerCount - 2 > 15) {
            throw PatchException("FotMob Remote Config boolean getter has unexpected registers (${getterCode.registerCount})")
        }
        configGetter.addInstructionsWithLabelsChecked(
            0,
            """
                const-string v0, "show_house_ads"
                invoke-virtual { v0, p0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :heval_stock
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("heval_stock", configGetter.getInstruction(0)),
        )
    }
}
