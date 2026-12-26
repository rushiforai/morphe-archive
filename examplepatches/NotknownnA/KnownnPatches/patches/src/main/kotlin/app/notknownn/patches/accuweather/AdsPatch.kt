package app.notknownn.patches.accuweather

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.notknownn.patches.accuweather.Constants.COMPATIBILITY_ACCUWEATHER

/**
 * Resolves one locator to exactly one method, or null if nothing matched. More than one match
 * means the locator is too loose for this build: refuse instead of patching an arbitrary first hit.
 */
private fun Fingerprint.matchSingleOrNull(label: String): MutableMethod? {
    val matches = matchAllOrNull() ?: return null
    if (matches.size != 1) {
        val found = matches.joinToString { "${it.originalClassDef.type}->${it.originalMethod.name}" }
        throw PatchException(
            "The AccuWeather ad gate locator \"$label\" matched ${matches.size} methods ($found)."
        )
    }
    return matches.single().method
}

@Suppress("unused")
val accuAdsPatch = patch(
    name = "Disable ads",
    description = "Removes ads.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ACCUWEATHER)

    execute {
        // The single pre-load gate shared by the app-open and interstitial flows. Returns Boolean
        // "showAds"; every consumer check-casts to java.lang.Boolean and calls booleanValue(), so
        // Boolean.FALSE is safe (null would NPE, COROUTINE_SUSPENDED would hang).
        //
        // 21.2.1: Lpn9;->a(Ln32;)Ljava/lang/Object;  (.locals 4)
        // 21.2.2: Ldv9;->a(Lp42;)Ljava/lang/Object;  (.locals 4)
        // 21.2.3: Lhv9;->a(Lp42;)Ljava/lang/Object;  (.locals 4)
        //
        // The "Enable Premium+" patch also turns this gate off implicitly by forcing a
        // PREMIUM_PLUS set, but that is a side effect of its own hook. This patch stays an
        // unconditional direct guarantee and is the only patch that edits this method.
        val adsGate = AdsGateV3Fingerprint.matchSingleOrNull("21.2.3 bl4.d + vfb.b")
            ?: AdsGateFingerprint.matchSingleOrNull("21.2.1 bj4.d + o8b.b")
            ?: AdsGateV2Fingerprint.matchSingleOrNull("21.2.2 zk4.d + lfb.b")
            ?: AdsGateV3FallbackFingerprint.matchSingleOrNull("Lhv9.a")
            ?: AdsGateFallbackFingerprint.matchSingleOrNull("Lpn9.a")
            ?: AdsGateV2FallbackFingerprint.matchSingleOrNull("Ldv9.a")
            ?: throw PatchException(
                "Could not find the AccuWeather ad gate " +
                    "(expected Lpn9.a on 21.2.1, Ldv9.a on 21.2.2 or Lhv9.a on 21.2.3)."
            )

        adsGate.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """
        )
    }
}
