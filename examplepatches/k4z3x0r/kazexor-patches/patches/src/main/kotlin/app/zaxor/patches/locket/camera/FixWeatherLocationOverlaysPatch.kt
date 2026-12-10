/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/FixWeatherLocationOverlaysPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Restore Weather & Location overlays broken by Play Integrity / App Check

package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

private const val OVERLAY_FALLBACK_CLASS = "Lapp/zaxor/extension/locket/LocketOverlayFallback;"
private const val RNFB_FUNCTIONS_MODULE_CLASS = "Lio/invertase/firebase/functions/ReactNativeFirebaseFunctionsModule;"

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
 * 1. `ReactNativeFirebaseFunctionsModule.httpsCallable` & `httpsCallableFromUrl` (native DEX hook).
 * 2. `androidLocationCaptionRecaptchaEnabled` inside Hermes HBC v96.
 *
 * Mechanism:
 * On re-signed APKs, Play Integrity / Firebase App Check rejects `getMomentOverlayData` requests,
 * leaving the Weather caption stuck at `--` and breaking Location search. This patch intercepts
 * `getMomentOverlayData` (`weather`, `search_locations`, `location_by_id`) and resolves real-time
 * weather via a 3-provider keyless failover cascade (MET Norway -> wttr.in -> Open-Meteo) and
 * places via OpenStreetMap (Photon -> Nominatim), while skipping the stalled client-side
 * App Check / reCAPTCHA check.
 */
@Suppress("unused")
val fixWeatherLocationOverlaysPatch = patch(
    name = "Fix Weather & Location overlays",
    description = "Restores live Weather (MET Norway / wttr.in / Open-Meteo failover) and Location search (OpenStreetMap Photon / Nominatim) overlays broken by App Check on re-signed APKs. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FIX_WEATHER_LOCATION_OVERLAYS)

        val interceptSmali = """
            move-object/from16 v0, p5
            move-object/from16 v1, p6
            move-object/from16 v2, p8
            invoke-static {v0, v1, v2}, $OVERLAY_FALLBACK_CLASS->tryHandleCallable(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :zaxor_stock_callable
            return-void
            :zaxor_stock_callable
        """.trimIndent()

        val callableMethod = httpsCallableFingerprint.method
        val callableFromUrlMethod = httpsCallableFromUrlFingerprint.method
        if (callableMethod.localRegisterCount() < 3 || callableFromUrlMethod.localRegisterCount() < 3) {
            throw PatchException(
                "$RNFB_FUNCTIONS_MODULE_CLASS httpsCallable methods require >= 3 local registers.",
            )
        }
        callableMethod.addInstructionsWithLabels(0, interceptSmali)
        callableFromUrlMethod.addInstructionsWithLabels(0, interceptSmali)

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
