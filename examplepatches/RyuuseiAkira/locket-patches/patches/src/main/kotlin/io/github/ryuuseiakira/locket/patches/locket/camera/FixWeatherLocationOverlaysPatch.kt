// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/FixWeatherLocationOverlaysPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Restore Weather & Location overlays broken by Play Integrity / App Check
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (ReactNativeFirebaseFunctionsModule fallback & reCAPTCHA guard concept)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAPTIONS
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_OVERLAY_FALLBACK_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

private const val RNFB_FUNCTIONS_MODULE_CLASS =
    "Lio/invertase/firebase/functions/ReactNativeFirebaseFunctionsModule;"

private val RNFB_FUNCTIONS_PARAMS = listOf(
    "Ljava/lang/String;",
    "Ljava/lang/String;",
    "Ljava/lang/String;",
    "Ljava/lang/Integer;",
    "Ljava/lang/String;",
    "Lcom/facebook/react/bridge/ReadableMap;",
    "Lcom/facebook/react/bridge/ReadableMap;",
    "Lcom/facebook/react/bridge/Promise;",
)

private val httpsCallableFingerprint = Fingerprint(
    definingClass = RNFB_FUNCTIONS_MODULE_CLASS,
    name = "httpsCallable",
    parameters = RNFB_FUNCTIONS_PARAMS,
    returnType = "V",
)

private val httpsCallableFromUrlFingerprint = Fingerprint(
    definingClass = RNFB_FUNCTIONS_MODULE_CLASS,
    name = "httpsCallableFromUrl",
    parameters = RNFB_FUNCTIONS_PARAMS,
    returnType = "V",
)

/**
 * Attachment:
 * - `ReactNativeFirebaseFunctionsModule.httpsCallable` & `httpsCallableFromUrl` (native DEX hook).
 * - `androidLocationCaptionRecaptchaEnabled` inside Hermes HBC v96.
 * Mechanism:
 * On re-signed APKs, Play Integrity / Firebase App Check rejects `getMomentOverlayData` requests,
 * leaving the Weather caption stuck at `--` and breaking Location search. Intercepts
 * `getMomentOverlayData` (`weather`, `search_locations`, `location_by_id`) via
 * `LocketOverlayFallback.tryHandleCallable(String, Object, Object)Z` and resolves live weather via
 * a keyless failover cascade (MET Norway -> wttr.in -> Open-Meteo) and places via OpenStreetMap
 * (Photon -> Nominatim), while guarding `androidLocationCaptionRecaptchaEnabled` to return `false`.
 * Constraint: Requires `>= 3` local registers on `httpsCallable` / `httpsCallableFromUrl`; live
 * toggleable in Locket Patches Settings (default ON).
 */
@Suppress("unused")
val fixWeatherLocationOverlaysPatch = patch(
    name = "Fix Weather & Location overlays",
    description = "Restores live Weather (MET Norway / wttr.in / Open-Meteo failover) and Location search (OpenStreetMap Photon / Nominatim) overlays broken by App Check on re-signed APKs. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAPTIONS)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FIX_WEATHER_LOCATION_OVERLAYS)

        val interceptSmali = """
            move-object/from16 v0, p5
            move-object/from16 v1, p6
            move-object/from16 v2, p8
            invoke-static {v0, v1, v2}, $LOCKET_OVERLAY_FALLBACK_CLASS->tryHandleCallable(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :cond_overlay_stock_callable
            return-void
            :cond_overlay_stock_callable
        """.trimIndent()

        for (fp in listOf(httpsCallableFingerprint, httpsCallableFromUrlFingerprint)) {
            val method = fp.method
            if (method.localRegisterCount() < 3) {
                throw PatchException(
                    "${method.definingClass}->${method.name} needs >= 3 local registers for LocketOverlayFallback.",
                )
            }
            method.addInstructions(0, interceptSmali)
        }

        queueBundleMutations(
            "Fix Weather & Location overlays",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidLocationCaptionRecaptchaEnabled",
                configKey = "android_location_caption_recaptcha_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
        )
    }
}
