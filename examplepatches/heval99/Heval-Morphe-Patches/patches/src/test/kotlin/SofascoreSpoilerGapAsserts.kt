import app.template.patches.sofascore.spoiler.FEATURED_MATCH_VIEW
import app.template.patches.sofascore.spoiler.FEATURED_TEXT_IDS
import app.template.patches.sofascore.spoiler.RESULT_MODELS
import app.template.patches.sofascore.spoiler.SHARED_SCORE_FORMAT
import app.template.patches.sofascore.spoiler.SPOILER_FREE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

private const val GAP_EVENT = "Lcom/sofascore/model/mvvm/model/Event;"
private const val GAP_STANDINGS = "Lapp/template/extension/sofascore/SpoilerStandings;"
private const val GAP_COMPETITIONS = "Lapp/template/extension/sofascore/EventCompetitions;"

/**
 * Spoiler-free mode, steps 17 to 19 and the alerts of a marked competition (2026-12-26). [classes] is the patched app;
 * the stock methods come from [StockMethods].
 */
internal fun assertSofascoreSpoilerGaps(classes: List<ClassDef>) {
    val app = classes.filter { !it.type.startsWith("Lapp/template/") }
    assertFeaturedMatchCard(app)
    assertSharedText(app)
    assertCopiedResults(app)
    assertSpoilerGapHelpers(classes)
}

private fun Instruction.calls(type: String, name: String) = methodRef()?.let { it.definingClass == type && it.name == name } == true

private fun Method.calls(type: String, name: String) = instructions().any { it.calls(type, name) }

/** The code without the class behind is24HourFormat: 24-hour time swaps that call in place, app-wide. */
private fun Method.codeWithoutHourFormat() = code().map { it.replace(Regex("L[^ ]+;->is24HourFormat\\("), "is24HourFormat(") }

/** [patched] is its stock method plus [lines] in front of each stock instruction in [indices]; [takesJumps] as in [assertInserted]. */
private fun assertGapHook(label: String, patched: Method, indices: List<Int>, lines: List<String>, takesJumps: Boolean) {
    val stock = stockOf(patched)
    val expected = stock.codeWithoutHourFormat().flatMapIndexed { i, line -> if (i in indices) lines + line else listOf(line) }
    assertEquals(expected, patched.codeWithoutHourFormat(), "$label: more or less than the expected lines changed")
    val insns = patched.instructions()
    indices.sorted().forEachIndexed { hooks, index ->
        val at = index + hooks * lines.size
        val jumps = branchesTo(stock.instructions(), index).size
        if (!takesJumps) assertEquals(0, jumps, "$label: a stock jump lands on instruction $index")
        assertEquals(jumps, branchesTo(insns, at).size, "$label: jumps to stock instruction $index do not run the hook")
        assertEquals(0, branchesTo(insns, at + lines.size).size, "$label: a jump skips the hook in front of stock instruction $index")
    }
}

/** 17. The one bind of the match card hands the card and its match to maskFeaturedMatch right before every return. */
private fun assertFeaturedMatchCard(app: List<ClassDef>) {
    val label = "match card"
    val card = app.single { it.type == FEATURED_MATCH_VIEW }
    val binds = card.methods.filter { it.calls(GAP_EVENT, "getHomeScore\$default") || it.calls(GAP_EVENT, "getAwayScore\$default") }
    assertEquals(1, binds.size, "$label: methods of the card that read a score")
    val bind = app.theMethod(label) { it.calls(SPOILER_FREE, "maskFeaturedMatch") }
    assertEquals(FEATURED_MATCH_VIEW to binds.single().name, bind.definingClass to bind.name, "$label: the hooked method")

    val stock = stockOf(bind).instructions()
    val returns = stock.indices.filter { stock[it].opcode == Opcode.RETURN_VOID }
    assertTrue(returns.isNotEmpty(), "$label: no return")
    val data = bind.params().first()
    val event = app.single { it.type == data }.fields.single { it.type == GAP_EVENT }.name
    val self = bind.implementation!!.registerCount - 1 - bind.params().size
    assertTrue(bind.params().none { it == "J" || it == "D" }, "$label: wide parameters")
    assertGapHook(
        label, bind, returns,
        listOf(
            "move-object/from16 v0 v${self + 1}",
            "iget-object v1 v0 $data->$event:$GAP_EVENT",
            "move-object/from16 v0 v$self",
            "invoke-static[0, 1] $SPOILER_FREE->maskFeaturedMatch(Ljava/lang/Object;Ljava/lang/Object;)V",
        ),
        takesJumps = true,
    )
}

/** 18. The share button's "notstarted" answer goes through sharesNoScore with the match, in front of the jump past the score. */
private fun assertSharedText(app: List<ClassDef>) {
    val label = "shared text"
    val share = app.theMethod(label) { SHARED_SCORE_FORMAT in it.strings() }
    assertEquals(1, app.flatMap { it.methods }.count { it.calls(SPOILER_FREE, "sharesNoScore") }, "$label: callers of sharesNoScore")

    val stock = stockOf(share).instructions()
    val format = stock.indices.single { stock[it].stringRef() == SHARED_SCORE_FORMAT }
    val asked = (0 until format).last { stock[it].stringRef() == "notstarted" }
    val jump = (asked until format).first { stock[it].opcode == Opcode.IF_NEZ }
    assertTrue(branchTargetOf(stock, jump) > format, "$label: not started does not jump past the score")
    val answer = stock[jump].registerOf()
    val test = (0 until asked).last { stock[it].opcode == Opcode.INSTANCE_OF && stock[it].typeRef() == GAP_EVENT }
    val match = (stock[test] as TwoRegisterInstruction).registerB
    assertGapHook(
        label, share, listOf(jump),
        listOf("invoke-static[$answer, $match] $SPOILER_FREE->sharesNoScore(ZLjava/lang/Object;)Z", "move-result v$answer"),
        takesJumps = false,
    )
}

/**
 * 19. The calendar day's and the Never Miss match's one builder: both display scores and the winner code go through listScore
 * with the match they were read from, right after the last of the three reads. Nobody else makes a Never Miss match from a match.
 */
private fun assertCopiedResults(app: List<ClassDef>) {
    val builders = app.flatMap { it.methods }.filter { it.calls(SPOILER_FREE, "listScore") }
    assertEquals(RESULT_MODELS.size, builders.size, "callers of listScore")
    RESULT_MODELS.forEach { toString ->
        val label = toString.substringBefore('(').plus(" result")
        val model = app.theMethod(label) { it.name == "toString" && toString in it.strings() }.definingClass
        val makers = app.flatMap { it.methods }.filter { m -> m.instructions().any { it.opcode == Opcode.NEW_INSTANCE && it.typeRef() == model } }
        val fromMatch = makers.filter { m -> m.instructions().any { it.methodRef()?.definingClass == GAP_EVENT } }
        assertEquals(1, fromMatch.size, "$label: methods that make the model from a match")
        val builder = fromMatch.single()
        assertTrue(builders.any { it.definingClass == builder.definingClass && it.name == builder.name && it.params() == builder.params() }, "$label: ${builder.definingClass}->${builder.name} is not hooked")

        val stock = stockOf(builder).instructions()
        fun call(name: String) = stock.indices.single { stock[it].calls(GAP_EVENT, name) || stock[it].calls(GAP_EVENT, "$name\$default") }
        fun display(name: String) = (call(name) until stock.size).first { stock[it].methodRef()?.name == "getDisplay" } + 1
        val results = listOf(display("getHomeScore"), display("getAwayScore"), call("getWinnerCode") + 1)
        val match = when (val read = stock[call("getWinnerCode")]) {
            is FiveRegisterInstruction -> read.registerC
            else -> (read as RegisterRangeInstruction).startRegister
        }
        val lines = results.map { stock[it].registerOf() }.flatMap {
            listOf("invoke-static[$match, $it] $SPOILER_FREE->listScore(Ljava/lang/Object;Ljava/lang/Integer;)Ljava/lang/Integer;", "move-result-object v$it")
        }
        assertGapHook(label, builder, listOf(results.max() + 1), lines, takesJumps = false)
    }
}

/** What the unit tests of the extension cannot see: the helpers in the app are wired to the rules they test. */
private fun assertSpoilerGapHelpers(classes: List<ClassDef>) {
    val byType = classes.associateBy { it.type }
    val helper = byType.getValue(SPOILER_FREE)
    fun helper(name: String, vararg params: String) = helper.methods.single { it.name == name && it.params() == params.toList() }
    val any = "Ljava/lang/Object;"
    val text = "Ljava/lang/String;"

    val mask = helper("maskFeaturedMatch", any, any)
    assertTrue("sofascore.spoiler_lists" in mask.strings(), "maskFeaturedMatch does not read its switch")
    assertTrue(mask.calls(SPOILER_FREE, "hidesScore") && mask.calls(SPOILER_FREE, "cardShowsResult"), "maskFeaturedMatch does not ask whether the match is hidden")
    val named = helper.methods.flatMap { it.strings() }.toSet()
    assertEquals(emptyList<String>(), FEATURED_TEXT_IDS.filterNot { it in named }, "SpoilerFree does not name these texts of the match card")

    val listScore = helper("listScore", any, "Ljava/lang/Integer;")
    assertTrue("sofascore.spoiler_lists" in listScore.strings() && listScore.calls(SPOILER_FREE, "hidesScore"), "listScore does not follow its switch and the marks")

    assertTrue(helper("sharesNoScore", "Z", any).calls(SPOILER_FREE, "matchPageHides"), "sharesNoScore does not follow the match page rule")

    // The alerts of a marked competition, and the full-time alert.
    val marks = classes.filter { it.type.startsWith(SPOILER_FREE.removeSuffix(";") + "$") }.flatMap { it.methods }.filter { it.name == "isMatchMarked" && it.implementation != null }
    assertTrue(marks.any { it.calls(SPOILER_FREE, "isInMarkedCompetition") }, "the alert rule does not ask for the competition")
    assertTrue(helper("isInMarkedCompetition", text).let { it.calls(GAP_STANDINGS, "competitionOf") && it.calls(SPOILER_FREE, "isCompetitionMarked") }, "isInMarkedCompetition")
    assertTrue(helper("blocksPush", "Landroid/os/Bundle;").calls(SPOILER_FREE, "noteFinished"), "the full-time alert is not noted")
    assertTrue(helper("noteFinished", text).calls(GAP_STANDINGS, "finished"), "noteFinished does not reach the standings rule")
    val competitions = byType.getValue(GAP_COMPETITIONS)
    assertTrue(competitions.methods.any { it.name == "keep" } && helper.methods.any { it.calls(GAP_STANDINGS, "keepCompetition") }, "marking a competition does not keep its matches")
}
