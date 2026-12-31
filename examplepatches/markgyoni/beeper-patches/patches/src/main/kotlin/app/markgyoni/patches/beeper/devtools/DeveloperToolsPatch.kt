package app.markgyoni.patches.beeper.devtools

import app.markgyoni.patches.beeper.settings.SettingsSection
import app.markgyoni.patches.beeper.settings.registerSwitch
import app.markgyoni.patches.beeper.settings.settingsRegistryPatch
import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/markgyoni/extension/beeper/DeveloperToolsPatch;"

/** Must be the same as SETTING_KEY in DeveloperToolsPatch.java. */
private const val SETTING_KEY = "show_developer_tools"

/** toString() of the feature that decides if the app shows its developer tools. */
private object DeveloperToolsFeatureFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("ShowDeveloperTools")),
)

@Suppress("unused")
val developerToolsPatch = bytecodePatch(
    name = "Developer tools",
    description = "Show the developer tools of Beeper in its settings. Off by default.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsRegistryPatch)

    execute {
        registerSwitch(
            section = SettingsSection.ADVANCED,
            key = SETTING_KEY,
            title = "Show developer tools",
            summary = "Add the \"Developer\" page to the Beeper settings. Be careful: some of the tools can " +
                    "delete data.",
            default = false,
        )

        // The feature gets the feature flags of the account, and returns if it is on.
        val isEnabled = DeveloperToolsFeatureFingerprint.classDef.methods.singleOrNull { method ->
            method.parameterTypes.size == 1 && method.returnType == "Ljava/lang/Object;" &&
                method.implementation != null
        } ?: throw PatchException("Could not find the check of the developer tools feature")

        isEnabled.apply {
            val returnIndex = instructions.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
            if (returnIndex < 0 || instructions.count { it.opcode == Opcode.RETURN_OBJECT } != 1) {
                throw PatchException("Unexpected check of the developer tools feature")
            }
            val register = getInstruction<OneRegisterInstruction>(returnIndex).registerA
            addInstructions(
                returnIndex,
                """
                    invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->isEnabled(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                """,
            )
        }
    }
}
