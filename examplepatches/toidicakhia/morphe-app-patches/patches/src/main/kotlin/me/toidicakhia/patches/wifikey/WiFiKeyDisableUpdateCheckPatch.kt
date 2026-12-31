package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeyDisableUpdateCheckPatch = patch(
    name = "Disable in-app update check",
    description = "Skips the Play Core update check and update prompts on startup, including the AppUpdateManager listener registration and the onResume/Latest Version update-info calls.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)

    execute {
        // Config flag checked by the onCreate timer path.
        WiFiKeyCheckUpdateOpenFingerprint.matchSingle().method.returnEarly(false)

        // Do not register the Play Core install-state listener; registering it
        // immediately sends an update-info request from the library.
        WiFiKeyPlayCoreListenerRegisterFingerprint.matchSingle().method.returnEarly()

        // Latest Version row / timer callback.
        WiFiKeyMainActivityUpdateCheckFingerprint.matchSingle().method.returnEarly()

        // onResume ends with an unconditional getAppUpdateInfo() call at the
        // block that reads the AppUpdateManager field. Replace that read with
        // return-void so every path (including the try/catch fallthrough that
        // jumps to this instruction) exits before calling Play Core.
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
        onResume.replaceInstruction(updateFieldIndex, BuilderInstruction10x(Opcode.RETURN_VOID))
    }
}
