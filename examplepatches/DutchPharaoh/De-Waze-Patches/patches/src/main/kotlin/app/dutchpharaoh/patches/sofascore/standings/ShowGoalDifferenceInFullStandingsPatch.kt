package app.dutchpharaoh.patches.sofascore.standings

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val showGoalDifferenceInFullStandingsPatch = bytecodePatch(
    name = "Show goal difference in full standings",
    description = "Adds the goal difference column (Diff) after the goals column in the full standings view, " +
        "as in the compact view. Sofascore normally drops it there for football. " +
        "Column titles are kept on one line, so they shrink instead of wrapping (\"PT / S\").",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    execute {
        // 1. Drop the "column == SCORE_DIFF -> skip" branch. The column is still only shown when the
        //    table has goal-difference data, and the header row uses the same column list.
        val ifEq = StandingsColumnsFingerprint.instructionMatches.last()
        StandingsColumnsFingerprint.method.replaceInstruction(ifEq.index, "nop")

        // 2. With one column more, a title such as "PTS" can be too wide for its column. The header
        //    titles may use two lines (layout maxLines=2) and auto-size between 8 and 12sp, so
        //    Android wraps the title before it shrinks it. Keep the titles on one line, so they shrink.
        //    Header binder: `rkb.G(TextView, 8, 12)` (26.11.23) is its only (TextView, int, int) static call.
        val header = StandingsHeaderFingerprint.method
        val calls = header.implementation!!.instructions.withIndex().filter { (_, insn) ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            insn.opcode == Opcode.INVOKE_STATIC && ref != null && ref.returnType == "V" &&
                ref.parameterTypes.map { it.toString() } == listOf("Landroid/widget/TextView;", "I", "I")
        }
        if (calls.size != 1) throw PatchException("Expected one auto-size call in $header, found ${calls.size}")

        val (index, insn) = calls.single()
        val call = insn as FiveRegisterInstruction
        val textView = call.registerC
        // The max-size argument register only holds a constant for this call; it is reassigned
        // before every later read, so it can be reused for the constant 1.
        val temp = call.registerE
        header.addInstructions(
            index + 1,
            """
                const/4 v$temp, 0x1
                invoke-virtual {v$textView, v$temp}, Landroid/widget/TextView;->setMaxLines(I)V
            """,
        )

        // 3. The same for the Compose table of the standings tab (since 26.11.23).
        keepComposeHeaderTitlesOnOneLine()
    }
}

/**
 * Compose header titles: `Text(title, autoSize = autoSize, softWrap = !largeFont, maxLines = 2)`.
 * Make it `softWrap = false, maxLines = 1` with the 6–12sp auto-size of the large-font path, so a title
 * that is too wide shrinks instead of wrapping.
 */
private fun keepComposeHeaderTitlesOnOneLine() {
    val method = ComposeStandingsHeaderTitlesFingerprint.method
    val instructions = method.implementation!!.instructions.toList()

    // softWrap = largeFont xor 1
    val xors = instructions.withIndex().filter { (_, insn) ->
        insn.opcode == Opcode.XOR_INT_LIT8 && (insn as NarrowLiteralInstruction).narrowLiteral == 1
    }
    if (xors.size != 1) throw PatchException("Expected one softWrap xor in $method, found ${xors.size}")
    val (xorIndex, xorInsn) = xors.single()
    val softWrap = (xorInsn as TwoRegisterInstruction).registerA

    // The title Text call: the first invoke/range after the xor whose softWrap argument is that register.
    // Text(text, modifier, color: J, autoSize, fontSize: J, fontStyle, letterSpacing: J, decoration,
    //      align, lineHeight: J, overflow, softWrap, maxLines, ...): softWrap is register 15 of the range.
    val (callIndex, callInsn) = instructions.withIndex().drop(xorIndex + 1).first { (_, insn) ->
        insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
            (insn as RegisterRangeInstruction).startRegister + 15 == softWrap
    }
    val start = (callInsn as RegisterRangeInstruction).startRegister
    val autoSize = start + 4
    val maxLines = start + 16

    fun lastWriteBefore(register: Int) = (callIndex - 1 downTo xorIndex).first { index ->
        val insn = instructions[index]
        insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == register
    }

    // maxLines = 2 -> 1
    val maxLinesIndex = lastWriteBefore(maxLines)
    if (instructions[maxLinesIndex].opcode != Opcode.CONST_16 && instructions[maxLinesIndex].opcode != Opcode.CONST_4) {
        throw PatchException("maxLines of the header title in $method is not a constant")
    }

    // autoSize = largeFont ? LARGE_FONT_AUTO_SIZE (6–12sp) : autoSizeParameter (8–12sp, or none).
    // Use the large-font auto-size for every title, so a title can always shrink.
    val largeFontAutoSize = instructions.subList(xorIndex, callIndex).firstNotNullOfOrNull { insn ->
        if (insn.opcode != Opcode.SGET_OBJECT) return@firstNotNullOfOrNull null
        (insn as ReferenceInstruction).reference as? FieldReference
    } ?: throw PatchException("Large-font auto-size not found in $method")
    val autoSizeIndex = lastWriteBefore(autoSize)
    if (instructions[autoSizeIndex].opcode != Opcode.MOVE_OBJECT_FROM16) {
        throw PatchException("Unexpected auto-size argument in $method: ${instructions[autoSizeIndex].opcode}")
    }

    method.replaceInstruction(maxLinesIndex, "const/16 v$maxLines, 0x1")
    method.replaceInstruction(
        autoSizeIndex,
        "sget-object v$autoSize, ${largeFontAutoSize.definingClass}->${largeFontAutoSize.name}:${largeFontAutoSize.type}",
    )
    method.replaceInstruction(xorIndex, "const/16 v$softWrap, 0x0")
}
