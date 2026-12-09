package app.notknownn.patches.oktransport

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.notknownn.patches.oktransport.Constants.COMPATIBILITY_OKTRANSPORT

@Suppress("unused")
val oktAdsPatch = patch(
    name = "Disable ads",
    description = "Removes ads.",
    default = true
) {
    compatibleWith(COMPATIBILITY_OKTRANSPORT)

    execute {
        // Lo4/p.invokeSuspend(Object)Object - master switch.
        // Both consent paths converge here (initAdmobWithConsents -> Lo4/t case 3, and
        // initAdmobWithoutConsents -> Lo4/t case 0), plus the form-dismissed listener Lo4/j.
        // Returning Unit skips MobileAds.initialize, leaves MainActivity.D=false, so y() no-ops
        // and the Lo4/f preload loop never runs. Lq3/h->a is the method's own normal return
        // (.locals 5, so v0 is valid); do NOT use Lv3/a (COROUTINE_SUSPENDED).
        val mobileAdsInitMethod = MobileAdsInitFingerprint.methodOrNull
            ?: MobileAdsInitFallbackFingerprint.methodOrNull
            ?: throw PatchException("Could not find the OK Transporte Madrid ad-init coroutine (Lo4/p).")

        mobileAdsInitMethod.addInstructions(
            0,
            """
                sget-object v0, Lq3/h;->a:Lq3/h;
                return-object v0
            """
        )

        // Loktransit/MainActivity.y()V - single banner choke point.
        // Covers all six banner formats and the onConfigurationChanged re-request.
        // .locals 4; return-void needs no register.
        BannerFingerprint.method.addInstructions(0, "return-void")

        // Lo4/G.b(Lo4/c;)V - interstitial load. .locals 16; return-void needs no register.
        val interstitialLoadMethod = InterstitialLoadFingerprint.methodOrNull
            ?: InterstitialLoadFallbackFingerprint.methodOrNull
            ?: throw PatchException("Could not find the OK Transporte Madrid interstitial loader (Lo4/G.b).")

        interstitialLoadMethod.addInstructions(0, "return-void")

        // Lo4/G.k(Lo4/e;)Z - interstitial show gate. .locals 5; v0 is valid.
        InterstitialShowFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        // LB1/i.b(Lo4/c;)V - app-open load. .locals 16; return-void needs no register.
        val appOpenLoadMethod = AppOpenLoadFingerprint.methodOrNull
            ?: AppOpenLoadFallbackFingerprint.methodOrNull
            ?: throw PatchException("Could not find the OK Transporte Madrid app-open loader (LB1/i.b).")

        appOpenLoadMethod.addInstructions(0, "return-void")

        // LB1/i.k(Lo4/e;)Z - app-open show gate. .locals 5; v0 is valid.
        AppOpenShowFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }
}
