// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/ZoomTapStopsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Customizable zoom tap stops + DEX range clamp patch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.Opcode
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_PATCHES_SETTINGS_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.Wave4HermesRewriter
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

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

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
        description = "Comma- or space-separated list of 2-8 zoom multipliers between 0.5x and 10x (also customizable in Akira Patches settings).",
        required = false,
    ) { value ->
        value == null || runCatching { Wave4HermesRewriter.parseZoomStops(value) }.isSuccess
    }

    val alwaysShowZoomButton by booleanOption(
        key = "alwaysShowZoomButton",
        default = true,
        title = "Always show camera zoom button",
        description = "Shows Locket's camera zoom button on every Android device, even without an ultra-wide lens.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.ZOOM_TAP_STOPS)

        val parsedStops = Wave4HermesRewriter.parseZoomStops(zoomStops ?: "0.5, 1, 2, 3")
        val canonicalEditable = Wave4HermesRewriter.formatZoomStopsEditable(parsedStops)
        applyPatchDefaultInMainApplication(PatchOptionId.ZOOM_TAP_STOPS_LIST, canonicalEditable)

        // 1. DEX safety clamp on HybridCameraController.setZoom(D) -> clamp p1..p2 to [minZoom, maxZoom].
        val setZoomMethod = cameraControllerSetZoomFingerprint.method
        val controllerClass = cameraControllerSetZoomFingerprint.classDef.type
        if (setZoomMethod.localRegisterCount() < 3) {
            throw PatchException(
                "$controllerClass->setZoom(D) requires >= 3 local registers for double range clamp " +
                    "(found ${setZoomMethod.localRegisterCount()}).",
            )
        }
        setZoomMethod.addInstructions(
            0,
            """
                const-string v2, "${PatchFeatureId.ZOOM_TAP_STOPS}"
                invoke-static {v2}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
                move-result v2
                if-eqz v2, :cond_stock_zoom
                invoke-virtual/range {p0 .. p0}, $controllerClass->getMinZoom()D
                move-result-wide v0
                cmpg-double v2, p1, v0
                if-gez v2, :cond_check_max_zoom
                move-wide/16 p1, v0
                goto :cond_stock_zoom
                :cond_check_max_zoom
                invoke-virtual/range {p0 .. p0}, $controllerClass->getMaxZoom()D
                move-result-wide v0
                cmpl-double v2, p1, v0
                if-lez v2, :cond_stock_zoom
                move-wide/16 p1, v0
                :cond_stock_zoom
            """.trimIndent(),
        )

        // 2. Hermes getNextZoomValue customizable stop array (+ optional Always show zoom button).
        val mutations = mutableListOf<HermesMutation>(
            HermesMutation.ZoomTapStops(
                configKey = "neutralZoom",
                defaultStops = parsedStops,
                stopsValueKey = "maxZoom",
            ),
        )
        if (alwaysShowZoomButton ?: true) {
            markFeatureAppliedInMainApplication(PatchFeatureId.ALWAYS_SHOW_ZOOM_BUTTON)
            mutations.add(HermesMutation.AlwaysShowZoomButton(configKey = "minZoom"))
        }
        queueBundleMutations("Extended zoom tap stops", *mutations.toTypedArray())
    }
}
