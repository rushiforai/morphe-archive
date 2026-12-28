package app.schweizerle.patches.beeper.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.schweizerle.patches.beeper.chatlist.chatListGlassPatch
import app.schweizerle.patches.beeper.settings.EXTENSION_PACKAGE
import app.schweizerle.patches.beeper.settings.settingsPatch
import app.schweizerle.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.schweizerle.patches.shared.MODIFIER
import app.schweizerle.patches.shared.wrapModifier
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val DAY_CLASS = "${EXTENSION_PACKAGE}DayPill;"
private const val HORIZON_CLASS = "${EXTENSION_PACKAGE}Horizon;"
private const val REPLY_CLASS = "${EXTENSION_PACKAGE}ReplyPuck;"

@Suppress("unused")
val chatMomentsPatch = patch(
    name = "Chat moments",
    description = "A date capsule that carries the light of the hour while you scroll, a horizon above new " +
        "messages, and a glass sign that grows while you pull a message to reply.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    // The canvas hooks that draw both elements are part of the chat list patch.
    dependsOn(settingsPatch, chatListGlassPatch)

    extendWith("extensions/extension.mpe")

    execute {
        val pill = DatePillFingerprint.method
        val background = DatePillFingerprint.instructionMatches[0]
        val padding = DatePillFingerprint.instructionMatches[1]
        val code = pill.implementation!!.instructions.toList()

        // Behind the padding of the floating date, a jump skips the branch of the dates between
        // messages. That branch only copies its modifier. Code after it runs for this branch alone.
        val jump = (padding.index until padding.index + 4).firstOrNull { code[it].opcode == Opcode.GOTO }
            ?: throw PatchException("Missing end of the floating date in $pill")
        val copy = (jump + 1..jump + 3).firstOrNull { code[it].opcode == Opcode.MOVE_OBJECT }
            ?: throw PatchException("Missing modifier of the inline date in $pill")
        val inline = (code[copy] as TwoRegisterInstruction).registerA
        pill.addInstructions(
            copy + 1,
            """
                invoke-static/range { p1 .. p1 }, $DAY_CLASS->time(Ljava/lang/String;)V
                invoke-static/range { v$inline .. v$inline }, $DAY_CLASS->inline(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$inline
                check-cast v$inline, $MODIFIER
            """,
        )
        val sides = padding.getInstruction<FiveRegisterInstruction>()
        pill.addInstructions(
            padding.index,
            """
                invoke-static { v${sides.registerD} }, $DAY_CLASS->horizontal(F)F
                move-result v${sides.registerD}
                invoke-static { v${sides.registerE} }, $DAY_CLASS->vertical(F)F
                move-result v${sides.registerE}
            """,
        )
        val color = background.getInstruction<FiveRegisterInstruction>()
        pill.addInstructions(
            background.index,
            """
                invoke-static { v${color.registerC}, v${color.registerD} }, $DAY_CLASS->surface(J)J
                move-result-wide v${color.registerC}
            """,
        )

        StickyDateFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $DAY_CLASS->top(Ljava/lang/Object;)V",
        )

        UnreadLineFingerprint.method.wrapModifier(
            UnreadLineFingerprint.instructionMatches[0].index, "$HORIZON_CLASS->light",
        )
        ReplyIconFingerprint.method.wrapModifier(
            ReplyIconFingerprint.instructionMatches[1].index, "$REPLY_CLASS->glass",
        )

        for (variant in listOf(1, 5)) {
            val fingerprint = ReplyProgressFingerprint(variant)
            val message = fingerprint.method
            val threshold = fingerprint.instructionMatches.single().index
            val read = message.implementation!!.instructions.elementAt(threshold - 1)
            if (read.opcode != Opcode.IGET) throw PatchException("Missing progress of the reply pull in $message")
            val progress = (read as TwoRegisterInstruction).registerA
            message.addInstructions(
                threshold,
                """
                    invoke-static/range { v$progress .. v$progress }, $REPLY_CLASS->progress(F)F
                    move-result v$progress
                """,
            )
        }
    }
}
