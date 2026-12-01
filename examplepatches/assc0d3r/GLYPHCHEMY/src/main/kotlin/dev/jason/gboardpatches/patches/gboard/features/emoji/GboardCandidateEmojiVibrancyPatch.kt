package dev.jason.gboardpatches.patches.gboard.features.emoji

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants

private const val CANDIDATE_TEXT_VIEW =
    "Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;"

// Suggestion-strip emoji are drawn through the same TextPaint as the faded secondary candidate
// text, so they inherit that translucent colour and read muddy. The upstream fix re-asserts full
// opacity on the paint the view just coloured, immediately before the canvas draws with it.
val gboardCandidateEmojiVibrancyPatch = bytecodePatch(
    name = "Candidate Emoji Vibrancy",
    description = "Draws emoji in the suggestion strip at full opacity with vivid colours instead " +
        "of inheriting the translucent secondary candidate text colour.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    execute {
        val cls = mutableClassDefBy(CANDIDATE_TEXT_VIEW)
        val onDraw = cls.methods.singleOrNull { method ->
            method.name == "onDraw" &&
                method.parameterTypes.map { it.toString() } == listOf("Landroid/graphics/Canvas;") &&
                method.returnType == "V"
        } ?: throw PatchException("Could not find $CANDIDATE_TEXT_VIEW->onDraw(Landroid/graphics/Canvas;)V")

        val instructions = onDraw.implementation?.instructions?.toList()
            ?: throw PatchException("$CANDIDATE_TEXT_VIEW->onDraw has no implementation")
        val call = RuntimeCallId.CANDIDATE_EMOJI_RUNTIME_ADJUST_CANDIDATE_PAINT
        val alreadyHooked = instructions.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.name == "adjustCandidatePaint"
        }
        if (alreadyHooked) return@execute

        val setColor = instructions.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.name == "setColor" &&
                (ref.definingClass == "Landroid/text/TextPaint;" ||
                    ref.definingClass == "Landroid/graphics/Paint;")
        }
        if (setColor < 0) throw PatchException("$CANDIDATE_TEXT_VIEW->onDraw never colours its paint")

        // setColor is invoke-virtual {paint, colour}; the paint is the first register.
        val paintRegister = (instructions[setColor] as? FiveRegisterInstruction)?.registerC
            ?: throw PatchException("$CANDIDATE_TEXT_VIEW->onDraw setColor call is not a register invoke")

        onDraw.addInstructions(setColor + 1, RuntimeCallEmitter.invoke(call, "p0, v$paintRegister"))
    }
}