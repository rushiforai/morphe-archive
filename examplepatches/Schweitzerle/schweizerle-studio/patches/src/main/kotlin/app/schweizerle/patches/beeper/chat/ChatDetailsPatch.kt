package app.schweizerle.patches.beeper.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.schweizerle.patches.beeper.chatlist.chatListGlassPatch
import app.schweizerle.patches.beeper.settings.EXTENSION_PACKAGE
import app.schweizerle.patches.beeper.settings.settingsPatch
import app.schweizerle.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.schweizerle.patches.shared.MODIFIER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val REACTIONS_CLASS = "${EXTENSION_PACKAGE}Reactions;"
private const val TYPING_CLASS = "${EXTENSION_PACKAGE}TypingDrops;"
private const val LINE_CLASS = "${EXTENSION_PACKAGE}ReplyLine;"
private const val LINK_CLASS = "${EXTENSION_PACKAGE}LinkCard;"
private const val VOICE_CLASS = "${EXTENSION_PACKAGE}VoiceWave;"
private const val VEIL_CLASS = "${EXTENSION_PACKAGE}Veil;"

private const val BRUSH = "Lc61;"

@Suppress("unused")
val chatDetailsPatch = patch(
    name = "Chat details",
    description = "Reactions as beads of glass that spark when they arrive, liquid drops while somebody types, a " +
        "thread of light from a reply to its message, voice messages with a swell, links on glass and soft light " +
        "behind a message you hold.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    // The canvas hooks that draw these elements are part of the chat list patch.
    dependsOn(settingsPatch, chatListGlassPatch)

    extendWith("extensions/extension.mpe")

    execute {
        reactions()
        typing()
        replies()
        links()
        voice()
        holding()
    }
}

/** The register the call at this index puts its result into. */
private fun MutableMethod.resultOf(call: Int): Int {
    val result = getInstruction(call + 1)
    if (result.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("Unused result at $call in $this")
    return (result as OneRegisterInstruction).registerA
}

private fun reactions() {
    // A chip's shadow would shine through glass.
    ChipShadowFingerprint.method.apply {
        addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $REACTIONS_CLASS->isFlat()Z
                move-result v0
                if-eqz v0, :shadow
                return-object p0
            """,
            ExternalLabel("shadow", getInstruction(0)),
        )
    }

    for (row in listOf('o', 'p')) {
        val fingerprint = ReactionRowFingerprint(row)
        val method = fingerprint.method
        val (group, background, compare) = fingerprint.instructionMatches
        if (compare.index != background.index + 2) throw PatchException("Missing own reaction in $method")
        val color = background.getInstruction<FiveRegisterInstruction>()
        val own = compare.getInstruction<FiveRegisterInstruction>().registerD
        // Later index first.
        method.addInstructions(
            background.index,
            """
                invoke-static { v${color.registerC}, v${color.registerD}, v$own }, $REACTIONS_CLASS->chip(JLjava/lang/Object;)J
                move-result-wide v${color.registerC}
            """,
        )
        val list = method.resultOf(group.index)
        method.addInstructions(
            group.index + 2,
            "invoke-static/range { v$list .. v$list }, $REACTIONS_CLASS->group(Ljava/lang/Object;)V",
        )
    }

    for (fingerprint in listOf(ThreadChipFingerprint, AddReactionFingerprint)) {
        val background = fingerprint.instructionMatches.single()
        val color = background.getInstruction<FiveRegisterInstruction>()
        fingerprint.method.addInstructions(
            background.index,
            """
                invoke-static { v${color.registerC}, v${color.registerD} }, $REACTIONS_CLASS->plain(J)J
                move-result-wide v${color.registerC}
            """,
        )
    }
}

private fun typing() {
    val surface = TypingBubbleFingerprint.instructionMatches.single()
    // Surface(modifier, shape, color, contentColor, …) in consecutive registers.
    val first = surface.getInstruction<RegisterRangeInstruction>().startRegister
    val color = first + 2
    val content = first + 4
    TypingBubbleFingerprint.method.addInstructions(
        surface.index,
        """
            invoke-static/range { v$color .. v${color + 1} }, $TYPING_CLASS->surface(J)J
            move-result-wide v$color
            invoke-static/range { v$content .. v${content + 1} }, $TYPING_CLASS->dots(J)J
            move-result-wide v$content
            invoke-static/range { v$first .. v$first }, $TYPING_CLASS->bubble(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$first
            check-cast v$first, $MODIFIER
        """,
    )
}

private fun replies() {
    fun MutableMethod.colorLine(register: Int) = addInstructions(
        0,
        """
            invoke-static/range { p$register .. p${register + 1} }, $LINE_CLASS->line(J)J
            move-result-wide p$register
        """,
    )
    for (piece in 'a'..'e') ReplyLineFingerprint(piece).method.colorLine(1)
    ReplyLinesFingerprint.method.colorLine(6)

    val border = QuoteFingerprint.instructionMatches.single()
    val quote = border.getInstruction<FiveRegisterInstruction>()
    QuoteFingerprint.method.addInstructions(
        border.index,
        """
            invoke-static { v${quote.registerC}, v${quote.registerF} }, $LINE_CLASS->quote(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v${quote.registerC}
            check-cast v${quote.registerC}, $MODIFIER
            invoke-static { v${quote.registerD} }, $LINE_CLASS->edge(F)F
            move-result v${quote.registerD}
        """,
    )
}

private fun links() {
    val method = LinkCardFingerprint.method
    val (surface, clip) = LinkCardFingerprint.instructionMatches
    val shape = clip.getInstruction<FiveRegisterInstruction>().registerD
    val card = method.resultOf(clip.index)
    if (card == shape) throw PatchException("The outline of the link is gone in $method")
    // Later index first.
    method.addInstructions(
        clip.index + 2,
        """
            invoke-static { v$card, v$shape }, $LINK_CLASS->card(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$card
            check-cast v$card, $MODIFIER
        """,
    )
    val color = surface.getInstruction<OneRegisterInstruction>().registerA
    method.addInstructions(
        surface.index + 1,
        """
            invoke-static/range { v$color .. v${color + 1} }, $LINK_CLASS->surface(J)J
            move-result-wide v$color
        """,
    )
}

private fun voice() {
    val method = PlayedBarsFingerprint.method
    val (played, bar) = PlayedBarsFingerprint.instructionMatches
    val color = bar.getInstruction<FiveRegisterInstruction>()
    // Later index first.
    method.addInstructions(
        bar.index,
        """
            invoke-static { v${color.registerE}, v${color.registerF} }, $VOICE_CLASS->bar(J)J
            move-result-wide v${color.registerE}
        """,
    )
    val bars = method.resultOf(played.index)
    method.addInstructions(
        played.index + 2,
        "invoke-static/range { v$bars .. v$bars }, $VOICE_CLASS->played(Ljava/util/List;)V",
    )
}

private fun holding() {
    for ((owner, name) in listOf(
        "Lcom/beeper/conversation/ui/c;" to "a",
        "Lcom/beeper/inbox4/ui/a;" to "k",
        "Lcom/beeper/inbox4/ui/components/e;" to "n",
    )) {
        val fingerprint = HoldLayerFingerprint(owner, name)
        val layer = fingerprint.instructionMatches.single()
        val brush = layer.getInstruction<RegisterRangeInstruction>().startRegister + 1
        fingerprint.method.addInstructions(
            layer.index,
            """
                invoke-static/range { v$brush .. v$brush }, $VEIL_CLASS->cover(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$brush
                check-cast v$brush, $BRUSH
            """,
        )
    }
}
