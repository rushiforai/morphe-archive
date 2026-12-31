package io.github.slyakotdev.patches.weathernetwork.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import io.github.slyakotdev.patches.weathernetwork.shared.WEATHER_EXTENSION
import io.github.slyakotdev.patches.weathernetwork.shared.isWeatherNetwork8
import io.github.slyakotdev.patches.weathernetwork.shared.methodIn

/**
 * Internal patch installing the 8.0 PatchUi activity watcher/lifecycle callbacks. Both
 * Hide subscription & paywall and Patch settings depend on it; each patch marks its own
 * feature flag before [io.github.slyakotdev.extension.weathernetwork.PatchUi.install] runs,
 * so selecting one patch does not enable behaviour belonging to the other.
 */
internal val weatherNetworkRuntimePatch = patch(
    description = "Installs The Weather Network runtime UI hooks.",
) {
    dependsOn(pairIpStripPatch)

    execute {
        if (!isWeatherNetwork8()) {
            return@execute
        }
        val mainActivity = "Lcom/pelmorex/gap/MainActivity;"
        // Hook after ReactActivity.onCreate/content setup (the PairIP strip inlines the real
        // body), but before the deep-link router runs, so hidden deep links are cleared in time.
        // Calling PatchUi.install before super.onCreate would force the window decor to install
        // too early.
        val onCreate = methodIn(mainActivity, "onCreate", listOf("Landroid/os/Bundle;"), "V")
        val setupIndex = onCreate.implementation!!.instructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                instruction.reference.toString().contains("MainActivity;->U\$yfBT6dtw")
        }
        check(setupIndex >= 0) { "Could not find MainActivity.U setup call in onCreate" }
        onCreate.addInstructions(
            setupIndex + 1,
            "invoke-static {p0}, ${WEATHER_EXTENSION}PatchUi;->install(Landroid/app/Activity;)V",
        )
    }
}
