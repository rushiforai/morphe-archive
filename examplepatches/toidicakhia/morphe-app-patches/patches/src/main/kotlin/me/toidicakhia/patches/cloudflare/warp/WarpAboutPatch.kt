package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.Opcode
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY

/**
 * Hidden always-on patch: unnamed so Morphe does not list it, and pulled in as a
 * dependency by every WARP patch. It adds the About row and the native WARP
 * About dialog to WARP Settings.
 */
@Suppress("unused")
val warpAboutPatch = patch(
    default = true,
) {
    compatibleWith(WARP_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val settingsClass = mutableClassDefBy("Lcom/cloudflare/app/presentation/settings/SettingsActivity;")
        val settingsOnCreate = settingsClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        } ?: throw PatchException("Warp about: SettingsActivity.onCreate(Bundle) not found")
        val settingsInstructions = settingsOnCreate.implementation?.instructions
            ?: throw PatchException("Warp about: SettingsActivity.onCreate(Bundle) has no implementation")
        val returnIndex = settingsInstructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnIndex < 0) {
            throw PatchException("Warp about: SettingsActivity.onCreate(Bundle) return not found")
        }
        settingsOnCreate.addInstructions(
            returnIndex,
            "invoke-static {p0}, Lme/toidicakhia/extension/warp/WarpAboutSettings;->attach(Landroid/app/Activity;)V",
        )
    }
}
