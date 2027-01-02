package dev.roa.patches.github.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.roa.patches.github.misc.extension.sharedExtensionPatch

private const val ENTRY_POINTS_CLASS = "Ldev/roa/extension/github/RoaEntryPoints;"
private const val NATIVE_SETTINGS_CLASS = "Ldev/roa/extension/github/RoaNativeSettings;"

private val includedSettings = linkedSetOf<String>()

internal fun addSetting(featureKey: String) {
    includedSettings.add(featureKey)
}

internal val settingsPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        // 1. Inject native "Roa's Patches" category into GitHub's own SettingsFragment (androidx.preference).
        val r3Method = SettingsFragmentOnCreatePreferencesFingerprint.method
        val r3Insns = r3Method.instructions
        val setScreenIdx = r3Insns.indexOfFirst { insn ->
            insn is ReferenceInstruction &&
                insn.reference is MethodReference &&
                (insn.reference as MethodReference).let { r ->
                    r.definingClass == "Landroidx/preference/PreferenceFragmentCompat;" &&
                        r.name == "s3" &&
                        r.returnType == "V"
                }
        }
        if (setScreenIdx == -1) {
            throw PatchException("Could not locate PreferenceFragmentCompat.s3(PreferenceScreen) in SettingsFragment.r3")
        }
        val setScreenInsn = r3Insns[setScreenIdx] as FiveRegisterInstruction
        val fragReg = setScreenInsn.registerC
        val screenReg = setScreenInsn.registerD
        r3Method.addInstructions(
            setScreenIdx,
            """
                invoke-virtual { v$fragReg }, Lndi;->g3()Landroid/content/Context;
                move-result-object v0
                invoke-static { v0, v$screenReg }, $NATIVE_SETTINGS_CLASS->injectPreferences(Landroid/content/Context;Ljava/lang/Object;)V
            """.trimIndent(),
        )

        // 2. Dispatch clicks on roa_action_* preferences added to GitHub's native PreferenceScreen.
        val clickMethod = PreferencePerformClickFingerprint.method
        val clickInsns = clickMethod.instructions
        val mCallIdx = clickInsns.indexOfFirst { insn ->
            insn is ReferenceInstruction &&
                insn.reference is MethodReference &&
                (insn.reference as MethodReference).let { r ->
                    r.definingClass == "Landroidx/preference/Preference;" &&
                        r.name == "m" &&
                        r.returnType == "V" &&
                        r.parameterTypes.isEmpty()
                }
        }
        if (mCallIdx == -1 || mCallIdx + 1 >= clickInsns.size) {
            throw PatchException("Could not locate Preference.m() in Preference.s(View)")
        }
        val mCallInsn = clickInsns[mCallIdx] as FiveRegisterInstruction
        val prefReg = mCallInsn.registerC
        val nextInsn = clickInsns[mCallIdx + 1]
        val scratchReg = if (nextInsn is TwoRegisterInstruction && nextInsn.opcode == Opcode.IGET_OBJECT) {
            nextInsn.registerA
        } else {
            throw PatchException("Expected iget-object after Preference.m() in Preference.s(View)")
        }
        clickMethod.addInstructionsWithLabels(
            mCallIdx + 1,
            """
                invoke-static { v$prefReg }, $NATIVE_SETTINGS_CLASS->onPreferenceClicked(Ljava/lang/Object;)Z
                move-result v$scratchReg
                if-eqz v$scratchReg, :continue_pref_click
                return-void
            """.trimIndent(),
            ExternalLabel("continue_pref_click", nextInsn),
        )
    }

    finalize {
        // Only attach the floating dock hook if the user explicitly enabled the optional TUI Quick Dock patch.
        if (includedSettings.contains("roa_dock_enabled")) {
            val mainCall = "invoke-static { p0 }, $ENTRY_POINTS_CLASS->onMainActivityReady(Landroid/app/Activity;)V"
            MainActivityOnCreateFingerprint.method.addInstructions(0, mainCall)
            MainActivityOnResumeFingerprint.method.addInstructions(0, mainCall)
        }

        GetIncludedSettingsExtensionFingerprint.method.returnEarly(
            includedSettings.joinToString(",")
        )
        includedSettings.clear()
    }
}
