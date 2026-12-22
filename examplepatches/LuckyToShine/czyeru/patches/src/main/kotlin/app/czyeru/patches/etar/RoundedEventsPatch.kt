package app.czyeru.patches.etar

import app.czyeru.patches.shared.Constants.COMPATIBILITY_ETAR
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ROUNDED_EVENTS = "Lapp/czyeru/extension/etar/RoundedEvents;"
private const val DRAW_RECT = "(Landroid/graphics/Canvas;Landroid/graphics/Rect;Landroid/graphics/Paint;)V"

@Suppress("unused")
val roundedEventsPatch = bytecodePatch(
    name = "Rounded event chips",
    description = "Draws events in the day, week and month views with rounded corners, in the style of " +
        "Material 3 Expressive.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ETAR)

    extendWith("extensions/extension.mpe")

    execute {
        // Expected Canvas.drawRect(Rect, Paint) calls per method in the v1.0.59 source: DayView draws the
        // box (plain or staggered) and the pressed overlay, the month view draws one box.
        mapOf(
            DayViewDrawEventRectFingerprint to 3,
            MonthDrawEventRectangleFingerprint to 1,
        ).forEach { (fingerprint, expected) ->
            fingerprint.method.apply {
                val calls = instructions.withIndex().filter { (_, insn) ->
                    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((insn as ReferenceInstruction).reference as? MethodReference)?.let {
                            it.definingClass == "Landroid/graphics/Canvas;" && it.name == "drawRect" &&
                                it.parameterTypes.map(CharSequence::toString) ==
                                listOf("Landroid/graphics/Rect;", "Landroid/graphics/Paint;")
                        } == true
                }
                if (calls.size != expected) {
                    throw PatchException("Expected $expected drawRect calls in ${fingerprint.method.name}, found ${calls.size}.")
                }
                calls.forEach { (index, insn) ->
                    // Same registers, so the canvas, rectangle and paint go to the extension unchanged.
                    val registers = when (insn) {
                        is RegisterRangeInstruction ->
                            "v${insn.startRegister} .. v${insn.startRegister + insn.registerCount - 1}"
                        is FiveRegisterInstruction -> "v${insn.registerC}, v${insn.registerD}, v${insn.registerE}"
                        else -> throw PatchException("Unexpected drawRect instruction $insn.")
                    }
                    val opcode = if (insn is RegisterRangeInstruction) "invoke-static/range" else "invoke-static"
                    replaceInstruction(index, "$opcode {$registers}, $ROUNDED_EVENTS->drawRect$DRAW_RECT")
                }
            }
        }
    }
}
