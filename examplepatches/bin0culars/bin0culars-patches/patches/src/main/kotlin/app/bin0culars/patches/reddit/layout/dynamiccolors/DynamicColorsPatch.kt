package app.bin0culars.patches.reddit.layout.dynamiccolors

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsChoice
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.APPEARANCE
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val dynamicColorsPatch =
    patch(
        name = "Wallpaper colors",
        description = "Recolors Reddit's blue accents and grey surfaces to match your wallpaper (Android 12+). Turn it on in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.APPEARANCE)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "dynamic_colors",
                    section = APPEARANCE,
                    title = "Wallpaper colors",
                    summary = "Accents, backgrounds, notification badges and the navigation bar follow your wallpaper colors (Android 12 and newer). Vote colors stay. Restart Reddit after changing this or your wallpaper.",
                    aiHint = "Apply Material You system theme hues across Reddit screens and controls",
                    default = false,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "dynamic_colors_strength",
                    section = APPEARANCE,
                    parentKey = "dynamic_colors",
                    title = "Tint strength",
                    summary = "Subtle matches Android's own neutral greys. Vivid tints backgrounds more strongly and colors buttons with your wallpaper's accent.",
                    aiHint = "How strongly Material You hues color backgrounds and buttons",
                    choices = listOf(
                        BinocularsModsChoice("subtle", "Subtle"),
                        BinocularsModsChoice("vivid", "Vivid"),
                    ),
                    defaultChoice = "vivid",
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "dynamic_colors_logo",
                    section = APPEARANCE,
                    parentKey = "dynamic_colors",
                    title = "Color the Reddit logo",
                    summary = "The Reddit logo next to Search uses your wallpaper's accent instead of orange.",
                    aiHint = "Tint the top-left brand icon with your system theme hue",
                    default = true,
                ),
            )

            val method = ColorPaletteFingerprint.method
            val instructions = method.instructions.toList()
            val startIndex = ColorPaletteFingerprint.instructionMatches.first().index + 1
            val firstInvoke = (startIndex until instructions.size)
                .map { instructions[it] }
                .firstOrNull { it.opcode == Opcode.INVOKE_STATIC }
                ?: throw PatchException("No invoke-static found after first literal in ColorPaletteFingerprint")

            val targetRef = (firstInvoke as? ReferenceInstruction)?.reference as? MethodReference
                ?: throw PatchException("Expected MethodReference on Color(long) invoke")

            if (targetRef.parameterTypes.map { it.toString() } != listOf("J") || targetRef.returnType != "J") {
                throw PatchException("Unexpected Color(long) signature: ${targetRef.parameterTypes} -> ${targetRef.returnType}")
            }

            val sites = instructions.withIndex().filter { (_, inst) ->
                inst.opcode == Opcode.INVOKE_STATIC &&
                    (inst as? ReferenceInstruction)?.reference == targetRef
            }
            if (sites.size < 100) {
                throw PatchException("Expected at least 100 Color(long) calls to replace, found ${sites.size}")
            }
            sites.forEach { (i, inst) ->
                val regs = inst as? FiveRegisterInstruction
                    ?: throw PatchException("invoke-static at $i is not FiveRegisterInstruction")
                method.replaceInstruction(
                    i,
                    "invoke-static {v${regs.registerC}, v${regs.registerD}}, $EXTENSION_CLASS->color(J)J",
                )
            }

            val brandHooked = BrandColorsToStringFingerprint.classDef.methods
                .filter { m ->
                    (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                        m.parameterTypes.isEmpty() &&
                        m.returnType == "J" &&
                        m.implementation != null
                }
                .count { m -> hookReturnWide(m, "brandColor") }
            if (brandHooked < 2) {
                throw PatchException("Expected at least 2 brand color getters to hook, found $brandHooked")
            }

            val primaryClass = PrimaryColorsToStringFingerprint.classDef
            val primaryBgRef = PrimaryColorsToStringFingerprint.method.instructions
                .filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .firstOrNull { ref ->
                    ref.definingClass == primaryClass.type &&
                        ref.parameterTypes.isEmpty() &&
                        ref.returnType == "J"
                }
                ?: throw PatchException("No primary background getter call found in ${primaryClass.type}->toString")

            val primaryBgMethod = primaryClass.methods.firstOrNull { m ->
                m.name == primaryBgRef.name &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == "J"
            } ?: throw PatchException("Primary background getter ${primaryBgRef.name} not found in ${primaryClass.type}")

            if (!hookReturnWide(primaryBgMethod, "primaryColor")) {
                throw PatchException("No return-wide found in ${primaryClass.type}->${primaryBgMethod.name}")
            }

            generateAccentLogos()
            hookLogoCallSites()
            generateLegacyThemes()
            hookLegacyTheme()
        }
    }

private fun hookReturnWide(method: MutableMethod, extensionMethod: String): Boolean {
    val returnIndices = method.instructions.withIndex()
        .filter { (_, inst) -> inst.opcode == Opcode.RETURN_WIDE }
        .map { it.index }
    if (returnIndices.isEmpty()) return false
    returnIndices.asReversed().forEach { idx ->
        val reg = (method.instructions[idx] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("return-wide at $idx in ${method.name} is not OneRegisterInstruction")
        method.addInstructions(
            idx,
            """
                invoke-static {v$reg, v${reg + 1}}, $EXTENSION_CLASS->$extensionMethod(J)J
                move-result-wide v$reg
            """.trimIndent(),
        )
    }
    return true
}
