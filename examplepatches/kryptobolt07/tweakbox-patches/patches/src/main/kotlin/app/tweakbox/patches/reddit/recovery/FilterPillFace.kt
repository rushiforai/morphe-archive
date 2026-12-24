package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The float 20.0 (`20.dp`) as the raw bits Reddit's pill loads for the size of its icon and the space at its sides. */
private const val ICON_SIZE_20_DP = 0x41a00000

/** The profile Posts tab's Feed Options pill: a test tag, then Reddit's pill composable with its tap. */
private object FeedOptionsPillFingerprint : Fingerprint(
    filters = listOf(
        string("feed_options"),
        methodCall(parameters = listOf("I", "L", "L", FILTER_FUNCTION0, "Z"), returnType = "V"),
    ),
)

private object SortButtonContentFingerprint : Fingerprint(definingClass = SORT_BUTTON, name = "Content", returnType = "V")

private object SavedButtonContentFingerprint : Fingerprint(definingClass = SAVED_BUTTON, name = "Content", returnType = "V")

/** Draws Reddit's pill in place of the sort and Saved dropdown buttons when the extension asks for it. */
internal fun installPill() {
    val pillMatch = FeedOptionsPillFingerprint.match()
    val pill = pillMatch.let { match ->
        match.method.instructions.firstNotNullOf { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.takeIf {
                insn.opcode == Opcode.INVOKE_STATIC && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString).let { p ->
                        p.size == 5 && p[0] == "I" && p[3] == FILTER_FUNCTION0 && p[4] == "Z"
                    }
            }
        }
    }
    val pillInsns = pillMatch.method.instructions.toList()
    val pillIdx = pillInsns.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_STATIC && ref == pill
    }
    check(pillIdx > 0) { "Feed options pill call not found" }
    val feedOptionsIdx = pillInsns.indexOfFirst {
        it.opcode == Opcode.CONST_STRING && (it as ReferenceInstruction).reference.toString() == "feed_options"
    }
    check(feedOptionsIdx in 0 until pillIdx) { "Feed options test tag not found" }
    val modifierCompanion = pillInsns.drop(feedOptionsIdx + 1).take(5).firstNotNullOf { insn ->
        if (insn.opcode == Opcode.SGET_OBJECT) {
            ((insn as ReferenceInstruction).reference as FieldReference).takeIf { it.type == it.definingClass }
        } else {
            null
        }
    }
    val composer = pill.parameterTypes[1].toString()
    val modifier = pill.parameterTypes[2].toString()
    val padding = pillInsns.subList(feedOptionsIdx + 1, pillIdx).firstNotNullOf { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.takeIf {
            (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                it.returnType == modifier &&
                it.parameterTypes.map(CharSequence::toString) == listOf(modifier, "F", "F", "F", "F", "I")
        }
    }
    // Our buttons take explicit start, top, end and bottom padding so every tab has symmetric edges.
    replaceSignedOutBridge(PILLS, "drawPill", locals = 6) {
        """
            sget-object v0, $modifierCompanion
            check-cast v0, $modifier
            move v1, p1
            move v2, p2
            move v3, p3
            move v4, p4
            const/4 v5, 0x0
            invoke-static/range {v0 .. v5}, $padding
            move-result-object v2
            const/4 v0, 0x0
            const/4 v1, 0x1
            check-cast p0, $composer
            check-cast p5, $FILTER_FUNCTION0
            invoke-static {v0, p0, v2, p5, v1}, $pill
            return-void
        """
    }
    installPillFace(pill, modifier)
    val surface = installScrollRow(composer)
    installStrip(composer, modifier, modifierCompanion, surface)

    replaceSignedOutBridge(PILLS, "anySortButton", locals = 1) {
        """
            sget-object v0, $SORT_BUTTON->BEST:$SORT_BUTTON
            return-object v0
        """
    }

    // On Posts the pill becomes our Sort button and the other two follow it in Reddit's scrolling row. The flair tap
    // read just before the pill tells a profile's bar from a community's.
    val pillCall = pillInsns[pillIdx] as FiveRegisterInstruction
    val flairTap = (feedOptionsIdx downTo 0).first {
        pillInsns[it].opcode == Opcode.CHECK_CAST && (pillInsns[it] as ReferenceInstruction).reference.toString() == FILTER_FUNCTION1
    }.let { (pillInsns[it] as OneRegisterInstruction).registerA }
    val rewritten = pillInsns.subList(feedOptionsIdx, pillIdx).any {
        it.opcode.setsRegister() && (it as OneRegisterInstruction).registerA == flairTap
    }
    check(!rewritten && flairTap <= 15) { "Feed options flair tap moved" }
    pillMatch.method.addInstructions(
        pillIdx + 1,
        "invoke-static {v${pillCall.registerF}, v${pillCall.registerD}}, " +
            "$PILLS->postsButtons(Ljava/lang/Object;Ljava/lang/Object;)V",
    )
    pillMatch.method.addInstructions(
        pillIdx,
        """
            invoke-static {v${pillCall.registerF}, v$flairTap}, $PILLS->postsSort(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v${pillCall.registerF}
            check-cast v${pillCall.registerF}, $FILTER_FUNCTION0
        """.trimIndent(),
    )

    // SortDropdownButton.Content(timeFrame, onClick, enabled, modifier, composer, changed, default)
    SortButtonContentFingerprint.match().method.let { content ->
        check(content.body.registerCount - 8 >= 4) { "Sort dropdown button has too few registers" }
        check(content.parameterTypes.size == 7 && content.parameterTypes[1].toString() == FILTER_FUNCTION0) {
            "Sort dropdown button changed shape"
        }
        content.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p2
                move-object/from16 v2, p5
                invoke-static {v0, v1, v2}, $PILLS->sortButton(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :tweakbox_native_button
                return-void
            """.trimIndent(),
            ExternalLabel("tweakbox_native_button", content.getInstruction(0)),
        )
    }
    // SavedDropdownButton.Content(onClick, modifier, composer, changed, default)
    SavedButtonContentFingerprint.match().method.let { content ->
        check(content.body.registerCount - 6 >= 4) { "Saved dropdown button has too few registers" }
        check(content.parameterTypes.size == 5 && content.parameterTypes[0].toString() == FILTER_FUNCTION0) {
            "Saved dropdown button changed shape"
        }
        content.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p3
                invoke-static {v0, v1}, $PILLS->savedButton(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :tweakbox_native_saved
                return-void
            """.trimIndent(),
            ExternalLabel("tweakbox_native_saved", content.getInstruction(0)),
        )
    }
}

/** Lets a button of ours put its own icon, description and label on Reddit's pill, and wires barHeightIn. */
private fun installPillFace(pill: MethodReference, modifier: String) {
    val method = Fingerprint(
        definingClass = pill.definingClass, name = pill.name,
        parameters = pill.parameterTypes.map(CharSequence::toString), returnType = "V",
    ).match().method
    val insns = method.instructions.toList()
    val heightIn = insns.firstNotNullOf { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.takeIf {
            insn.opcode == Opcode.INVOKE_STATIC &&
                it.returnType == modifier &&
                it.parameterTypes.map(CharSequence::toString) == listOf(modifier, "F", "F", "I")
        }
    }
    replaceSignedOutBridge(PILLS, "barHeightIn", locals = 3) {
        """
            check-cast p0, $modifier
            invoke-static {}, $PILLS->barHeight()F
            move-result v0
            const/4 v1, 0x0
            invoke-static {p0, p1, v0, v1}, $heightIn
            move-result-object v0
            return-object v0
        """
    }
    val texts = insns.indices.filter { i ->
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
        insns[i].opcode == Opcode.INVOKE_STATIC && ref?.returnType == "Ljava/lang/String;" &&
            ref.parameterTypes.size == 2 && ref.parameterTypes[1].toString() == "I"
    }
    check(texts.size == 2) { "Pill reads ${texts.size} labels" }
    // Sizes of the icon and the space at the sides.
    val size = insns.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == ICON_SIZE_20_DP }
    val sized = insns[size + 1]
    check(size in 0 until texts[0] && sized.opcode == Opcode.INVOKE_STATIC) { "Pill icon size moved" }
    val sizeReg = (insns[size] as OneRegisterInstruction).registerA
    // The sized modifier's register is free until the call fills it.
    val sizeFree = (insns[size + 2] as OneRegisterInstruction).registerA
    check(sizeFree <= 15 && sizeFree != sizeReg && sizeFree != (sized as FiveRegisterInstruction).registerC) {
        "Pill icon size registers moved"
    }
    val pad = insns.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_STATIC && ref?.returnType == pill.parameterTypes[2].toString() &&
            ref.parameterTypes.drop(1).map(CharSequence::toString) == listOf("F", "F")
    }
    val padReg = (insns[pad] as FiveRegisterInstruction).registerD
    // The call that makes the pill clickable comes right before, and its extra arguments are done with.
    val click = insns[pad - 2]
    check(click.opcode == Opcode.INVOKE_STATIC_RANGE && pad < size) { "Pill padding moved" }
    val padFree = (click as RegisterRangeInstruction).startRegister + 1

    // The icon's description is read right before the icon is drawn, whose first two arguments are the icon and it.
    val draw = (texts[0] until texts[1]).first { insns[it].opcode == Opcode.INVOKE_STATIC_RANGE }
    val icon = (insns[draw] as RegisterRangeInstruction).startRegister
    val iconType = ((insns[draw] as ReferenceInstruction).reference as MethodReference).parameterTypes[0]
    val description = (insns[texts[0] + 1] as OneRegisterInstruction).registerA
    val label = (insns[texts[1] + 1] as OneRegisterInstruction).registerA
    check(description == icon + 1) { "Pill icon arguments moved" }

    val labelFree = deadLowReg(insns, texts[1] + 2, setOf(label))
    method.addInstructions(
        texts[1] + 2,
        """
            move-object/from16 v$labelFree, p3
            invoke-static {v$label, v$labelFree}, $PILLS->labelText(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v$label
        """.trimIndent(),
    )
    val free = deadLowReg(insns, texts[0] + 2, setOf(description, icon))
    method.addInstructions(
        texts[0] + 2,
        """
            move-object/from16 v$free, p3
            invoke-static {v$description, v$free}, $PILLS->describe(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v$description
            move-object/from16 v$free, p3
            invoke-static {v$icon, v$free}, $PILLS->pillIcon(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$icon
            check-cast v$icon, $iconType
        """.trimIndent(),
    )
    method.addInstructions(
        size + 1,
        """
            move-object/from16 v$sizeFree, p3
            invoke-static {v$sizeReg, v$sizeFree}, $PILLS->pillIconSize(FLjava/lang/Object;)F
            move-result v$sizeReg
        """.trimIndent(),
    )
    method.addInstructions(
        pad,
        """
            move-object/from16 v$padFree, p3
            invoke-static {v$padReg, v$padFree}, $PILLS->pillPadding(FLjava/lang/Object;)F
            move-result v$padReg
        """.trimIndent(),
    )
}
