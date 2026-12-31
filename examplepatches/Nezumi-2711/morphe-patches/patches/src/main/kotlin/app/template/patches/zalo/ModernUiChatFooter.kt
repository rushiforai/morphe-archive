package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val CHAT_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatRow;"
private const val VIEW = "Landroid/view/View;"
private const val STRING = "Ljava/lang/String;"

// ==================== phase 3: time and status ====================

private const val DI4 = "Lvm4;"
private const val SECTION_DIVIDER = "Lcom/zing/zalo/ui/chat/chatrow/ChatRowSectionDivider;"

/** Indexes of the invocations of `definingClass->name(parameters)` in this method. */
private fun MutableMethod.callsOf(definingClass: String, name: String, parameters: List<String>): List<Int> =
    instructionList().withIndex().filter { (_, instruction) ->
        methodOf(instruction)?.let {
            it.definingClass == definingClass && it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters
        } == true
    }.map { it.index }

/** Inserts `body(register)` right after the `move-result` of the call at [call]. */
private fun MutableMethod.afterResult(call: Int, resultOpcode: Opcode, body: (Int) -> String) {
    val result = instructionList()[call + 1]
    check(result.opcode == resultOpcode) { "$name: call at $call is not followed by $resultOpcode" }
    addInstructions(call + 2, body((result as OneRegisterInstruction).registerA).trimIndent())
}

/** Runs [body] smali right before the instruction at [index], with `:stock` pointing at that instruction. */
private fun MutableMethod.insertBefore(index: Int, body: String) {
    addInstructionsWithLabels(index, body.trimIndent(), ExternalLabel("stock", getInstruction(index)))
}

/**
 * The footer line (time and status), see `ModernFooter`. `ChatRow.p2` (bind) and `ChatRow.L` (skip-rebind check)
 * are the only callers of `E(sy3)` ("show the footer") and of `getCurrentTimeText()`, so their results are wrapped
 * at the call sites and `E` itself is left alone: Keep recalled messages edits `E` (its first two instructions and
 * register count are checked, and it inserts an early `return true` for recalled rows), and that keeps working in
 * either patch order, because the extension only overrides an answer of true when the row is neither failed nor
 * recalled. For the same reason the two `getCurrentTimeText()` call sites stay two and unmodified; the extension
 * gets the text after Keep recalled messages' own wrapper (or before it, in the other order; it hands recalled
 * rows' text back untouched).
 *
 * Registers: every wrapper reuses the register that already holds the result (`this` is `p0`), so no register
 * is added or read before it is written.
 */
internal fun hookFooter(row: List<MutableMethod>): List<MutableMethod> {
    val bind = row.one("p2", listOf(MESSAGE, GROUPING), "V")
    val rebind = row.one("L", listOf(MESSAGE, GROUPING), "Z")

    for (method in listOf(bind, rebind)) {
        val visible = method.callsOf(CHAT_ROW, "E", listOf(GROUPING))
        check(visible.size == 1) { "ChatRow.${method.name}: expected one call of E(sy3), found ${visible.size}" }
        method.afterResult(visible.single(), Opcode.MOVE_RESULT) { register ->
            """
            invoke-static {p0, v$register}, $MODERN_FOOTER->timeVisible(${VIEW}Z)Z
            move-result v$register
            """
        }
        val text = method.callsOf(CHAT_ROW, "getCurrentTimeText", emptyList())
        check(text.size == 1) { "ChatRow.${method.name}: expected one call of getCurrentTimeText, found ${text.size}" }
        method.afterResult(text.single(), Opcode.MOVE_RESULT_OBJECT) { register ->
            """
            invoke-static {p0, v$register}, $MODERN_FOOTER->footerText($VIEW$STRING)$STRING
            move-result-object v$register
            """
        }
    }

    // p2: text rows ask l2() whether the time goes inside the bubble; a modern row says no.
    val inBubble = bind.callsOf(CHAT_ROW, "l2", emptyList())
    check(inBubble.size == 1) { "ChatRow.p2: expected one call of l2(), found ${inBubble.size}" }
    bind.afterResult(inBubble.single(), Opcode.MOVE_RESULT) { register ->
        """
        invoke-static {p0, v$register}, $MODERN_FOOTER->belowBubble(${VIEW}Z)Z
        move-result v$register
        """
    }

    // q2: `e4 = C(d4, c4)`; `c4` (the newest row) no longer shows the status pill in a modern chat.
    val status = row.one("q2", listOf(MESSAGE, "Z"), "V")
    val pill = status.callsOf(CHAT_ROW, "C", listOf("Z", "Z"))
    check(pill.size == 1) { "ChatRow.q2: expected one call of C(Z,Z), found ${pill.size}" }
    val pillCall = status.instructionList()[pill.single()] as FiveRegisterInstruction
    val newestRead = status.instructionList()[pill.single() - 1]
    check(newestRead.opcode == Opcode.IGET_BOOLEAN && fieldOf(newestRead)?.name == "c4" &&
        (newestRead as OneRegisterInstruction).registerA == pillCall.registerE) { "ChatRow.q2: c4 is not read right before C" }
    status.addInstructions(pill.single(), """
        invoke-static {p0, v${pillCall.registerE}}, $MODERN_FOOTER->statusPill(${VIEW}Z)Z
        move-result v${pillCall.registerE}
    """.trimIndent())

    // i2: `D2 = measure(A2)`, the pill's text width, which would widen a short bubble to the footer's width.
    val measure = row.one("i2", listOf(MESSAGE, GROUPING, "I"), "V")
    val widthStores = measure.instructionList().withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.IPUT && fieldOf(instruction)?.let { it.definingClass == CHAT_ROW && it.name == "D2" } == true
    }
    check(widthStores.size == 1) { "ChatRow.i2: expected one store of D2, found ${widthStores.size}" }
    val widthStore = widthStores.single()
    val width = measure.instructionList()[widthStore.index - 1]
    val widthRegister = (widthStore.value as OneRegisterInstruction).registerA
    check(width.opcode == Opcode.MOVE_RESULT && (width as OneRegisterInstruction).registerA == widthRegister) {
        "ChatRow.i2: D2 is not stored right after a measurement"
    }
    measure.addInstructions(widthStore.index, """
        invoke-static {p0, v$widthRegister}, $MODERN_FOOTER->footerWidth(${VIEW}I)I
        move-result v$widthRegister
    """.trimIndent())

    // c0(canvas, inBubble): v0 is free (8 registers, 3 parameters). Recalled rows and the in-bubble time stay stock.
    val draw = row.one("c0", listOf(CANVAS, "Z"), "V")
    check(draw.implementation!!.registerCount == 8) { "ChatRow.c0: unexpected register count" }
    draw.prologue(
        """
        invoke-static {p0, p1, p2}, $MODERN_FOOTER->drawFooter($VIEW${CANVAS}Z)Z
        move-result v0
        if-eqz v0, :stock
        return-void
        """,
    )
    return listOf(bind, rebind, status, measure, draw)
}

/**
 * Stock Zalo reserves the lower half of the reaction chip below the bubble (and starts the footer under it) only
 * when `H2` is false: in `C1` (measure; jadx shows two reads, one per branch, but the bytecode has one) and `l1`
 * (layout). A modern row sets `H2`, so with a reaction the footer would sit under the bubble, covered by the chip. After each of those reads the
 * extension answers false when the row is modern and the chip is shown. The field itself is untouched: `H2` also
 * decides drawing elsewhere. The reads are found by field, so only the methods and counts are pinned.
 *
 * `C1` also reads `w5` (the row can be reacted to) once: when it is true the row reserves the chip's height
 * (`y`), 14dp under the bubble (the `H2` part) and 5dp, and `l1` places the chip and the footer around it. The
 * extension answers false for a modern row without reactions, so such a row reserves nothing: `y` stays 0, which
 * also makes `l1` skip the chip. `w5` itself is untouched (touch handling reads it).
 */
internal fun hookChipSpacing(row: List<MutableMethod>): List<MutableMethod> {
    val measure = row.filter { it.name == "C1" && it.parameterTypes.size == 1 && it.returnType == it.parameterTypes[0].toString() }
    check(measure.size == 1) { "ChatRow.C1: expected one method, found ${measure.size}" }
    val layout = row.one("l1", listOf("I", "Z"), "V")
    for ((method, expected) in listOf(measure.single() to 1, layout to 1)) {
        val reads = method.instructionList().withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.IGET_BOOLEAN &&
                fieldOf(instruction)?.let { it.definingClass == CHAT_ROW && it.name == "H2" } == true
        }
        check(reads.size == expected) { "ChatRow.${method.name}: expected $expected read of H2, found ${reads.size}" }
        // Back to front, so the earlier indexes stay valid.
        for (read in reads.reversed()) {
            val register = (read.value as OneRegisterInstruction).registerA
            method.addInstructions(read.index + 1, """
                invoke-static {p0, v$register}, $MODERN_FOOTER->chipH2(${VIEW}Z)Z
                move-result v$register
            """.trimIndent())
        }
    }

    // C1: the single read of w5 (after the H2 hook, whose reads come later in the method, so the index is fresh).
    val chipReads = measure.single().instructionList().withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.IGET_BOOLEAN &&
            fieldOf(instruction)?.let { it.definingClass == CHAT_ROW && it.name == "w5" } == true
    }
    check(chipReads.size == 1) { "ChatRow.C1: expected one read of w5, found ${chipReads.size}" }
    val chipRegister = (chipReads.single().value as OneRegisterInstruction).registerA
    measure.single().addInstructions(chipReads.single().index + 1, """
        invoke-static {p0, v$chipRegister}, $MODERN_FOOTER->chipSlot(${VIEW}Z)Z
        move-result v$chipRegister
    """.trimIndent())
    return listOf(measure.single(), layout)
}

private const val REACTION_BAR = "Lff4;"

/**
 * The quick-react heart is `ff4.n`, a field with three writers: the default `true` in the constructor and the
 * `n = z` store at the end of `ff4.j(int, ArrayList)`, which runs on every bind (`ChatRow.setupReaction`); `m26908f`
 * (layout of the control), draw, and the hit tests of `ChatRow` (`D0`, `getReactionRect`) only read it. Both writes
 * pass through the extension, which answers false when a double tap reacts instead, so no row ever has a heart: not before its
 * first bind, and not in the reset path (`ChatRow` clears the chips and calls `f()`), because the flag is already
 * false then. The chip (emoji and count) is a separate part of the control and keeps drawing and its tap.
 * `ff4` holds its `Context` (`m`) but no row, so Modern UI being on is read from the context's pref; the
 * constructor has the context as its parameter, `j` reads the field in the extension.
 *
 * The store in `j` is a branch target (two `if`s skip to it), so it is replaced by the call and re-added behind it.
 */
internal fun hookQuickReact(): List<MutableMethod> {
    val methods = mutableClassDefBy(REACTION_BAR).methods.toList()
    val constructor = methods.single { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT, "Lef4;") }
    val bind = methods.one("j", listOf("I", "Ljava/util/ArrayList;"), "V")

    fun heartStore(method: MutableMethod): Int {
        val stores = method.instructionList().withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.IPUT_BOOLEAN &&
                fieldOf(instruction)?.let { it.definingClass == REACTION_BAR && it.name == "n" } == true
        }
        check(stores.size == 1) { "ff4.${method.name}: expected one store of n, found ${stores.size}" }
        val store = stores.single().value as TwoRegisterInstruction
        check(store.registerA < 16 && store.registerB < 16) { "ff4.${method.name}: registers too high" }
        return stores.single().index
    }

    for ((method, call) in listOf(
        constructor to "quickReact(${CONTEXT}Z)Z",
        bind to "quickReactOf(Ljava/lang/Object;Z)Z",
    )) {
        val index = heartStore(method)
        val store = method.instructionList()[index] as TwoRegisterInstruction
        val owner = store.registerB
        val first = if (method === constructor) "p1" else "v$owner"
        method.replaceInstruction(index, "invoke-static {$first, v${store.registerA}}, $MODERN_FOOTER->$call")
        method.addInstructions(index + 1, """
            move-result v${store.registerA}
            iput-boolean v${store.registerA}, v$owner, $REACTION_BAR->n:Z
        """.trimIndent())
    }

    return listOf(constructor, bind)
}

/**
 * The unread marker (`vm4`) and the self-delete section divider (`ChatRowSectionDivider`): small grey centred
 * text, no side lines. `ChatRow.Y` draws the marker, so it tells the extension whether this pass is modern (it has
 * the row; `vm4` does not). The time separator (`s37`, a pill with the date every 30 minutes) keeps Zalo's pill.
 */
internal fun hookMarkers(row: List<MutableMethod>): List<MutableMethod> {
    val markers = row.one("Y", listOf(CANVAS), "V")
    check(markers.implementation!!.registerCount == 3) { "ChatRow.Y: unexpected register count" }
    markers.prologue(
        """
        iget-boolean v0, p0, $CHAT_ROW->E4:Z
        if-nez v0, :mark
        iget-boolean v0, p0, $CHAT_ROW->F4:Z
        if-nez v0, :mark
        invoke-virtual {p0}, $CHAT_ROW->N0()Z
        move-result v0
        if-eqz v0, :stock
        :mark
        ${chatMode("v0")}
        invoke-static {p0, v0}, $MODERN_FOOTER->markers(${VIEW}I)V
        """,
    )

    // vm4.a(canvas): the text, then two lines. The lines go; v3 is written right after the text.
    val unread = mutableClassDefBy(DI4).methods.toList().one("a", listOf(CANVAS), "V")
    val unreadCode = unread.instructionList()
    val restore = unreadCode.indexOfFirst { methodOf(it)?.let { call -> call.definingClass == CANVAS && call.name == "restore" } == true }
    check(restore > 0 && unreadCode.count { methodOf(it)?.name == "restore" } == 1) { "vm4.a: restore() not found once" }
    check(fieldOf(unreadCode[restore + 1])?.name == "h" && (unreadCode[restore + 1] as OneRegisterInstruction).registerA == 3) {
        "vm4.a: unexpected code after the text"
    }
    unread.insertBefore(restore + 1, """
        invoke-static {}, $MODERN_FOOTER->plainMarkers()Z
        move-result v3
        if-eqz v3, :stock
        return-void
    """)

    // ChatRowSectionDivider.Y: text, two lines, then super.Y. After the text, a modern chat goes straight to super.Y.
    // The instruction after the text (`iget v0, p7`) is also the target of the "no text" branch, and a branch keeps
    // pointing at the instruction it targeted, so that instruction is replaced and re-added after the check.
    val section = mutableClassDefBy(SECTION_DIVIDER).methods.toList().one("Y", listOf(CANVAS), "V")
    val sectionCode = section.instructionList()
    val text = sectionCode.indexOfFirst { methodOf(it)?.let { call -> call.definingClass == CANVAS && call.name == "drawText" } == true }
    check(text > 0 && sectionCode.count { methodOf(it)?.name == "drawText" } == 1) { "ChatRowSectionDivider.Y: drawText not found once" }
    val textLeft = sectionCode[text + 1]
    check(textLeft.opcode == Opcode.IGET && fieldOf(textLeft)?.name == "p7" && (textLeft as OneRegisterInstruction).registerA == 0) {
        "ChatRowSectionDivider.Y: unexpected code after the text"
    }
    section.replaceInstruction(text + 1, "invoke-virtual {p0}, $CHAT_ROW->getDelegate()$DELEGATE")
    section.addInstructionsWithLabels(text + 2, """
        move-result-object v0
        invoke-interface {v0}, $DELEGATE->Y0()I
        move-result v0
        invoke-static {p0, v0}, $MODERN_FOOTER->plainSection(${VIEW}I)Z
        move-result v0
        if-eqz v0, :lines
        invoke-super {p0, p1}, $CHAT_ROW->Y($CANVAS)V
        return-void
        :lines
        iget v0, p0, $SECTION_DIVIDER->p7:I
    """.trimIndent())
    return listOf(markers, unread, section)
}

/**
 * The class implementing `hj4` whose `(ChatRow)V` method handles a tap on a bubble (`p6c.D0`); it holds the
 * "clipboard_copy_bank_account_csc" string of the bank-account message type, next to the `fr4.O` calls.
 */
private object BubbleTapFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(CHAT_ROW),
    filters = listOf(string("clipboard_copy_bank_account_csc")),
    custom = { _, classDef -> classDef.interfaces.contains(DELEGATE) },
)

/**
 * `p6c.D0(ChatRow)`: a tap on a bubble. Plain text (types 0, 3, 4, 19) ends in `fr4.O(fr4, row)`, Zalo's select
 * bubble, after the multi-select and chat-mode checks; the first `fr4.O` call (the inline video row) is not
 * touched. The extension takes the tap (reveal the time, or wait for a second tap that reacts) and the select bubble is
 * skipped; on a stock row it calls `fr4.O` itself once no second tap came. v0 is not read after
 * that call on any path (it only returns), so it holds the answer.
 */
internal fun hookBubbleTap(): List<MutableMethod> {
    check(BubbleTapFingerprint.matchAll(1..1).size == 1) { "p6c.D0 did not match once" }
    val method = BubbleTapFingerprint.method
    check(method.implementation!!.registerCount == 7) { "p6c.D0: unexpected register count" }
    val select = method.callsOf("Lfr4;", "O", listOf("Lfr4;", CHAT_ROW))
    check(select.size == 2) { "p6c.D0: expected two calls of fr4.O, found ${select.size}" }
    val call = method.instructionList()[select.last()]
    check(call.opcode == Opcode.INVOKE_STATIC && method.instructionList()[select.last() + 1].opcode == Opcode.RETURN_VOID) {
        "p6c.D0: the text path no longer ends in fr4.O"
    }
    // Branches of the type switch target the `fr4.O` call itself, so the call is replaced by the extension's call and
    // re-added behind the check (a branch keeps pointing at the instruction it targeted).
    val index = select.last()
    val original = call as FiveRegisterInstruction
    val done = method.getInstruction(index + 1)
    method.replaceInstruction(index, "invoke-static {v${original.registerC}, v${original.registerD}}, $MODERN_FOOTER->onBubbleTap(Ljava/lang/Object;$VIEW)Z")
    method.addInstructionsWithLabels(index + 1, """
        move-result v0
        if-nez v0, :taken
        invoke-static {v${original.registerC}, v${original.registerD}}, Lfr4;->O(Lfr4;$CHAT_ROW)V
    """.trimIndent(), ExternalLabel("taken", done))
    return listOf(method)
}
