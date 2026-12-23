package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CHAT_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatRow;"
private const val VIEW = "Landroid/view/View;"
private const val STRING = "Ljava/lang/String;"

// Modern UI, chat screen, phases 1 (bubbles) and 2 (runs: avatar, sender name, reply card).

/**
 * Phases 1 and 2: bubble drawing, sizes, margins and text paint (`ChatRow` and `ChatRowHasCaption`), then the
 * run hooks (avatar, sender name, reply card).
 */
internal fun hookBubbles(row: List<MutableMethod>): List<MutableMethod> {
    val edited = mutableListOf<MutableMethod>()

    edited += hookBubbleDrawing(row.one("R", listOf(CANVAS, "I", "I", "I", "I"), "V"))

    // Horizontal padding: one value for both sides.
    for (name in listOf("getBubblePaddingLeft", "getBubblePaddingRight")) {
        edited += hookSizeGetter(row.one(name, emptyList(), "I"), "paddingHorizontal")
    }
    edited += hookSizeGetter(row.one("getDefaultBubblePaddingTop", emptyList(), "I"), "paddingTop")
    edited += hookSizeGetter(row.one("getDefaultBubblePaddingBottom", emptyList(), "I"), "paddingBottom")
    edited += hookMaxWidth(row.one("getBubbleMaxWidth", emptyList(), "I"))
    edited += hookMinWidth(row.one("getBubbleMinWidth", emptyList(), "I"))
    edited += hookMarginTop(row.one("getBubbleMarginTop", emptyList(), "I"))
    edited += hookMarginBottom(row.one("getBubbleMarginBottom", emptyList(), "I"))

    val caption = mutableClassDefBy(CHAT_ROW_HAS_CAPTION).methods.toList()
    edited += hookTextWidth(caption.one("i2", listOf(MESSAGE, GROUPING, "I"), "V"))
    edited += hookSentTextPaint(caption.one("y2", listOf(MESSAGE, STRING, "I", "Z"), "Lhl4;"))

    // Phase 2: runs.
    edited += hookRunEnd()
    edited += hookAvatarRule(row.one("y", listOf(MESSAGE, GROUPING), "Z"))
    edited += hookAvatarRebindCheck(row.one("L", listOf(MESSAGE, GROUPING), "Z"))
    edited += hookAvatarPosition(row.one("l1", listOf("I", "Z"), "V"))
    edited += hookChipPosition(row.one("l1", listOf("I", "Z"), "V"))
    edited += hookSenderName(row.one("e0", listOf(CANVAS, "Z"), "V"))
    edited += hookReplyCard(row.one("Q", listOf(CANVAS), "V"))
    return edited
}


/**
 * `ChatRow.R(Canvas, l, t, r, b)`: v0..v5 are free (12 registers, 6 parameters). The row state is packed
 * into v5, so that `invoke-static/range {v5 .. v11}` (flags, this, canvas, l, t, r, b) fits one call.
 * See `ChatStyle` for the layout of the flags.
 */
private fun hookBubbleDrawing(method: MutableMethod): MutableMethod {
    check(method.implementation!!.registerCount == 12) { "ChatRow.R: unexpected register count" }
    method.prologue(
        """
        iget-object v0, p0, $CHAT_ROW->j:$GROUPING
        if-eqz v0, :stock
        invoke-virtual {p0}, $CHAT_ROW->getBackgroundTopRegionHeight()I
        move-result v1
        if-nez v1, :stock
        iget-boolean v5, v0, $GROUPING->g:Z
        iget-boolean v1, v0, $GROUPING->f:Z
        shl-int/lit8 v1, v1, 0x1
        or-int/2addr v5, v1
        iget-object v1, p0, $CHAT_ROW->i:$MESSAGE
        invoke-virtual {v1}, $MESSAGE->R3()Z
        move-result v1
        shl-int/lit8 v1, v1, 0x2
        or-int/2addr v5, v1
        iget-boolean v1, p0, $CHAT_ROW->A1:Z
        shl-int/lit8 v1, v1, 0x3
        or-int/2addr v5, v1
        invoke-virtual {p0}, $CHAT_ROW->S0()Z
        move-result v1
        shl-int/lit8 v1, v1, 0x4
        or-int/2addr v5, v1
        invoke-virtual {p0}, $CHAT_ROW->getBubbleStyle()I
        move-result v1
        shl-int/lit8 v1, v1, 0x8
        or-int/2addr v5, v1
        ${chatMode("v1")}
        shl-int/lit8 v1, v1, 0xc
        or-int/2addr v5, v1
        invoke-static/range {v5 .. v11}, $MODERN_CHAT->drawBubble(I$VIEW${CANVAS}IIII)Z
        move-result v0
        if-eqz v0, :stock
        return-void
        """,
    )
    return method
}

/**
 * A `()I` size getter of ChatRow with at least one free register: asks the extension, with the row and
 * the chat mode, and returns its answer unless it is negative. Only for plain bubbles (style 0).
 */
private fun hookSizeGetter(method: MutableMethod, hook: String): MutableMethod {
    check(method.implementation!!.registerCount >= 2) { "ChatRow.${method.name}: no free register" }
    method.prologue(
        """
        invoke-virtual {p0}, $CHAT_ROW->getBubbleStyle()I
        move-result v0
        if-nez v0, :stock
        ${chatMode("v0")}
        invoke-static {p0, v0}, $MODERN_CHAT->$hook(${VIEW}I)I
        move-result v0
        if-ltz v0, :stock
        return v0
        """,
    )
    return method
}

/** `getBubbleMaxWidth()`: the extension gets the chat width (`getWidthMeasurement()`). */
private fun hookMaxWidth(method: MutableMethod): MutableMethod {
    check(method.implementation!!.registerCount >= 3) { "ChatRow.getBubbleMaxWidth: no free registers" }
    method.prologue(
        """
        invoke-virtual {p0}, $CHAT_ROW->getBubbleStyle()I
        move-result v0
        if-nez v0, :stock
        ${chatMode("v0")}
        invoke-virtual {p0}, $CHAT_ROW->getWidthMeasurement()I
        move-result v1
        invoke-static {p0, v0, v1}, $MODERN_CHAT->maxWidth(${VIEW}II)I
        move-result v0
        if-ltz v0, :stock
        return v0
        """,
    )
    return method
}

/**
 * `ChatRowHasCaption.i2`: the `iput` of the text width (`C7`) goes through the extension, which drops
 * Zalo's 60dp floor under a plain text row. The value register is reused for the call.
 */
private fun hookTextWidth(method: MutableMethod): MutableMethod {
    val instructions = method.implementation!!.instructions.toList()
    val stores = instructions.withIndex().filter { (_, instruction) ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        instruction.opcode == Opcode.IPUT && reference?.name == "C7" && reference.definingClass == CHAT_ROW_HAS_CAPTION
    }
    check(stores.size == 1) { "ChatRowHasCaption.i2: C7 store not found once" }
    val (index, store) = stores.single()
    val value = (store as TwoRegisterInstruction).registerA
    check(value < 16) { "ChatRowHasCaption.i2: C7 value register too high" }
    method.addInstructions(
        index,
        """
        invoke-static {p0, v$value}, $MODERN_CHAT->textWidth(${VIEW}I)I
        move-result v$value
        """,
    )
    return method
}

/**
 * `getBubbleMinWidth()`: Zalo's special minimums (`W1`, `J5`, `K5`, `p2`) keep the stock value, so the
 * extension is only asked when none of them is set.
 */
private fun hookMinWidth(method: MutableMethod): MutableMethod {
    check(method.implementation!!.registerCount >= 2) { "ChatRow.getBubbleMinWidth: no free register" }
    method.prologue(
        """
        iget-boolean v0, p0, $CHAT_ROW->W1:Z
        if-nez v0, :stock
        iget-boolean v0, p0, $CHAT_ROW->J5:Z
        if-nez v0, :stock
        iget-boolean v0, p0, $CHAT_ROW->K5:Z
        if-nez v0, :stock
        iget-boolean v0, p0, $CHAT_ROW->p2:Z
        if-nez v0, :stock
        invoke-virtual {p0}, $CHAT_ROW->getBubbleStyle()I
        move-result v0
        if-nez v0, :stock
        ${chatMode("v0")}
        invoke-static {p0, v0}, $MODERN_CHAT->minWidth(${VIEW}I)I
        move-result v0
        if-ltz v0, :stock
        return v0
        """,
    )
    return method
}

/** `getBubbleMarginTop()`: `C5` is the run-start flag Zalo copies from `sy3.g`. */
private fun hookMarginTop(method: MutableMethod): MutableMethod {
    check(method.implementation!!.registerCount >= 3) { "ChatRow.getBubbleMarginTop: no free registers" }
    method.prologue(
        """
        invoke-virtual {p0}, $CHAT_ROW->getBubbleStyle()I
        move-result v0
        if-nez v0, :stock
        ${chatMode("v0")}
        iget-boolean v1, p0, $CHAT_ROW->C5:Z
        invoke-static {p0, v0, v1}, $MODERN_CHAT->marginTop(${VIEW}IZ)I
        move-result v0
        if-ltz v0, :stock
        return v0
        """,
    )
    return method
}

/** `getBubbleMarginBottom()`: the newest row (`c4`, copied from `sy3.h`) keeps Zalo's gap above the composer. */
private fun hookMarginBottom(method: MutableMethod): MutableMethod {
    check(method.implementation!!.registerCount >= 2) { "ChatRow.getBubbleMarginBottom: no free register" }
    method.prologue(
        """
        iget-boolean v0, p0, $CHAT_ROW->c4:Z
        if-nez v0, :stock
        invoke-virtual {p0}, $CHAT_ROW->getBubbleStyle()I
        move-result v0
        if-nez v0, :stock
        ${chatMode("v0")}
        invoke-static {p0, v0}, $MODERN_CHAT->marginBottom(${VIEW}I)I
        move-result v0
        if-ltz v0, :stock
        return v0
        """,
    )
    return method
}

/**
 * `ChatRowHasCaption.y2(h04, text, width, z)` builds the message text layout with the shared chat paint
 * `h04.a2()`. For a sent text message the paint is replaced by a copy in the on-accent colour (the
 * shared paint is never touched: Custom font sets its typeface at the end of `a2()`).
 *
 * `this` is lost in this method after the `u7` check (its register is reused), so the decision is made in
 * a prologue and kept in v1, which no instruction of the method reads before the `a2()` call; it is
 * consumed right after `a2()`. The translated-text branch (`u7`, through `h04.Y2`) keeps the stock paint.
 */
private fun hookSentTextPaint(method: MutableMethod): MutableMethod {
    val instructions = method.implementation!!.instructions.toList()
    val paintCall = instructions.indexOfFirst {
        val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
        it.opcode == Opcode.INVOKE_VIRTUAL && reference?.definingClass == MESSAGE &&
            reference.name == "a2" && reference.returnType == TEXT_PAINT
    }
    check(paintCall > 0 && instructions.count {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "a2"
    } == 1) { "ChatRowHasCaption.y2: a2() call not found once" }
    val result = instructions[paintCall + 1]
    check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
    val paintRegister = (result as OneRegisterInstruction).registerA
    check(paintRegister != 1) { "ChatRowHasCaption.y2: v1 holds the paint" }
    // v1 must be untouched between the start of the method and the paint.
    instructions.subList(0, paintCall + 2).forEach {
        check((it as? OneRegisterInstruction)?.registerA != 1)
        val five = it as? FiveRegisterInstruction
        if (five != null) {
            val used = listOf(five.registerC, five.registerD, five.registerE, five.registerF, five.registerG)
                .take(five.registerCount)
            check(1 !in used) { "ChatRowHasCaption.y2: v1 is used before a2()" }
        }
    }
    check(method.implementation!!.registerCount == 13)

    method.addInstructionsWithLabels(
        paintCall + 2,
        """
        if-eqz v1, :skip
        invoke-static {v$paintRegister}, $MODERN_CHAT->sentTextPaint($TEXT_PAINT)$TEXT_PAINT
        move-result-object v$paintRegister
        """.trimIndent(),
        ExternalLabel("skip", method.getInstruction(paintCall + 2)),
    )
    method.addInstructionsWithLabels(
        0,
        """
        invoke-virtual {p1}, $MESSAGE->R3()Z
        move-result v1
        if-eqz v1, :done
        ${chatMode("v1")}
        invoke-static {p0, v1}, $MODERN_CHAT->sentText(${VIEW}I)Z
        move-result v1
        """.trimIndent(),
        ExternalLabel("done", method.getInstruction(0)),
    )
    return method
}

private const val LAYOUT = "Landroid/text/Layout;"
private const val STATIC_LAYOUT = "Landroid/text/StaticLayout;"
private const val RECT_F = "Landroid/graphics/RectF;"

/**
 * `ChatRow.y(h04, sy3)`: whether the row shows the avatar (`N1`). Stock answers `sy3.q`, the first message
 * of a received run; in the modern chat it is the last one (`sy3.f`). The method has one free register
 * (`v0`; `p0..p2` are v1..v3), so the extension is asked first with the row and the chat mode and only
 * a "yes" reads the grouping. Style-1 rows (borderless media) have no avatar column and stay stock.
 */
private fun hookAvatarRule(method: MutableMethod): MutableMethod {
    check(method.implementation!!.registerCount == 4) { "ChatRow.y: unexpected register count" }
    method.prologue(
        """
        invoke-virtual {p0}, $CHAT_ROW->getBubbleStyle()I
        move-result v0
        if-nez v0, :stock
        ${chatMode("v0")}
        invoke-static {p0, v0}, $MODERN_CHAT->avatarOnLast(${VIEW}I)Z
        move-result v0
        if-eqz v0, :stock
        invoke-virtual {p1}, $MESSAGE->R3()Z
        move-result v0
        if-nez v0, :none
        iget-boolean v0, p2, $GROUPING->f:Z
        return v0
        :none
        const/4 v0, 0x0
        return v0
        """,
    )
    return method
}

/**
 * `fr4.a0()` groups the messages, newest first, and keeps "the older message ends a run" (its `sy3.f`) for the
 * next round: another sender, or more than 30 minutes apart. A system line ("X changed the chat background")
 * has a sender too, so it would join the run and take the avatar, which it does not draw. Zalo's own rule for
 * `sy3.g`, `p0(a, b)` = "b can be in one run with a", is false for every such line; asked with the line itself
 * as both arguments (same sender), it tells the extension to end the run there.
 */
private fun hookRunEnd(): MutableMethod {
    val method = mutableClassDefBy("Lfr4;").methods.toList().one("a0", emptyList(), "V")
    val instructions = method.instructionList()
    val gap = instructions.withIndex().single { (_, instruction) ->
        (instruction as? WideLiteralInstruction)?.wideLiteral == 1_800_000L
    }.index
    val equals = (gap until instructions.size).first {
        methodOf(instructions[it])?.let { call -> call.definingClass == "Ljava/lang/String;" && call.name == "equals" } == true
    }
    // The newer message is the first one whose sender is read.
    val message = (gap..equals).first { fieldOf(instructions[it])?.let { field -> field.definingClass == MESSAGE && field.name == "c" } == true }
        .let { (instructions[it] as TwoRegisterInstruction).registerB }
    val adapter = (instructions.single { methodOf(it)?.let { call -> call.definingClass == "Lfr4;" && call.name == "s0" } == true }
        as FiveRegisterInstruction).registerC
    val free = (instructions[equals + 1] as OneRegisterInstruction).registerA
    val store = (equals until instructions.size).first { instructions[it].opcode == Opcode.MOVE_FROM16 }
    check(store - equals < 10) { "fr4.a0: the run end is not stored after the sender check" }
    val (kept, value) = (instructions[store] as TwoRegisterInstruction).let { it.registerA to it.registerB }
    check(listOf(free, value, message, adapter).distinct().size == 4) { "fr4.a0: unexpected registers" }
    // After the store, which both outcomes branch to.
    method.addInstructions(store + 1, """
        invoke-virtual {v$adapter, v$message, v$message}, Lfr4;->p0($MESSAGE$MESSAGE)Z
        move-result v$free
        invoke-static {v$value, v$free}, $MODERN_CHAT->runEnds(ZZ)Z
        move-result v$value
        move/from16 v$kept, v$value
    """.trimIndent())
    return method
}

/**
 * `ChatRow.L(h04, sy3)` (rebind check) compares `N1` with `sy3.q`; `N1` now comes from `y()`, so the
 * comparison asks `y()` too, or every avatar row would look changed and be rebound each time.
 */
private fun hookAvatarRebindCheck(method: MutableMethod): MutableMethod {
    val instructions = method.instructionList()
    val reads = instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.IGET_BOOLEAN &&
            fieldOf(instruction)?.let { it.definingClass == GROUPING && it.name == "q" } == true
    }
    check(reads.size == 1) { "ChatRow.L: expected one read of sy3.q, found ${reads.size}" }
    val index = reads.single().index
    val target = (instructions[index] as OneRegisterInstruction).registerA
    // p0, p1, p2 are this, the message and the grouping state.
    method.replaceInstruction(index, "invoke-virtual {p0, p1, p2}, $CHAT_ROW->y($MESSAGE$GROUPING)Z")
    method.addInstruction(index + 1, "move-result v$target")
    return method
}

/**
 * `ChatRow.l1(int, boolean)` stores the reaction control's left edge (`ff4.a`). Right after that `iput`
 * the extension may replace the value (received rows anchor it to the bubble's left edge); the value
 * register is dead there, so it carries the call.
 */
private fun hookChipPosition(method: MutableMethod): MutableMethod {
    val instructions = method.implementation!!.instructions.toList()
    val stores = instructions.withIndex().filter { (_, instruction) ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        instruction.opcode == Opcode.IPUT && reference?.name == "a" && reference.definingClass == "Lff4;" &&
            reference.type == "I"
    }
    check(stores.size == 1) { "ChatRow.l1: ff4.a store not found once" }
    val (index, store) = stores.single()
    val value = (store as TwoRegisterInstruction).registerA
    val chip = store.registerB
    check(value < 16 && chip < 16) { "ChatRow.l1: ff4.a registers too high" }
    method.addInstructions(
        index + 1,
        """
        invoke-static {p0, v$value}, $MODERN_FOOTER->chipLeft(${VIEW}I)I
        move-result v$value
        iput v$value, v$chip, Lff4;->a:I
        """,
    )
    return method
}

/**
 * `ChatRow.l1(int, boolean)` places the avatar at `L1/M1`, `M1` = the top of the bubble region. Right after
 * `M1` is stored, the extension may move it down so the avatar is bottom-aligned with the bubble (`T`,
 * its bottom). v1 and v2 are overwritten by the code that follows before they are read.
 */
private fun hookAvatarPosition(method: MutableMethod): MutableMethod {
    val instructions = method.instructionList()
    val stores = instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.IPUT && fieldOf(instruction)?.let { it.definingClass == CHAT_ROW && it.name == "M1" } == true
    }
    check(stores.size == 1) { "ChatRow.l1: expected one store of M1, found ${stores.size}" }
    val index = stores.single().index
    val top = (instructions[index] as OneRegisterInstruction).registerA
    check(top == 6) { "ChatRow.l1: M1 comes from v$top, expected v6" }
    check(method.implementation!!.registerCount == 12)
    method.addInstructionsWithLabels(
        index + 1,
        """
        invoke-virtual {p0}, $CHAT_ROW->getDelegate()$DELEGATE
        move-result-object v1
        invoke-interface {v1}, $DELEGATE->Y0()I
        move-result v1
        iget v2, p0, $CHAT_ROW->T:I
        invoke-static {p0, v1, v2, v$top}, $MODERN_CHAT->avatarTop(${VIEW}III)I
        move-result v1
        if-ltz v1, :skip
        iput v1, p0, $CHAT_ROW->M1:I
        """.trimIndent(),
        ExternalLabel("skip", method.getInstruction(index + 1)),
    )
    return method
}

/**
 * `ChatRow.e0(canvas, selection)` draws the group sender name in a pill. In the modern chat the pill goes
 * and the text is drawn small, grey, at the bubble's left edge. v0..v2 are free; `p2` (the flag) is
 * only reused after the extension has said yes, on a path that returns.
 */
private fun hookSenderName(method: MutableMethod): MutableMethod {
    check(method.implementation!!.registerCount == 6) { "ChatRow.e0: unexpected register count" }
    method.prologue(
        """
        ${chatMode("v0")}
        iget-object v1, p0, $CHAT_ROW->U1:$STATIC_LAYOUT
        if-eqz v1, :stock
        invoke-static {p0, v0, p2, v1}, $MODERN_CHAT->senderName(${VIEW}IZ$LAYOUT)Z
        move-result v0
        if-eqz v0, :stock
        invoke-virtual {p1}, $CANVAS->save()I
        invoke-static {p0}, $MODERN_CHAT->senderNameInset($VIEW)I
        move-result v0
        iget v2, p0, $CHAT_ROW->Y1:I
        add-int/2addr v0, v2
        int-to-float v0, v0
        iget v2, p0, $CHAT_ROW->Z1:I
        iget p2, p0, $CHAT_ROW->b2:I
        add-int/2addr v2, p2
        int-to-float v2, v2
        invoke-virtual {p1, v0, v2}, $CANVAS->translate(FF)V
        invoke-virtual {v1, p1}, $LAYOUT->draw($CANVAS)V
        invoke-virtual {p1}, $CANVAS->restore()V
        return-void
        """,
    )
    return method
}

/**
 * `ChatRow.Q(canvas)` draws the sender name and, when the message replies to another, the reply card
 * (`Q4`: background drawable, accent bar `j3`, title `Y4`, text `c5`). Two hooks, both in the `Q4`
 * block where v0..v5 are free:
 *  - before the text is drawn, the extension tints the shared quote paints for a sent row (and puts them
 *    back otherwise);
 *  - in place of the background draw and the bar draw, the extension may draw its own card and bar and
 *    skip both.
 * `modeSent` packs the chat mode (low bits) with the sent flag (bit 4).
 */
private fun hookReplyCard(method: MutableMethod): MutableMethod {
    check(method.implementation!!.registerCount == 8) { "ChatRow.Q: unexpected register count" }
    val instructions = method.instructionList()
    val refBackground = instructions.indexOfFirst { methodOf(it)?.name == "getRefBackgroundDrawable" }
    check(refBackground > 0 && instructions.count { methodOf(it)?.name == "getRefBackgroundDrawable" } == 1) {
        "ChatRow.Q: getRefBackgroundDrawable not found once"
    }
    val draw = (refBackground until instructions.size).first {
        val reference = methodOf(instructions[it])
        instructions[it].opcode == Opcode.INVOKE_VIRTUAL && reference?.definingClass == "Landroid/graphics/drawable/Drawable;" &&
            reference.name == "draw"
    }
    val roundRect = (draw until instructions.size).first { methodOf(instructions[it])?.name == "drawRoundRect" }
    check(draw - refBackground < 12 && roundRect - draw < 8) { "ChatRow.Q: quote card layout changed" }
    // v7 = canvas (p1), v6 = this (p0); v0 holds the background drawable at `draw`.
    check((instructions[draw] as FiveRegisterInstruction).registerC == 0)
    val modeSent = """
        ${chatMode("v1")}
        iget-object v2, p0, $CHAT_ROW->i:$MESSAGE
        invoke-virtual {v2}, $MESSAGE->R3()Z
        move-result v2
        shl-int/lit8 v2, v2, 0x4
        or-int/2addr v1, v2
    """.trimIndent()
    method.addInstructionsWithLabels(
        draw,
        """
        $modeSent
        iget-object v2, p0, $CHAT_ROW->j3:$RECT_F
        invoke-static {v0, p1, p0, v1, v2}, $MODERN_CHAT->quoteBackground($DRAWABLE$CANVAS${VIEW}I$RECT_F)Z
        move-result v1
        if-nez v1, :drawn
        """.trimIndent(),
        ExternalLabel("drawn", method.getInstruction(roundRect + 1)),
    )
    // The text tint goes first in the block (an instruction that no branch targets).
    method.addInstructions(
        refBackground,
        """
        $modeSent
        iget-object v2, p0, $CHAT_ROW->Y4:$STATIC_LAYOUT
        iget-object v3, p0, $CHAT_ROW->c5:$STATIC_LAYOUT
        invoke-static {p0, v1, v2, v3}, $MODERN_CHAT->quoteText(${VIEW}I$LAYOUT$LAYOUT)V
        """.trimIndent(),
    )
    return method
}
