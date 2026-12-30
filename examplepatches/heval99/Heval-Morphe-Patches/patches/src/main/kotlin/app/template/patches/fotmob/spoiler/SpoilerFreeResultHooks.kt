package app.template.patches.fotmob.spoiler

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.fotmob.models.key
import app.template.patches.fotmob.models.modelSource
import app.template.patches.fotmob.models.toStringField
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// Results that were told beside the score rows (2026-12-24, 246; all of it was the same on 245). No new
// switch: the rows, brackets and search answer to "Hide scores in match lists", the widget to its own.
// Every site is found and checked before the first edit (the returned closures edit).

private const val MATCH = "Lcom/fotmob/models/Match;"
private const val TEAM = "Lcom/fotmob/models/Team;"
private const val PLAYOFF = "Lcom/fotmob/models/playoff/PlayOffMatchups;"
private const val INTEGER = "Ljava/lang/Integer;"

/** The getters this patch adds to PlayOffMatchups and Match, by the name of the field they read. */
internal const val HIDING_GETTER = "heval_shown_"

private fun Instruction.readsMatchInt() = opcode == Opcode.IGET && fieldRef()?.let { it.definingClass == MATCH && it.type == "I" } == true

private fun Method.sameMethod(other: Method) = name == other.name && returnType == other.returnType &&
    parameterTypes.map(CharSequence::toString) == other.parameterTypes.map(CharSequence::toString)

/**
 * The form lines: "Last 5 matches" on the team page (246: zoe.o) and the team form card of the match page's
 * Facts tab (246: bpe.w). They format the score of finished matches without asking Match anything, so the
 * started check of the other rows is not there. The two scores become 0 while hidden, which is FotMob's
 * neutral colour, and the text becomes "? - ?".
 */
internal fun BytecodePatchContext.formLineHooks(models: SpoilerModels): () -> Unit {
    val started = startedCheck(models)
    class Line(val type: String, val method: Method, val reads: List<Int>, val move: Int, val text: Int, val match: Int)
    val lines = mutableListOf<Line>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val insns = method.implementation?.instructions?.toList() ?: return@forEach
            if (insns.none { it.stringRef() == SCORE_FORMAT } || insns.any { it.methodRef()?.let { r -> r.definingClass == MATCH && r.name == started.name } == true }) return@forEach
            val reads = insns.indices.filter { insns[it].readsMatchInt() }
            if (reads.isEmpty()) return@forEach
            val where = "${classDef.type}->${method.name}"
            val format = insns.indices.singleOrNull { insns[it].methodRef()?.let { r -> r.definingClass == "Ljava/lang/String;" && r.name == "format" } == true }
                ?: throw PatchException("$where: not one String.format in the form line")
            val match = reads.map { (insns[it] as TwoRegisterInstruction).registerB }.distinct().singleOrNull()
            if (reads.size != 2 || match == null) throw PatchException("$where: ${reads.size} Match counts from v$match, expected home and away of one match")
            val move = insns[format + 1]
            if (move.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("$where: the form line's text is not kept")
            if ((reads.first()..format + 1).any { insns[it].writesRegister(match) }) throw PatchException("$where: the match register v$match is overwritten before the text")
            lines += Line(classDef.type, method, reads, format + 1, (move as OneRegisterInstruction).registerA, match)
        }
    }
    if (lines.size != 2) throw PatchException("${lines.size} form lines (${lines.map { it.type }}), expected two (team page, Facts tab)")
    return {
        for (line in lines) {
            val method = mutableClassDefBy(line.type).methods.single { it.sameMethod(line.method) }
            method.passThroughAt(line.move, line.text, line.match, "maskScoreInLists(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;")
            line.reads.asReversed().forEach { method.hideCountAt(it) }
        }
    }
}

/**
 * Adds `static <type> heval_shown_<field>(owner)` to [owner]: the field, or 0/false/null while [hidden] (smali that
 * leaves a boolean in v0 for the owner in p0) is true. A getter, because R8 often reads a field into the register that
 * held its object, and because a high register then needs no copy.
 */
private fun BytecodePatchContext.addHidingGetter(owner: String, field: String, type: String, hidden: String) {
    val getter = ImmutableMethod(
        owner, HIDING_GETTER + field, listOf(ImmutableMethodParameter(owner, null, null)), type,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
        null, null, MutableMethodImplementation(2),
    ).toMutable()
    val (get, ret) = when (type) {
        "Z" -> "iget-boolean" to "return"
        "I" -> "iget" to "return"
        else -> "iget-object" to "return-object"
    }
    getter.addInstructionsWithLabelsChecked(
        0,
        """
            invoke-static { p0 }, $SPOILER_FREE->$hidden(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :shown
            const/4 v0, 0x0
            $ret v0
            :shown
            $get v0, p0, $owner->$field:$type
            $ret v0
        """,
    )
    mutableClassDefBy(owner).methods.add(getter)
}

/** The field read at [read] becomes a call of its hiding getter, into the same register. */
private fun MutableMethod.readThroughGetter(read: Int) {
    val get = instructions.toList()[read] as TwoRegisterInstruction
    val field = (get as Instruction).fieldRef()!!
    val move = if (field.type.startsWith("L")) "move-result-object" else "move-result"
    addInstructionsAtControlFlowLabelChecked(
        read,
        """
            invoke-static/range { v${get.registerB} .. v${get.registerB} }, ${field.definingClass}->$HIDING_GETTER${field.name}(${field.definingClass})${field.type}
            $move v${get.registerA}
        """,
    )
    removeInstruction(read + 2)
}

/**
 * Who won a knockout tie. PlayOffMatchups computes it once, in its constructor: whether there is a winner, whether it
 * is the home or the away team (the loser's name is struck through, the winner's is bold), whether a leg has started
 * and the aggregate; one method builds the winning team (the champion, the crest between the last rounds). The two
 * brackets draw from those. While any leg is hidden they read as not decided and not played, together, because
 * without only the winner FotMob would show the legs' scores instead. "In progress" stays: it holds no result.
 *
 * Read when it is drawn, not when the tie is built, so after un-marking a match everything is back once the screen is
 * built again. Not touched: the
 * model itself, the code that copies a tie and the list of values that only tells Compose whether something changed.
 */
internal fun BytecodePatchContext.tieResultHooks(models: SpoilerModels): () -> Unit {
    val started = startedCheck(models)
    val tie = classDefBy(PLAYOFF)
    val constructors = tie.methods.filter { it.name == "<init>" && !AccessFlags.SYNTHETIC.isSet(it.accessFlags) }
    val constructor = constructors.maxByOrNull { it.implementation?.instructions?.count { i -> i.opcode == Opcode.IPUT_BOOLEAN } ?: 0 }
        ?: throw PatchException("$PLAYOFF has no constructor")
    val built = constructor.implementation!!.instructions.toList()
    val firstParameter = constructor.implementation!!.registerCount - constructor.parameterTypes.sumOf { if (it.toString() in setOf("J", "D")) 2 else 1 }
    // A boolean the constructor works out (not a parameter), by the last question it asked a leg before that.
    val computed = built.indices.filter { built[it].opcode == Opcode.IPUT_BOOLEAN && (built[it] as TwoRegisterInstruction).registerA.let { r ->
        r < firstParameter || (0 until it).any { i -> built[i].writesRegister(r) }
    } }.associate { put ->
        built[put].fieldRef()!!.name to (put downTo 0).firstNotNullOfOrNull { i -> built[i].methodRef()?.takeIf { it.definingClass == MATCH && it.returnType == "Z" }?.name }
    }
    val winner = computed.filterValues { it == null }.keys
    val legsStarted = computed.filterValues { it == started.name }.keys
    if (computed.size != 6 || winner.size != 3 || legsStarted.size != 2) {
        throw PatchException("$PLAYOFF: worked-out booleans $computed, expected three about the winner, two about started legs and one about a leg in progress")
    }
    val aggregates = tie.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == INTEGER }.map { it.name }.toSet()
    if (aggregates.size != 4) throw PatchException("$PLAYOFF: ${aggregates.size} Integer fields, expected the aggregate twice, as given and as shown")
    val hiddenFields = winner + legsStarted + aggregates
    val winningTeam = tie.methods.singleOrNull { it.returnType == TEAM && it.parameterTypes.isEmpty() }
        ?: throw PatchException("$PLAYOFF: no single method that builds the winning team")

    fun Instruction.readsResult() = opcode.key().startsWith("IGET") && fieldRef()?.let { it.definingClass == PLAYOFF && it.name in hiddenFields } == true
    val readers = mutableListOf<Pair<String, Method>>()
    val matchCounts = mutableSetOf<String>()
    val leftAlone = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type == PLAYOFF) return@classDefForEach
        classDef.methods.forEach { method ->
            val insns = method.implementation?.instructions?.toList() ?: return@forEach
            val copies = insns.any { it.methodRef()?.let { r -> r.definingClass == PLAYOFF && (r.name == "<init>" || r.returnType == PLAYOFF) } == true }
            if (copies || method.returnType == "Ljava/util/List;") {
                if (insns.any { it.readsResult() }) leftAlone += classDef.type + method.name
                return@forEach
            }
            val takesTie = method.parameterTypes.any { it.toString() == PLAYOFF } || insns.any { it.readsResult() }
            val counts = insns.filter { it.readsMatchInt() }.map { it.fieldRef()!!.name }
            if (insns.any { it.readsResult() } || takesTie && counts.isNotEmpty()) {
                readers += classDef.type to method
                matchCounts += counts
            }
        }
    }
    // 246: the league page's node (PlayOffBracketsMatchView.c), ib1.n, the Compose nodes fk1.a, c and e with their score
    // builder fk1.i, and the final's card z35.a with its lambda x35.
    if (readers.size != 8) throw PatchException("${readers.size} methods draw a knockout tie: ${readers.map { it.first + it.second.name }}")

    // 246: rm8.g, the values Compose compares.
    if (leftAlone.size != 1) throw PatchException("${leftAlone.size} methods copy or list a tie's result, expected one: $leftAlone")

    return {
        hiddenFields.forEach { name -> addHidingGetter(PLAYOFF, name, tie.fields.single { it.name == name }.type.toString(), "hidesBracketScore") }
        matchCounts.forEach { addHidingGetter(MATCH, it, "I", "hidesScoreInLists") }
        for ((type, found) in readers) {
            val method = mutableClassDefBy(type).methods.single { it.sameMethod(found) }
            val insns = method.instructions.toList()
            for (site in insns.indices.reversed()) {
                if (insns[site].readsResult() || insns[site].readsMatchInt()) method.readThroughGetter(site)
            }
        }
        val team = mutableClassDefBy(PLAYOFF).methods.single { it.sameMethod(winningTeam) }
        team.addInstructionsWithLabelsChecked(
            0,
            """
                invoke-static/range { p0 .. p0 }, $SPOILER_FREE->hidesBracketScore(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :spoiler_stock
                const/4 v0, 0x0
                return-object v0
            """,
            ExternalLabel("spoiler_stock", team.instructions.first()),
        )
    }
}

/**
 * The matches among the search suggestions (246: wr8, "MatchSuggestionItem(id="). The row draws a score only when the
 * item has both, so a hidden match gets none when the item is built; the next search builds a new one.
 */
internal fun BytecodePatchContext.searchHook(): () -> Unit {
    val item = dataClass("MatchSuggestionItem(id=")
    val source = modelSource()
    val constructor = item.methods.singleOrNull { it.name == "<init>" && !AccessFlags.SYNTHETIC.isSet(it.accessFlags) }
        ?: throw PatchException("${item.type}: no single constructor")
    val insns = constructor.implementation!!.instructions.toList()
    val self = constructor.implementation!!.registerCount - 1 - constructor.parameterTypes.sumOf { if (it.toString() in setOf("J", "D")) 2 else 1 }
    fun parameter(field: String, type: String): Int {
        val put = insns.singleOrNull { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.let { f -> f.definingClass == item.type && f.name == field && f.type == type } == true }
            ?: throw PatchException("${item.type}: $field is not set once from the constructor")
        return (put as TwoRegisterInstruction).registerA.also {
            if (it <= self || it > 15) throw PatchException("${item.type}: $field comes from v$it, not from a parameter that fits")
        }
    }
    val id = parameter(toStringField(item, "MatchSuggestionItem(id=", source).name, "Ljava/lang/String;")
    val league = parameter(toStringField(item, ", leagueId=", source).name, "Ljava/lang/String;")
    val status = parameter(toStringField(item, ", matchStatus=", source).name, MATCH_STATUS)
    val scores = listOf(", homeTeamScore=", ", awayTeamScore=").map { parameter(toStringField(item, it, source).name, INTEGER) }
    return {
        val method = mutableClassDefBy(item.type).methods.single { it.sameMethod(constructor) }
        method.addInstructionsChecked(
            0,
            scores.joinToString("\n") {
                """
                    invoke-static { v$it, v$id, v$league, v$status }, $SPOILER_FREE->scoreInSearch(${INTEGER}Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)$INTEGER
                    move-result-object v$it
                """
            },
        )
    }
}

/**
 * The large team widget's previous match ("3 - 1" and won, drawn or lost; 246: sue.s): the match is dropped while
 * its score is hidden, and the widget takes its own path for a team without a previous match. The match comes from
 * TeamInfo itself or, when that has none, from a search in its list; both ways meet at the first read of the score,
 * so the hook stands there and every jump to that read goes through it.
 */
internal fun BytecodePatchContext.previousMatchInWidgetHook(): () -> Unit {
    class Site(val type: String, val method: Method, val none: Int, val scores: Int, val match: Int)
    val sites = mutableListOf<Site>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val insns = method.implementation?.instructions?.toList() ?: return@forEach
            if (insns.none { it.fieldRef()?.definingClass == "Lcom/fotmob/models/TeamInfo;" } || insns.none { it.stringRef() == " - " }) return@forEach
            // The cast, the test for null that jumps to both scores, and between them the way out without a match.
            for (at in insns.indices) {
                val cast = insns[at]
                if (cast.opcode != Opcode.CHECK_CAST || (cast as ReferenceInstruction).reference.toString() != MATCH) continue
                val match = (cast as OneRegisterInstruction).registerA
                val test = insns.getOrNull(at + 1)
                if (test?.opcode != Opcode.IF_NEZ || (test as OneRegisterInstruction).registerA != match) continue
                fun readsScore(i: Int) = insns.getOrNull(i)?.let { it.readsMatchInt() && (it as TwoRegisterInstruction).registerB == match } == true
                val scores = (at + 2 until minOf(at + 10, insns.size)).firstOrNull { readsScore(it) && readsScore(it + 1) } ?: continue
                val jump = insns.subList(at + 1, scores).sumOf { it.codeUnits }
                if ((test as OffsetInstruction).codeOffset == jump) sites += Site(classDef.type, method, at + 2, scores, match)
            }
        }
    }
    val site = sites.singleOrNull() ?: throw PatchException("${sites.size} team widgets with a previous match (${sites.map { it.type }}), expected one")
    if (site.match > 15) throw PatchException("${site.type}->${site.method.name}: the previous match is in v${site.match}")
    return {
        val method = mutableClassDefBy(site.type).methods.single { it.sameMethod(site.method) }
        method.addInstructionsAtControlFlowLabelChecked(
            site.scores,
            """
                invoke-static { v${site.match} }, $SPOILER_FREE->matchInTeamWidget(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v${site.match}
                check-cast v${site.match}, $MATCH
                if-eqz v${site.match}, :no_previous_match
            """,
            ExternalLabel("no_previous_match", method.instructions.toList()[site.none]),
        )
    }
}
