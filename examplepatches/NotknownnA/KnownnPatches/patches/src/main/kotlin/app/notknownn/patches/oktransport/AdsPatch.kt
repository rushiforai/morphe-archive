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
        // Master switch. 1.53: LP4/u.invokeSuspend -> kotlin.Unit (LR3/i->a); 1.51: Lo4/p ->
        // kotlin.Unit (Lq3/h->a). Returning Unit skips the SDK init, leaves MainActivity.D=false,
        // so y() no-ops and the loader loop never runs; .locals 5 in both (v0 valid). Do NOT
        // use Lv3/a (COROUTINE_SUSPENDED), and do NOT pair a primary LP4/t fingerprint with the
        // LP4/t.<init> fallback (they resolve to different methods: t vs u).
        val mobileAdsInitV153 = MobileAdsInitV153Fingerprint.matchSingleOrNull("1.53 LP4/u.invokeSuspend")
            ?: MobileAdsInitV153FallbackFingerprint.matchSingleOrNull("1.53 LP4/t.<init>")

        if (mobileAdsInitV153 != null) {
            mobileAdsInitV153.addInstructions(
                0,
                """
                    sget-object v0, LR3/i;->a:LR3/i;
                    return-object v0
                """
            )
        } else {
            val mobileAdsInitV151 = MobileAdsInitFingerprint.matchSingleOrNull("1.51 Lo4/p.invokeSuspend")
                ?: MobileAdsInitFallbackFingerprint.matchSingleOrNull("1.51 Lo4/o.<init>")
                ?: throw PatchException(
                    "Could not find the OK Transporte Madrid ad-init coroutine " +
                        "(1.53 LP4/u.invokeSuspend or 1.51 Lo4/p.invokeSuspend)."
                )
            mobileAdsInitV151.addInstructions(
                0,
                """
                    sget-object v0, Lq3/h;->a:Lq3/h;
                    return-object v0
                """
            )
        }

        // Loktransit/MainActivity.y()V - single banner choke point, unchanged on both builds.
        // Covers all six banner formats and the onConfigurationChanged re-request.
        // .locals 4; return-void needs no register.
        BannerFingerprint.method.addInstructions(0, "return-void")

        // Interstitial load. 1.53: LE3/c.k(LP4/c;)V (.locals 16); 1.51: Lo4/G.b(Lo4/c;)V.
        val interstitialLoadMethod = InterstitialLoadV153Fingerprint.matchSingleOrNull("1.53 LE3/c.k")
            ?: InterstitialLoadV153FallbackFingerprint.matchSingleOrNull("1.53 LE3/c.k unit literal")
            ?: InterstitialLoadFingerprint.matchSingleOrNull("1.51 Lo4/G.b")
            ?: InterstitialLoadFallbackFingerprint.matchSingleOrNull("1.51 Lo4/G.b unit literal")
            ?: throw PatchException(
                "Could not find the OK Transporte Madrid interstitial loader " +
                    "(1.53 LE3/c.k or 1.51 Lo4/G.b)."
            )
        interstitialLoadMethod.addInstructions(0, "return-void")

        // Interstitial show gate. 1.53 structural tq1 filter (disambiguates LE3/c.h from
        // LA4/m.h); class-pinned fallback; 1.51 Lo4/G.k. .locals 5; v0 is valid.
        val interstitialShowMethod = InterstitialShowV153Fingerprint.matchSingleOrNull("1.53 LE3/c.h (tq1)")
            ?: InterstitialShowV153FallbackFingerprint.matchSingleOrNull("1.53 LE3/c.h")
            ?: InterstitialShowFingerprint.matchSingleOrNull("1.51 Lo4/G.k")
            ?: throw PatchException(
                "Could not find the OK Transporte Madrid interstitial show gate " +
                    "(1.53 LE3/c.h or 1.51 Lo4/G.k)."
            )
        interstitialShowMethod.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        // App-open load. 1.53: LA4/m.k(LP4/c;)V (.locals 16); 1.51: LB1/i.b(Lo4/c;)V.
        val appOpenLoadMethod = AppOpenLoadV153Fingerprint.matchSingleOrNull("1.53 LA4/m.k")
            ?: AppOpenLoadV153FallbackFingerprint.matchSingleOrNull("1.53 LA4/m.k unit literal")
            ?: AppOpenLoadFingerprint.matchSingleOrNull("1.51 LB1/i.b")
            ?: AppOpenLoadFallbackFingerprint.matchSingleOrNull("1.51 LB1/i.b unit literal")
            ?: throw PatchException(
                "Could not find the OK Transporte Madrid app-open loader " +
                    "(1.53 LA4/m.k or 1.51 LB1/i.b)."
            )
        appOpenLoadMethod.addInstructions(0, "return-void")

        // App-open show gate. 1.53 structural cl filter (disambiguates LA4/m.h from LE3/c.h).
        // .locals 5; v0 is valid.
        val appOpenShowMethod = AppOpenShowV153Fingerprint.matchSingleOrNull("1.53 LA4/m.h (cl)")
            ?: AppOpenShowV153FallbackFingerprint.matchSingleOrNull("1.53 LA4/m.h")
            ?: AppOpenShowFingerprint.matchSingleOrNull("1.51 LB1/i.k")
            ?: throw PatchException(
                "Could not find the OK Transporte Madrid app-open show gate " +
                    "(1.53 LA4/m.h or 1.51 LB1/i.k)."
            )
        appOpenShowMethod.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }
}
