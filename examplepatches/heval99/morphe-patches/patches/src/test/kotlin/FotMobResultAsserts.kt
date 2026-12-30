import app.template.patches.fotmob.spoiler.AGGREGATE_FORMAT
import app.template.patches.fotmob.spoiler.HIDING_GETTER
import app.template.patches.fotmob.spoiler.SCORE_FORMAT
import app.template.patches.fotmob.spoiler.SPOILER_FREE
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue

// Results told beside the score (2026-12-24, FotMob 246). Each surface is followed twice with [constantFlow]: with
// nothing hidden everything FotMob draws is still in reach, with the score hidden the result is not.

private const val MATCH = "Lcom/fotmob/models/Match;"
private const val PLAYOFF = "Lcom/fotmob/models/playoff/PlayOffMatchups;"

private fun Method.insns(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()
private fun Instruction.readsMatchCount() = opcode == Opcode.IGET && fieldRef()?.let { it.definingClass == MATCH && it.type == "I" } == true
private fun Method.label() = "$definingClass->$name"
private fun Method.like(other: Method) = definingClass == other.definingClass && name == other.name && returnType == other.returnType &&
    parameterTypes.map(CharSequence::toString) == other.parameterTypes.map(CharSequence::toString)

/** With the score hidden: checks answer true, counts and getters 0. Not hidden: the counts are anything. */
private fun Method.follow(hidden: Boolean) = constantFlow { call ->
    when {
        call.definingClass == SPOILER_FREE && call.name.startsWith("hidesScore") -> if (hidden) 1 else 0
        !hidden -> null
        call.definingClass == SPOILER_FREE && call.name in setOf("countInLists", "matchInTeamWidget") -> 0
        call.name.startsWith(HIDING_GETTER) -> 0
        call.definingClass == PLAYOFF && call.returnType == "Lcom/fotmob/models/Team;" -> 0
        else -> null
    }
}

internal fun assertResultsHidden(classes: List<ClassDef>, stock: List<ClassDef>) {
    val now = classes.flatMap { it.methods }
    val before = stock.flatMap { it.methods }
    assertRedCards(now)
    assertFormLines(now, before)
    assertTies(classes, stock)
    assertSearch(classes, stock)
    assertPreviousMatchInWidget(now, before)
}

/** The main row's and the match header's red cards. */
private fun assertRedCards(now: List<Method>) {
    val row = now.single { m -> m.insns().any { it.stringRef() == AGGREGATE_FORMAT } }
    val r = row.insns()
    val counts = r.indices.filter { r[it].readsMatchCount() }
    // 246: goals (read once in every branch that draws them), aggregates, penalties and the red cards of both teams.
    assertEquals(10, counts.size, "${row.label()}: counts read from the Match")
    for (at in counts) {
        val get = r[at] as TwoRegisterInstruction
        assertEquals("countInLists", r[at + 1].methodRef()?.name, "${row.label()}: the count at $at is not passed through")
        assertEquals(listOf(get.registerB, get.registerA), (r[at + 1] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) }, "${row.label()}: arguments at $at")
        assertEquals(get.registerA, (r[at + 2] as OneRegisterInstruction).registerA, "${row.label()}: result at $at")
    }
    fun Instruction.drawsCards() = methodRef()?.parameterTypes?.any { it.toString() == "Ljava/util/ArrayList;" } == true
    assertEquals(2, row.follow(hidden = false).reaches { it.drawsCards() }.size, "${row.label()}: red cards of a match that is not hidden")
    assertEquals(listOf<Int>(), row.follow(hidden = true).reaches { it.drawsCards() }, "${row.label()}: red cards of a hidden match")

    // The header needs no hook of its own: it draws them behind the started check, which the row hook answers.
    val header = now.single { m -> m.definingClass == "Lcom/fotmob/android/feature/match/ui/MatchActivity;" && m.insns().any { it.stringRef() == SCORE_FORMAT } }
    fun Instruction.fillsCards() = opcode == Opcode.INVOKE_STATIC && methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Landroid/view/ViewGroup;", "I")
    assertEquals(4, header.follow(hidden = false).reaches { it.fillsCards() }.size, "${header.label()}: red cards of a match that is not hidden")
    assertEquals(listOf<Int>(), header.follow(hidden = true).reaches { it.fillsCards() }, "${header.label()}: red cards of a hidden match")
}

/** "Last 5 matches" on the team page and the form card of the Facts tab: neutral colour, masked text. */
private fun assertFormLines(now: List<Method>, before: List<Method>) {
    val lines = now.filter { m -> m.insns().any { it.methodRef()?.let { r -> r.definingClass == SPOILER_FREE && r.name == "maskScoreInLists" } == true } }
    assertEquals(2, lines.size, "form lines: ${lines.map { it.label() }}")
    for (line in lines) {
        val r = line.insns()
        val label = line.label()
        assertEquals(before.single { it.like(line) }.insns().size + 6, r.size, "$label: two counts and the text")
        assertEquals(2, r.count { it.methodRef()?.name == "countInLists" }, "$label: counts")
        val mask = r.indices.single { r[it].methodRef()?.name == "maskScoreInLists" }
        val text = (r[mask] as FiveRegisterInstruction).registerC
        assertEquals("format", r[mask - 2].methodRef()?.name, "$label: the masked text is the score")
        assertTrue(listOf(mask - 1, mask + 1).all { r[it].opcode == Opcode.MOVE_RESULT_OBJECT && (r[it] as OneRegisterInstruction).registerA == text }, "$label: the text in v$text")
        assertTrue(r[mask + 2].methodRef()?.name == "setText" && (r[mask + 2] as FiveRegisterInstruction).registerD == text, "$label: setText shows v$text")
        // Won, drawn, lost: theme attributes (0x7f04....) on the team page, the MatchResult constants on the Facts tab.
        fun Instruction.isColour() = opcode == Opcode.CONST && (this as NarrowLiteralInstruction).narrowLiteral ushr 16 == 0x7f04 ||
            opcode == Opcode.SGET_OBJECT && fieldRef()?.let { it.definingClass == it.type && it.type.endsWith("/MatchResult;") } == true
        assertEquals(3, line.follow(hidden = false).reaches { it.isColour() }.size, "$label: won, drawn and lost of a match that is not hidden")
        assertEquals(1, line.follow(hidden = true).reaches { it.isColour() }.size, "$label: colours of a hidden match")
    }
}

/** The knockout brackets: every read of the tie's result goes through a getter that a hidden tie answers with nothing. */
private fun assertTies(classes: List<ClassDef>, stock: List<ClassDef>) {
    val tie = classes.single { it.type == PLAYOFF }
    val getters = tie.methods.filter { it.name.startsWith(HIDING_GETTER) }
    assertEquals(mapOf("Z" to 5, "Ljava/lang/Integer;" to 4), getters.groupingBy { it.returnType }.eachCount(), "getters of the tie")
    val counts = classes.single { it.type == MATCH }.methods.filter { it.name.startsWith(HIDING_GETTER) }
    assertTrue(counts.isNotEmpty() && counts.all { it.returnType == "I" }, "getters of the match: ${counts.map { it.name }}")
    for (getter in getters + counts) {
        val g = getter.insns()
        val label = getter.label()
        assertEquals(if (getter.definingClass == PLAYOFF) "hidesBracketScore" else "hidesScoreInLists", g[0].methodRef()?.name, "$label: check")
        assertEquals(getter.name.removePrefix(HIDING_GETTER), g.single { it.fieldRef() != null }.fieldRef()!!.name, "$label: field")
        fun reads(hidden: Int) = getter.constantFlow { if (it.definingClass == SPOILER_FREE) hidden else null }.reaches { it.fieldRef() != null }.size
        assertEquals(listOf(0, 1), listOf(reads(1), reads(0)), "$label: reads of a hidden and of a shown tie")
    }

    // The model never held who won in a field that anyone else still reads, except to tell whether something changed.
    val hidden = getters.map { it.name.removePrefix(HIDING_GETTER) }.toSet()
    fun Instruction.readsResult() = opcode.name.startsWith("iget") && fieldRef()?.let { it.definingClass == PLAYOFF && it.name in hidden } == true
    val left = classes.filter { it.type != PLAYOFF }.flatMap { it.methods }.filter { m -> m.insns().any { it.readsResult() } }
    assertEquals(1, left.size, "methods that still read the result: ${left.map { it.label() }}")
    assertEquals("Ljava/util/List;", left.single().returnType, "${left.single().label()}: not the list that tells Compose what changed")

    val drawn = classes.filter { it.type != PLAYOFF }.flatMap { it.methods }.filter { m -> m.insns().any { it.methodRef()?.definingClass == PLAYOFF && it.methodRef()!!.name.startsWith(HIDING_GETTER) } }
    assertEquals(7, drawn.size, "methods that draw a tie's result: ${drawn.map { it.label() }}")
    for (method in drawn) {
        val old = stock.single { it.type == method.definingClass }.methods.single { it.like(method) }.insns()
        val r = method.insns()
        val calls = r.filter { it.methodRef()?.let { c -> c.definingClass == PLAYOFF && c.name.startsWith(HIDING_GETTER) } == true }
        val reads = old.filter { it.readsResult() }
        assertEquals(reads.map { it.fieldRef()!!.name to (it as TwoRegisterInstruction).registerB },
            calls.map { it.methodRef()!!.name.removePrefix(HIDING_GETTER) to (it as RegisterRangeInstruction).startRegister }, "${method.label()}: getters for the stock reads")
    }

    // Beside the masked score boxes, no Compose node reaches a leg's own goals or penalties while the tie is hidden.
    for (method in drawn.filter { m -> m.insns().any { it.methodRef()?.let { c -> c.definingClass == MATCH && c.name.startsWith(HIDING_GETTER) } == true } }) {
        assertTrue(method.insns().none { it.readsMatchCount() }, "${method.label()}: reads a leg's counts itself")
    }

    // The champion and the crest between the last rounds.
    val winner = tie.methods.single { it.returnType == "Lcom/fotmob/models/Team;" && it.parameterTypes.isEmpty() }
    fun teams(hides: Int) = winner.constantFlow { if (it.name == "hidesBracketScore") hides else null }.reaches { it.opcode == Opcode.NEW_INSTANCE }.size
    assertEquals(listOf(0, 2), listOf(teams(1), teams(0)), "${winner.label()}: winning team of a hidden and of a shown tie")
}

private fun assertSearch(classes: List<ClassDef>, stock: List<ClassDef>) {
    fun item(all: List<ClassDef>) = all.single { c -> c.methods.any { m -> m.name == "toString" && m.insns().any { it.stringRef() == "MatchSuggestionItem(id=" } } }
    fun constructor(all: List<ClassDef>) = item(all).methods.single { it.name == "<init>" && !AccessFlags.SYNTHETIC.isSet(it.accessFlags) }.insns()
    val r = constructor(classes)
    assertEquals(constructor(stock).size + 4, r.size, "search suggestion: two scores")
    val scores = r.filter { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()!!.type == "Ljava/lang/Integer;" }.map { (it as TwoRegisterInstruction).registerA }
    assertEquals(2, scores.size, "search suggestion: score fields")
    val arguments = listOf(0, 2).map { at ->
        assertEquals("scoreInSearch", r[at].methodRef()?.name, "search suggestion: call at $at")
        val call = r[at] as FiveRegisterInstruction
        assertEquals(call.registerC, (r[at + 1] as OneRegisterInstruction).registerA, "search suggestion: result at $at")
        listOf(call.registerC, call.registerD, call.registerE, call.registerF)
    }
    assertEquals(scores, arguments.map { it[0] }, "search suggestion: the scores")
    // Nothing writes the two registers between the calls and the fields, so what the calls answer is what is kept.
    val kept = r.indices.last { r[it].opcode == Opcode.IPUT_OBJECT && r[it].fieldRef()!!.type == "Ljava/lang/Integer;" }
    assertTrue((4 until kept).none { r[it].opcode.setsRegister() && (r[it] as? OneRegisterInstruction)?.registerA in scores }, "search suggestion: a score is overwritten")
    assertEquals(arguments[0].drop(1), arguments[1].drop(1), "search suggestion: the same match for both")
    assertEquals(4, arguments[0].toSet().size, "search suggestion: id, league and status are different values")
}

/** The large team widget: the previous match with its result word and colour. */
private fun assertPreviousMatchInWidget(now: List<Method>, before: List<Method>) {
    val widget = now.single { m -> m.insns().any { it.methodRef()?.let { r -> r.definingClass == SPOILER_FREE && r.name == "matchInTeamWidget" } == true } }
    assertEquals(before.single { it.like(widget) }.insns().size + 4, widget.insns().size, "${widget.label()}: one pass-through with its way out")
    val scores = { hidden: Boolean -> widget.follow(hidden).reaches { it.readsMatchCount() }.size }
    assertNotEquals(0, scores(false), "${widget.label()}: no score of a previous match that is not hidden")
    assertEquals(0, scores(true), "${widget.label()}: the score of a hidden previous match")
}
