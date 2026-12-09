package app.notknownn.patches.accuweather

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.notknownn.patches.accuweather.Constants.COMPATIBILITY_ACCUWEATHER

@Suppress("unused")
val accuAdsPatch = patch(
    name = "Disable ads",
    description = "Removes ads.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ACCUWEATHER)

    execute {
        // Lpn9;->a(Ln32;)Ljava/lang/Object; - the single pre-load gate shared by the app-open and
        // interstitial flows. Returns Boolean "showAds"; all three consumers check-cast to
        // java.lang.Boolean and call booleanValue(), so returning a real Boolean.FALSE is safe
        // (null would NPE, COROUTINE_SUSPENDED would hang). Keep the method's own .locals 4, so
        // v0 is a valid local.
        //
        // The "Enable Premium+" patch also turns this gate off implicitly by forcing a
        // PREMIUM_PLUS set, but that is a side effect of its own hook. This patch stays an
        // unconditional direct guarantee and is the only patch that edits this method.
        val adsGate = AdsGateFingerprint.methodOrNull
            ?: AdsGateFallbackFingerprint.methodOrNull
            ?: throw PatchException("Could not find the AccuWeather ad gate (Lpn9.a).")

        adsGate.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """
        )
    }
}
