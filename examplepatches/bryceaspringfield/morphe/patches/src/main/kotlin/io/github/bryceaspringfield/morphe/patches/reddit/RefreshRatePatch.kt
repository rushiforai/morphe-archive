package io.github.bryceaspringfield.morphe.patches.reddit

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import io.github.bryceaspringfield.morphe.patches.reddit.Constants.COMPATIBILITY_REDDIT
import java.util.logging.Logger

private const val REFRESH_RATE_EXTENSION =
    "Lio/github/bryceaspringfield/morphe/extension/reddit/RefreshRate;"

private const val MAIN_ACTIVITY = "Lcom/reddit/launch/main/MainActivity;"

private val refreshRateLogger = Logger.getLogger("RefreshRatePatch")

@Suppress("unused")
val refreshRatePatch = bytecodePatch(
    name = "Screen refresh rate",
    description = "Asks the screen for a chosen refresh rate from Settings > Morphe: Default (the system's " +
            "choice), 60, 90, or 120. Each time Reddit's main activity starts or resumes, its window asks for " +
            "the closest display mode the screen supports.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    dependsOn(keywordFilterSettingsPatch)

    finalize {
        enableFeature("refreshRate")
        val activity = mutableClassDefByOrNull(MAIN_ACTIVITY)
        if (activity == null) {
            refreshRateLogger.warning("MainActivity is missing; the screen keeps its refresh rate")
            return@finalize
        }
        val create = activity.methods.firstOrNull {
            it.name == "onCreate" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/os/Bundle;")
        }
        val resume = activity.methods.firstOrNull {
            it.name == "onResume" && it.parameterTypes.isEmpty()
        }
        var hooked = 0
        listOfNotNull(create, resume).forEach { method ->
            if (method.implementation == null) return@forEach
            method.addInstructions(
                0,
                "invoke-static { p0 }, $REFRESH_RATE_EXTENSION->apply(Landroid/app/Activity;)V"
            )
            hooked++
        }
        if (hooked == 0) {
            refreshRateLogger.warning("MainActivity has no onCreate or onResume to hook; the screen keeps its refresh rate")
        } else {
            refreshRateLogger.info("Screen refresh rate: hooked MainActivity's $hooked lifecycle methods")
        }
    }
}
