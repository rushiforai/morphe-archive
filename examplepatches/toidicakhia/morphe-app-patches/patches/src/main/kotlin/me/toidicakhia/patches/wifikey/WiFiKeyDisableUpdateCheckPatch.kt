package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY
import me.toidicakhia.patches.util.requireLocalRegisters

@Suppress("unused")
val wifiKeyDisableUpdateCheckPatch = patch(
    name = "Disable in-app update check",
    description = "Skips the Play Core update check and update prompts on startup, including the AppUpdateManager listener registration and the onResume/Latest Version update-info calls.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Config flag checked by the onCreate timer path.
        WiFiKeyCheckUpdateOpenFingerprint.matchSingle().method.addBoolSwitchGate(
            "disableUpdateCheck",
            false,
            "wifikey_extra_update_config_continue",
        )

        // Do not register the Play Core install-state listener; registering it
        // immediately sends an update-info request from the library.
        WiFiKeyPlayCoreListenerRegisterFingerprint.matchSingle().method.addVoidSwitchGate(
            "disableUpdateCheck",
            "wifikey_extra_update_listener_continue",
        )

        // Latest Version row / timer callback.
        WiFiKeyMainActivityUpdateCheckFingerprint.matchSingle().method.addVoidSwitchGate(
            "disableUpdateCheck",
            "wifikey_extra_update_manual_continue",
        )

        // onResume ends with an unconditional getAppUpdateInfo() call at the
        // block that reads the AppUpdateManager field into v0. Skip the update
        // request right after the field read so every path that reaches this
        // block (including the try/catch goto :goto_5 that targets the field
        // read) exits before calling Play Core, while turning the Extra switch
        // off restores the stock request. The gate uses a separate local (v4,
        // dead after this point) so the v0 receiver is preserved when the
        // stock path runs.
        val onResume = WiFiKeyMainActivityOnResumeFingerprint.matchSingle().method
        val instructions = onResume.implementation?.instructions
            ?: throw PatchException("MainActivityICS.onResume has no implementation")
        val updateFieldIndex = instructions.indexOfFirst { instruction ->
            val field = ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
            field?.definingClass == "Lcom/lantern/launcher/ui/MainActivityICS;" &&
                field.name == "k" &&
                field.type == "Lcom/google/android/play/core/appupdate/AppUpdateManager;"
        }
        if (updateFieldIndex == -1) {
            throw PatchException("Could not find AppUpdateManager field read in MainActivityICS.onResume")
        }
        onResume.requireLocalRegisters(5, "Disable in-app update check")
        onResume.addInstructions(
            updateFieldIndex + 1,
            """
                invoke-static {}, $WIFIKEY_EXTRA_RUNTIME->disableUpdateCheck()Z
                move-result v4
                if-eqz v4, :wifikey_extra_update_resume_continue
                return-void
                :wifikey_extra_update_resume_continue
            """.trimIndent(),
        )
    }
}
