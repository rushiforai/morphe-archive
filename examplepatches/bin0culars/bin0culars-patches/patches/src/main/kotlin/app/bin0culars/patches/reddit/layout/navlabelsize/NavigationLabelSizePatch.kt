package app.bin0culars.patches.reddit.layout.navlabelsize

import app.bin0culars.patches.reddit.layout.glassnav.registerOffsetForParam
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.NAV_BUTTONS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.NAVIGATION
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSlider
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/NavigationLabelSizePatch;"
private const val EXPECTED_STYLE_PARAM_COUNT = 15
private const val FONT_SIZE_PARAM_INDEX = 2
private const val EXPECTED_TEXT_PARAM_COUNT = 21
private const val TEXT_STRING_PARAM_INDEX = 0
private const val TEXT_OVERFLOW_PARAM_INDEX = 11
private const val TEXT_SOFT_WRAP_PARAM_INDEX = 12
private const val TEXT_MAX_LINES_PARAM_INDEX = 13

@Suppress("unused")
val navigationLabelSizePatch =
    patch(
        name = "Navigation label size",
        description = "Makes the button names in the bottom navigation bar bigger or smaller. Change it in Settings → bin0culars mods → Navigation bar.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.NAVIGATION)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "navigation_label_size",
                    section = NAVIGATION,
                    title = "Label size",
                    summary = "Text size of the button names in the navigation bar. Names that don't fit end in \"…\". Restart the app to apply.",
                    aiHint = "Make the text under the bottom bar icons bigger or smaller",
                    slider = BinocularsModsSlider(min = 80, max = 150, step = 10, unit = "%", default = 100),
                    group = NAV_BUTTONS,
                ),
            )

            hookLabelStyle()
            hookLabelFitCheck()
            hookLabelText()
        }
    }

private fun hookLabelStyle() {
    val invokeMatch = NavLabelStyleFingerprint.instructionMatches.last()
    val rangeInst = invokeMatch.instruction as? RegisterRangeInstruction
        ?: throw PatchException("NavLabelStyle invoke is not a RegisterRangeInstruction")
    val methodRef = invokeMatch.methodReference
    val paramTypes = methodRef.parameterTypes
    if (paramTypes.size != EXPECTED_STYLE_PARAM_COUNT ||
        paramTypes[FONT_SIZE_PARAM_INDEX].toString() != "J"
    ) {
        throw PatchException(
            "Unexpected TextStyle.copy signature in NavLabelStyleFingerprint: $methodRef",
        )
    }

    val startReg = rangeInst.startRegister
    val fontSizeReg = startReg + registerOffsetForParam(paramTypes, FONT_SIZE_PARAM_INDEX)
    val maskReg = startReg + rangeInst.registerCount - 1

    NavLabelStyleFingerprint.method.addInstructions(
        invokeMatch.index,
        """
            invoke-static/range { v$fontSizeReg .. v${fontSizeReg + 1} }, $EXTENSION_CLASS->labelFontSize(J)J
            move-result-wide v$fontSizeReg
            invoke-static/range { v$maskReg .. v$maskReg }, $EXTENSION_CLASS->labelMask(I)I
            move-result v$maskReg
        """.trimIndent(),
    )
}

private fun isOverflowCheck(
    instructions: List<Instruction>,
    i: Int,
): Boolean {
    val inst = instructions[i]
    val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
    return inst.opcode == Opcode.INVOKE_VIRTUAL &&
        ref != null &&
        ref.returnType == "Z" &&
        ref.parameterTypes.isEmpty() &&
        instructions[i + 1].opcode == Opcode.MOVE_RESULT
}

private fun hookLabelFitCheck() {
    val method = LabelFitCheckFingerprint.method
    val instructions = method.instructions
    val gCallIndex = LabelFitCheckFingerprint.instructionMatches.first().index

    val callIndex = ((gCallIndex + 1) until instructions.size - 1)
        .firstOrNull { isOverflowCheck(instructions, it) }
        ?: throw PatchException("LabelFitCheck overflow call not found")

    val reg = (instructions[callIndex + 1] as? OneRegisterInstruction)?.registerA
        ?: throw PatchException("LabelFitCheck move-result is not a OneRegisterInstruction")

    method.addInstructions(
        callIndex + 2,
        """
            invoke-static/range { v$reg .. v$reg }, $EXTENSION_CLASS->labelOverflowed(Z)Z
            move-result v$reg
        """.trimIndent(),
    )
}

private fun hookLabelText() {
    val method = NavLabelTextFingerprint.method
    val instructions = method.instructions

    val sites = instructions.indices.filter { index ->
        val inst = instructions[index]
        if (inst.opcode != Opcode.INVOKE_STATIC_RANGE) return@filter false
        val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
        val params = ref.parameterTypes
        ref.returnType == "V" &&
            params.size == EXPECTED_TEXT_PARAM_COUNT &&
            params[TEXT_STRING_PARAM_INDEX].toString() == "Ljava/lang/String;" &&
            params[TEXT_OVERFLOW_PARAM_INDEX].toString() == "I" &&
            params[TEXT_SOFT_WRAP_PARAM_INDEX].toString() == "Z" &&
            params[TEXT_MAX_LINES_PARAM_INDEX].toString() == "I"
    }

    if (sites.isEmpty()) {
        throw PatchException("NavLabelText Text calls not found")
    }

    for (index in sites.asReversed()) {
        val inst = instructions[index] as? RegisterRangeInstruction
            ?: throw PatchException("NavLabelText invoke is not a RegisterRangeInstruction")
        val params = ((inst as ReferenceInstruction).reference as MethodReference).parameterTypes
        val startReg = inst.startRegister
        val overflowReg = startReg + registerOffsetForParam(params, TEXT_OVERFLOW_PARAM_INDEX)
        val maxLinesReg = startReg + registerOffsetForParam(params, TEXT_MAX_LINES_PARAM_INDEX)
        val maskReg = startReg + inst.registerCount - 1

        method.addInstructions(
            index,
            """
                invoke-static/range { v$overflowReg .. v$overflowReg }, $EXTENSION_CLASS->labelOverflow(I)I
                move-result v$overflowReg
                invoke-static/range { v$maxLinesReg .. v$maxLinesReg }, $EXTENSION_CLASS->labelMaxLines(I)I
                move-result v$maxLinesReg
                invoke-static/range { v$maskReg .. v$maskReg }, $EXTENSION_CLASS->labelTextMask(I)I
                move-result v$maskReg
            """.trimIndent(),
        )
    }
}
