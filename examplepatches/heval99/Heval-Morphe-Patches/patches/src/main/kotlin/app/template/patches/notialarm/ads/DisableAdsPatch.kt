package app.template.patches.notialarm.ads

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_NOTIALARM
import app.template.patches.shared.addInstructionsChecked

/**
 * NotiAlarm shows ads only through Google's next-generation Mobile Ads SDK, driven by the developer's
 * wrapper com.soosu.nextgen.admobnative (no mediation adapters are bundled). Every ad surface
 * (splash and foreground app-open, the detail interstitial, the native alert ad, the exit banner) is
 * gated by the consent answer AdmobConsentManager.canRequestAds: the app's gate ow2.a()/b() and
 * AppApplication.d()/b() read it, ow2.c() only initializes the SDK when it is true, and the SDK is
 * what the app-open manager and the AppApplication loaders check (MobileAds.isInitialized,
 * AdmobInitializer.isInitialized) before they load anything. Answering false means the SDK is never
 * initialized, so nothing is requested and nothing is shown, and no other MobileAds static is called
 * (rule 9: every other MobileAds static the wrapper calls is only reached after initialize).
 */
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes ads.",
) {
    compatibleWith(COMPATIBILITY_NOTIALARM)

    execute {
        // 1. canRequestAds reads false: the ad gate fails closed, the SDK is never initialized.
        CanRequestAdsFingerprint.method.returnEarly(false)

        // 2. gatherConsent is a suspend function resolving to a Boolean. Return a boxed FALSE at
        // once (a plain value, not COROUTINE_SUSPENDED, is a valid synchronous result) so the UMP
        // consent form is not shown (the privacy options form the user opens is untouched) and the awaiting splash flow carries on without ads.
        GatherConsentFingerprint.method.addInstructionsChecked(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
        )
    }
}
