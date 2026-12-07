package io.github.luckylunch6727.twitch.patches.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.github.luckylunch6727.twitch.patches.shared.Constants.SETTINGS_MENU_HOOK_CLASS
import io.github.luckylunch6727.twitch.patches.shared.sharedExtensionPatch

/**
 * Adds a row to the app's settings screen that opens the settings of this patch bundle.
 * Internal patch, shown to users only through the feature patches that depend on it.
 */
val settingsPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        // Settings screen built with Compose (the one the app shows now).
        // Its view is wrapped in a layout that adds the row below it.
        MainSettingsOnCreateViewFingerprint.method.apply {
            val returnIndices = implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
            if (returnIndices.isEmpty()) throw PatchException("No return in settings onCreateView")

            returnIndices.asReversed().forEach { index ->
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                // Replaced, not inserted before, so branches to the return also reach the hook.
                replaceInstruction(
                    index,
                    "invoke-static/range { v$register .. v$register }, " +
                        "$SETTINGS_MENU_HOOK_CLASS->wrapSettingsView(Landroid/view/View;)Landroid/view/View;",
                )
                addInstructions(
                    index + 1,
                    """
                        move-result-object v$register
                        return-object v$register
                    """,
                )
            }
        }

        // Older settings menu built with views. Kept in case the app still shows it somewhere.
        SettingsMenuRenderFingerprint.let { fingerprint ->
            val containerField = fingerprint.originalClassDef.fields
                .singleOrNull { it.type == "Landroid/view/ViewGroup;" }
                ?: throw PatchException("Settings menu container field not found")

            val helper = fingerprint.classDef.addMethod(
                name = "patch_addSettingsEntry",
                smali = """
                    iget-object v0, p0, $containerField
                    invoke-static { v0 }, $SETTINGS_MENU_HOOK_CLASS->addEntry(Landroid/view/ViewGroup;)V
                    return-void
                """,
            )

            fingerprint.method.apply {
                // Add the row after the app has filled the menu, on every return path.
                val returnIndices = implementation!!.instructions
                    .mapIndexedNotNull { index, instruction ->
                        index.takeIf { instruction.opcode == Opcode.RETURN_VOID }
                    }
                if (returnIndices.isEmpty()) throw PatchException("No return in settings menu render")

                returnIndices.asReversed().forEach { index ->
                    replaceInstruction(index, "invoke-virtual/range { p0 .. p0 }, $helper")
                    addInstruction(index + 1, "return-void")
                }
            }
        }
    }
}
