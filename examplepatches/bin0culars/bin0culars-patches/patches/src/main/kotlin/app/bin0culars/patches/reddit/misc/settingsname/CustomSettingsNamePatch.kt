package app.bin0culars.patches.reddit.misc.settingsname

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsChoice
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsTextChoice
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/SettingsNamePatch;"

private fun isTextViewSetTextResId(instruction: Instruction): Boolean {
    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == "Landroid/widget/TextView;" &&
        ref.name == "setText" &&
        ref.returnType == "V" &&
        ref.parameterTypes.size == 1 &&
        ref.parameterTypes[0].toString() == "I"
}

@Suppress("unused")
val customSettingsNamePatch =
    patch(
        name = "Custom settings name",
        description = "Adds an option to rename the bin0culars mods entry in the sidebar, Reddit Settings and its pages. Settings → bin0culars mods → Appearance.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.APPEARANCE)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "settings_name",
                    section = BinocularsModsSection.APPEARANCE,
                    title = "Settings name",
                    summary = "Name of this settings entry in the sidebar, in Reddit Settings and at the top of these pages. Custom: type your own.",
                    aiHint = "Rename or disguise the mods menu label across the drawer and preferences",
                    choices = listOf(
                        BinocularsModsChoice("default", "bin0culars mods"),
                        BinocularsModsChoice("mods", "Mods"),
                        BinocularsModsChoice("custom", "Custom…"),
                    ),
                    defaultChoice = "default",
                    textChoice = BinocularsModsTextChoice("custom", "Name, e.g. My mods"),
                ),
            )

            val bindMethod = DrawerAdapterBindFingerprint.method
            val setTextIndices = bindMethod.instructions.withIndex()
                .filter { (_, instruction) -> isTextViewSetTextResId(instruction) }
                .map { (index, _) -> index }
            if (setTextIndices.isEmpty()) {
                throw PatchException("Could not find TextView.setText(int) in ${bindMethod.name}")
            }
            for (index in setTextIndices) {
                val instruction = bindMethod.instructions[index] as? FiveRegisterInstruction
                    ?: throw PatchException("Unexpected register layout for TextView.setText(int) in ${bindMethod.name}")
                bindMethod.replaceInstruction(
                    index,
                    "invoke-static { v${instruction.registerC}, v${instruction.registerD} }, $EXTENSION_CLASS->setRowTitle(Landroid/widget/TextView;I)V",
                )
            }

            val settingsMethod = SettingsRowTitleFingerprint.method
            val moveResultIndex = SettingsRowTitleFingerprint.instructionMatches.last().index
            val register = settingsMethod.getInstruction<OneRegisterInstruction>(moveResultIndex).registerA
            val invoke = if (register < 16) {
                "invoke-static { v$register }, $EXTENSION_CLASS->settingsRowTitle(Ljava/lang/String;)Ljava/lang/String;"
            } else {
                "invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->settingsRowTitle(Ljava/lang/String;)Ljava/lang/String;"
            }
            settingsMethod.addInstructions(
                moveResultIndex + 1,
                """
                    $invoke
                    move-result-object v$register
                """.trimIndent(),
            )
        }
    }
