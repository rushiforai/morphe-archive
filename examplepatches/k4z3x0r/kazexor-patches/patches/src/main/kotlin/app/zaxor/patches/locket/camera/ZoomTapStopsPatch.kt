/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/ZoomTapStopsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Customizable zoom tap stops + DEX range clamp patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import com.android.tools.smali.dexlib2.Opcode
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.hermes.Wave4HermesRewriter
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

private const val LOCKET_CAMERA_HARDWARE_PRO_CLASS =
    "Lapp/zaxor/extension/locket/LocketCameraHardwarePro;"

private val cameraControllerSetZoomFingerprint = Fingerprint(
    name = "setZoom",
    parameters = listOf("D"),
    returnType = "Lcom/margelo/nitro/core/Promise;",
    filters = listOf(opcode(Opcode.NEW_INSTANCE)),
)

/**
 * Attachment: `getNextZoomValue(neutralZoom, currentZoom, minZoom)` in HBC v96 and
 * `HybridCameraControllerSpec` subclass `setZoom(D)Promise` in DEX (`classes4.dex`).
 * Mechanism: Relocates `getNextZoomValue` to parse a customizable stop array from
 * `RNFBConfigModule["maxZoom"]` (e.g. `[0.5, 1, 3]` or `[0.5, 1, 2, 3]`), clamp each stop up to
 * `minZoom`, and advance with a `0.05` float epsilon, while clamping `setZoom(D)` to
 * `[this.getMinZoom(), this.getMaxZoom()]` so higher stops on lower-maxZoom lenses never reject.
 * Constraint: Toggleable via `Locket Patches` Settings (Restart for JS stops; Live for DEX clamp).
 */
@Suppress("unused")
val zoomTapStopsPatch = patch(
    name = "Extended zoom tap stops",
    description = "Customize the camera zoom pill stop cycle (e.g. 0.5x / 1x / 3x or 0.5x / 1x / 2x / 3x) with live presets & custom lists, safely clamped to each lens's hardware range. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val zoomStops by stringOption(
        key = "zoomStops",
        default = "0.5, 1, 2, 3",
        values = mapOf(
            "0.5x · 1x · 2x" to "0.5, 1, 2",
            "0.5x · 1x · 3x" to "0.5, 1, 3",
            "0.5x · 1x · 2x · 3x (Default)" to "0.5, 1, 2, 3",
            "0.5x · 1x · 2x · 3x · 5x" to "0.5, 1, 2, 3, 5",
            "1x · 2x · 3x (No ultrawide)" to "1, 2, 3",
        ),
        title = "Default zoom tap stops",
        description = "Comma- or space-separated list of 2-8 zoom multipliers between 0.5x and 10x (also customizable in Locket Patches settings).",
        required = false,
    ) { value ->
        value != null && runCatching { Wave4HermesRewriter.parseZoomStops(value) }.isSuccess
    }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.ZOOM_TAP_STOPS)

        val parsedStops = Wave4HermesRewriter.parseZoomStops(zoomStops ?: "0.5, 1, 2, 3")
        val canonicalEditable = Wave4HermesRewriter.formatZoomStopsEditable(parsedStops)
        applyPatchDefaultInMainApplication(PatchOptionId.ZOOM_TAP_STOPS_LIST, canonicalEditable)

        // 1. DEX safety clamp on HybridCameraController.setZoom(D) and startZoomAnimation(DD):
        // delegates to LocketCameraHardwarePro.clampNativeZoomRequest(Object, double) which
        // guards NaN/Infinity, handles float-narrowing endpoint precision, and avoids clamping to
        // (1.0, 1.0) when CameraX ZoomState LiveData is not yet populated (Issue #32).
        val setZoomMethod = cameraControllerSetZoomFingerprint.method
        val controllerClass = mutableClassDefBy(cameraControllerSetZoomFingerprint.classDef.type)
        setZoomMethod.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p2 }, $LOCKET_CAMERA_HARDWARE_PRO_CLASS->clampNativeZoomRequest(Ljava/lang/Object;D)D
                move-result-wide p1
            """.trimIndent(),
        )
        val startZoomAnimMethod = controllerClass.methods.firstOrNull { m ->
            m.name == "startZoomAnimation" &&
                m.parameterTypes == listOf("D", "D") &&
                m.implementation != null
        }
        startZoomAnimMethod?.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p2 }, $LOCKET_CAMERA_HARDWARE_PRO_CLASS->clampNativeZoomRequest(Ljava/lang/Object;D)D
                move-result-wide p1
            """.trimIndent(),
        )

        // 2. Hermes getNextZoomValue customizable stop array.
        queueBundleMutations(
            "Extended zoom tap stops",
            HermesMutation.ZoomTapStops(
                configKey = "neutralZoom",
                defaultStops = parsedStops,
                stopsValueKey = "maxZoom",
            ),
        )
    }
}
