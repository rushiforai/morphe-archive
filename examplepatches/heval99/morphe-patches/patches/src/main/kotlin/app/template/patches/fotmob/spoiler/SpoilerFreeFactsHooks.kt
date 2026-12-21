package app.template.patches.fotmob.spoiler

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.template.patches.shared.findFreeRegisterChecked
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.fotmob.models.Text
import app.template.patches.fotmob.models.key
import app.template.patches.fotmob.models.modelSource
import app.template.patches.fotmob.models.toStringEmitted
import app.template.patches.fotmob.models.toStringField
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderSwitchElement
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// Batch C-II (2026-12-01, 243): the Facts tab, the team widget and the league bracket. Each hook is
// planned and checked before the first edit (the returned closure edits), reads every register from the
// stock code and fails the patch when the shape differs. Nothing here adds a switch: the Facts tab
// answers to "Hide scores on the match page", the widget to "Hide scores in the widget" and the
// bracket to "Hide scores in match lists".

private const val MATCH_TYPE = "Lcom/fotmob/models/Match;"
private const val PLAYOFF = "Lcom/fotmob/models/playoff/PlayOffMatchups;"
private const val OBJECT_PAIR = "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"

private fun FieldReference.same(other: FieldReference) = definingClass == other.definingClass && name == other.name

/** The one class whose toString starts with [start] (R8 keeps those texts). */
internal fun BytecodePatchContext.dataClass(start: String): ClassDef {
    val types = toStringStartingWith(start).matchAllOrNull().orEmpty().map { it.method.definingClass }.distinct()
    val type = types.singleOrNull() ?: throw PatchException("${types.size} classes have a toString starting with \"$start\", expected one")
    return classDefBy(type)
}

internal fun Instruction.jumpTargets(): List<Int> = when (this) {
    is BuilderOffsetInstruction ->
        if (opcode == Opcode.PACKED_SWITCH || opcode == Opcode.SPARSE_SWITCH) emptyList() else listOf(target.location.index)
    is SwitchPayload -> switchElements.mapNotNull { (it as? BuilderSwitchElement)?.target?.location?.index }
    else -> emptyList()
}

/**
 * The straight-line region [from]..[to] of [code] is entered only at [from]: no jump from outside lands
 * in from+1..to, and no jump inside goes back to it. So a register read at [from] still holds that value
 * at every instruction of the region that nothing writes it in.
 */
internal fun requireEnteredOnlyAtStart(code: List<BuilderInstruction>, from: Int, to: Int, where: String) {
    for ((index, insn) in code.withIndex()) {
        for (target in insn.jumpTargets()) {
            val inside = index in from..to
            if (!inside && target in from + 1..to) {
                throw PatchException("$where: the jump at $index lands inside $from..$to ($target), the read may be skipped")
            }
            if (inside && target in from..index) {
                throw PatchException("$where: the jump at $index goes back to $target inside $from..$to")
            }
        }
    }
}

private fun Instruction.invokeArguments(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

/** After the object read at [read], `vValue = SpoilerFree.<helper>(vValue, vMatch)`, cast back to [type]. */
private fun MutableMethod.passThroughAfter(read: Int, value: Int, match: Int, helper: String, type: String) {
    requireNoBranchTargetAt(read + 1, "Facts pass-through")
    addInstructionsChecked(
        read + 1,
        """
            invoke-static { v$value, v$match }, $SPOILER_FREE->$helper$OBJECT_PAIR
            move-result-object v$value
            check-cast v$value, $type
        """,
    )
}

/**
 * The match page's Facts tab (243: aa8.invokeSuspend, [MatchFactsBuilderFingerprint]) for a match that
 * has started while its score is hidden. The builder gets the cards as a [MatchCards] holder (p88), the
 * odds items (r98), the one-time cards (s98) and a list (the betting insight cards). Two things are
 * changed, both behind SpoilerFree's check on the Match register the builder itself loads from the holder:
 *  - Match's started check answers false, so the builder takes its pre-match path: that path leaves out
 *    the events and penalties cards (the goal lines with the running score), the top stats, the top
 *    rated players and the player of the match, none of which exist before kickoff;
 *  - the cards that exist before the branch and tell how the match went are skipped: the official
 *    highlight clips, the stories, the review article and the odds item (null, the builder null-checks
 *    them), and the related news and the betting insight list (empty lists).
 * The fields come from the data classes' toString labels, not from letters.
 */
internal fun BytecodePatchContext.factsHooks(models: SpoilerModels): () -> Unit {
    val builder = MatchFactsBuilderFingerprint.method
    val where = "${builder.definingClass}->${builder.name}"
    val source = modelSource()
    val cards = dataClass("MatchCards(match=")
    val odds = dataClass("OddsAdapterItems(matchOdds=")
    val oneTime = dataClass("OneTimeDownloadCards(matchTvCard=")
    val matchField = toStringField(cards, "MatchCards(match=", source)
    if (matchField.type != MATCH_TYPE) throw PatchException("$where: ${cards.type}'s match field is ${matchField.type}")
    val started = startedCheck(models)

    val insns = builder.instructions.toList()
    val log = insns.indexOfFirst { it.stringRef()?.startsWith(FACTS_LOG) == true }
    if (log < 0) throw PatchException("$where: no \"$FACTS_LOG\" log line")
    val matchRead = insns.indices.lastOrNull { it < log && insns[it].opcode == Opcode.IGET_OBJECT && insns[it].fieldRef()?.same(matchField) == true }
        ?: throw PatchException("$where: no read of ${cards.type}'s match before the log line")
    val matchGet = insns[matchRead] as TwoRegisterInstruction
    val match = matchGet.registerA
    if (match == matchGet.registerB) throw PatchException("$where: the Match read overwrites the holder register")
    val nullCheck = insns.getOrNull(matchRead + 1)
    if (nullCheck?.opcode != Opcode.IF_EQZ || (nullCheck as OneRegisterInstruction).registerA != match) {
        throw PatchException("$where: the Match read is not followed by its null check")
    }

    class Site(val insertAt: Int, val apply: MutableMethod.() -> Unit)
    val sites = mutableListOf<Site>()
    var last = matchRead + 2

    fun card(field: FieldReference, helper: String) {
        val found = insns.indices.filter { insns[it].opcode == Opcode.IGET_OBJECT && insns[it].fieldRef()?.same(field) == true }
        val read = found.singleOrNull() ?: throw PatchException("$where: ${found.size} reads of ${field.definingClass}->${field.name}, expected one")
        val get = insns[read] as TwoRegisterInstruction
        if (read <= matchRead) throw PatchException("$where: ${field.name} is read before the Match")
        if (get.registerA == match) throw PatchException("$where: the read of ${field.name} overwrites the Match register")
        if ((matchRead + 1 until read).any { insns[it].writesRegister(match) }) {
            throw PatchException("$where: the Match register v$match is overwritten before the read of ${field.name}")
        }
        last = maxOf(last, read + 1)
        sites += Site(read + 1) { passThroughAfter(read, get.registerA, match, helper, field.type) }
    }
    card(toStringField(cards, ", officialHighlightsCard=", source), "factsCard")
    card(toStringField(cards, ", storiesCard=", source), "factsCard")
    card(toStringField(cards, ", reviewArticleCard=", source), "factsCard")
    card(toStringField(odds, ", oddsItem=", source), "factsCard")
    card(toStringField(oneTime, ", relatedNewsCard=", source), "factsList")

    // The betting insight list: loaded from the continuation before the holder is, so it goes through
    // after the holder's null check, where the Match register is set.
    val listCasts = insns.indices.filter { i ->
        i in 1 until matchRead && insns[i].opcode == Opcode.CHECK_CAST &&
            ((insns[i] as ReferenceInstruction).reference as TypeReference).type == "Ljava/util/List;" &&
            insns[i - 1].opcode == Opcode.IGET_OBJECT && insns[i - 1].fieldRef()?.definingClass == builder.definingClass &&
            (insns[i - 1] as TwoRegisterInstruction).registerA == (insns[i] as OneRegisterInstruction).registerA
    }
    val firstCast = listCasts.singleOrNull() ?: throw PatchException("$where: ${listCasts.size} List casts of the continuation's inputs, expected one (the betting insights)")
    val list = (insns[firstCast] as OneRegisterInstruction).registerA
    // R8 repeats the cast on the same register (the generic cast of the unchecked input): skip those.
    var listCast = firstCast
    while (insns[listCast + 1].opcode == Opcode.CHECK_CAST && (insns[listCast + 1] as OneRegisterInstruction).registerA == list) listCast++
    if (list == match || (listCast + 1..matchRead + 1).any { insns[it].writesRegister(list) }) {
        throw PatchException("$where: the list register v$list is overwritten before the Match is read")
    }
    sites += Site(matchRead + 2) {
        requireNoBranchTargetAt(matchRead + 2, "Facts betting list")
        addInstructionsChecked(
            matchRead + 2,
            """
                invoke-static { v$list, v$match }, $SPOILER_FREE->factsList$OBJECT_PAIR
                move-result-object v$list
                check-cast v$list, Ljava/util/List;
            """,
        )
    }

    // The started check: exactly one in the builder, after the Match read.
    val startedCalls = insns.indices.filter { i ->
        insns[i].opcode == Opcode.INVOKE_VIRTUAL && insns[i].methodRef()?.let {
            it.definingClass == MATCH_TYPE && it.name == started.name && it.returnType == "Z" && it.parameterTypes.isEmpty()
        } == true
    }
    val startedCall = startedCalls.singleOrNull() ?: throw PatchException("$where: ${startedCalls.size} started checks, expected one")
    if (startedCall <= matchRead || (insns[startedCall] as FiveRegisterInstruction).registerC != match) {
        throw PatchException("$where: the started check is not on the Match register v$match")
    }
    last = maxOf(last, startedCall + 2)
    sites += Site(startedCall + 2) { hideFlagAt(startedCall, insns, "hidesFacts") }

    val code = builder.implementation!!.instructions
    // From the first cast of the list input, so the list register's region is covered too.
    requireEnteredOnlyAtStart(code, minOf(firstCast, matchRead), last, where)

    return { sites.sortedByDescending { it.insertAt }.forEach { it.apply(builder) } }
}

/**
 * The team home-screen widget's ongoing match model (243: z9e.m builds ty9, found by its toString text
 * "OngoingMatchUiModel(matchId=", whose labels give the order matchId, homeTeamScore, awayTeamScore).
 * Its one constructor call is fed the two scores as `String.valueOf(Match int field)` results; each goes
 * through `SpoilerFree.maskScoreInTeamWidget(text, match)` right after its move-result. Registers: the
 * score string's own register and the register the int was read from.
 */
internal fun BytecodePatchContext.teamWidgetHooks(): () -> Unit {
    val source = modelSource()
    val model = dataClass("OngoingMatchUiModel(matchId=")
    val labels = toStringEmitted(model, source).filterIsInstance<Text>().map { it.value }
    val first = labels.indexOf("OngoingMatchUiModel(matchId=")
    if (first < 0 || labels.getOrNull(first + 1) != ", homeTeamScore=" || labels.getOrNull(first + 2) != ", awayTeamScore=") {
        throw PatchException("${model.type}: toString does not list matchId, homeTeamScore, awayTeamScore in order: $labels")
    }
    // The full constructor (the data class has a synthetic one with default-argument parameters too).
    val ctors = model.methods.filter { m ->
        m.name == "<init>" && !AccessFlags.SYNTHETIC.isSet(m.accessFlags) &&
            m.parameterTypes.take(3).all { it == "Ljava/lang/String;" } && m.parameterTypes.size > 3
    }
    val ctor = ctors.singleOrNull() ?: throw PatchException("${model.type}: ${ctors.size} full constructors (${model.methods.filter { it.name == "<init>" }.map { it.parameterTypes }}), expected one")
    val ctorTypes = ctor.parameterTypes.map(CharSequence::toString)

    fun Instruction.callsCtor() = opcode.key().startsWith("INVOKE_DIRECT") &&
        methodRef()?.let { it.definingClass == model.type && it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == ctorTypes } == true

    val found = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { m ->
            if (m.implementation?.instructions?.any { it.callsCtor() } == true) found += classDef.type to m
        }
    }
    val (type, method) = found.singleOrNull() ?: throw PatchException("${model.type}: ${found.size} methods call its constructor, expected one")
    val where = "$type->${method.name}"
    val insns = method.implementation!!.instructions.toList()
    val call = insns.indices.single { insns[it].callsCtor() }
    val args = insns[call].invokeArguments()
    // args: this, matchId, home score, away score, ...
    if (args.size < 4) throw PatchException("$where: the constructor call has ${args.size} registers")

    class Score(val move: Int, val register: Int, val match: Int)
    val scores = listOf(args[2], args[3]).map { register ->
        val move = (call - 1 downTo 0).firstOrNull { insns[it].writesRegister(register) }
            ?: throw PatchException("$where: nothing writes the score register v$register")
        if (insns[move].opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("$where: v$register is not set by a call result")
        val valueOf = insns[move - 1].methodRef()
        if (insns[move - 1].opcode != Opcode.INVOKE_STATIC || valueOf == null || valueOf.definingClass != "Ljava/lang/String;" ||
            valueOf.name != "valueOf" || valueOf.parameterTypes.map(CharSequence::toString) != listOf("I")
        ) {
            throw PatchException("$where: the score v$register is not String.valueOf(int)")
        }
        val get = insns[move - 2]
        val field = get.fieldRef()
        if (get.opcode != Opcode.IGET || field?.definingClass != MATCH_TYPE || field.type != "I") {
            throw PatchException("$where: the score v$register is not a Match int field")
        }
        get as TwoRegisterInstruction
        if ((insns[move - 1] as FiveRegisterInstruction).registerC != get.registerA) throw PatchException("$where: valueOf does not take the field read")
        if (get.registerB == get.registerA || get.registerB == register) throw PatchException("$where: the Match register is overwritten by the score read")
        if ((move + 1 until call).any { insns[it].writesRegister(register) }) throw PatchException("$where: v$register is overwritten before the constructor")
        Score(move, register, get.registerB)
    }
    return {
        val target = mutableClassDefBy(type).methods.single { it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType }
        val labels = target.implementation!!.instructions.map { it.location.labels.isNotEmpty() }
        for (score in scores.sortedByDescending { it.move }) {
            if ((score.move - 2..score.move + 1).any { labels[it] && it != score.move - 2 }) {
                throw PatchException("$where: a branch target inside the score read at ${score.move}")
            }
            target.addInstructionsChecked(
                score.move + 1,
                """
                    invoke-static { v${score.register}, v${score.match} }, $SPOILER_FREE->maskScoreInTeamWidget(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
                    move-result-object v${score.register}
                """,
            )
        }
    }
}

/** The start of the Compose bracket's score data class toString (mainScore, aggregateScore, showAggregate). */
internal const val SCORE_DISPLAY_DATA = "ScoreDisplayData(mainScore="

/**
 * The Compose knockout bracket's score builder (245: bk1.i(PlayOffMatchups, Match, Match, Z) returning
 * the [SCORE_DISPLAY_DATA] class): it builds the node's score texts from the tie, its live leg and its
 * other leg. The tie parameter is overwritten early and every local is busy, so the builder is gated at
 * entry: while any leg of the tie has its score hidden (SpoilerFree.hidesBracketScore, match lists
 * switch) it returns `ScoreDisplayData(null, null, false)`, the same data it builds for a missing tie.
 */
internal fun BytecodePatchContext.composeBracketHook(): () -> Unit {
    val data = dataClass(SCORE_DISPLAY_DATA)
    val ctorTypes = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z")
    if (data.methods.none { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == ctorTypes }) {
        throw PatchException("${data.type}: no (String, String, Z) constructor")
    }
    val builder = Fingerprint(
        returnType = data.type,
        parameters = listOf(PLAYOFF, MATCH_TYPE, MATCH_TYPE, "Z"),
        custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
    ).method
    val where = "${builder.definingClass}->${builder.name}"
    fun Instruction.buildsData() = opcode == Opcode.INVOKE_DIRECT && methodRef()?.let {
        it.definingClass == data.type && it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == ctorTypes
    } == true
    if (builder.instructions.none { it.buildsData() }) throw PatchException("$where: does not build ${data.type}")
    val locals = builder.implementation!!.registerCount - 4
    val tie = locals
    val result = builder.findFreeRegisterChecked(0, tie)
    val zero = builder.findFreeRegisterChecked(0, tie, result)
    if (result !in 0 until locals || zero !in 0 until locals || result > 15 || zero > 15) {
        throw PatchException("$where: no two free low locals at entry (got v$result, v$zero)")
    }
    return {
        builder.addInstructionsWithLabelsChecked(
            0,
            """
                invoke-static/range { v$tie .. v$tie }, $SPOILER_FREE->hidesBracketScore(Ljava/lang/Object;)Z
                move-result v$result
                if-eqz v$result, :spoiler_stock
                new-instance v$result, ${data.type}
                const/4 v$zero, 0x0
                invoke-direct { v$result, v$zero, v$zero, v$zero }, ${data.type}-><init>(Ljava/lang/String;Ljava/lang/String;Z)V
                return-object v$result
            """,
            ExternalLabel("spoiler_stock", builder.getInstruction(0)),
        )
    }
}

/**
 * The league page's knockout bracket node ([BracketNodeBindFingerprint]): its two score boxes are set
 * from `String.format("%d", score)` results straight into `TextView.setText`. Each result goes through
 * `SpoilerFree.maskBracketScore(text, tie)` first, where the tie is the PlayOffMatchups register the
 * method itself reads one of its flags from after the boxes (so it holds the parameter there). The node
 * shows a sum or a rebuilt Match for two legs, so the extension asks the tie's own legs.
 */
internal fun BytecodePatchContext.bracketHooks(): () -> Unit {
    val node = BracketNodeBindFingerprint.method
    val where = "${node.definingClass}->${node.name}"
    val legFields = classDefBy(PLAYOFF).fields.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && (it.type == "Ljava/util/List;" || it.type == "Ljava/util/ArrayList;")
    }
    if (legFields.size != 1) throw PatchException("$PLAYOFF has ${legFields.size} list fields, expected one (the legs)")

    val insns = node.instructions.toList()
    class Box(val set: Int, val text: Int, val tie: Int, val end: Int)
    val boxes = insns.indices.filter { i ->
        insns[i].opcode == Opcode.INVOKE_STATIC && insns[i].methodRef()?.let {
            it.definingClass == "Ljava/lang/String;" && it.name == "format" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/Locale;", "Ljava/lang/String;", "[Ljava/lang/Object;")
        } == true
    }.mapNotNull { format ->
        val move = insns.getOrNull(format + 1)
        val setText = insns.getOrNull(format + 2)
        val settext = setText?.methodRef()
        if (move?.opcode != Opcode.MOVE_RESULT_OBJECT || setText?.opcode != Opcode.INVOKE_VIRTUAL || settext?.definingClass != "Landroid/widget/TextView;" ||
            settext.name != "setText" || (setText as FiveRegisterInstruction).registerD != (move as OneRegisterInstruction).registerA
        ) return@mapNotNull null
        val fmt = (insns[format] as FiveRegisterInstruction).registerD
        val fmtWrite = (format - 1 downTo 0).firstOrNull { insns[it].writesRegister(fmt) }
        if (fmtWrite == null || insns[fmtWrite].stringRef() != "%d") return@mapNotNull null
        val flagRead = (format + 3 until insns.size).firstOrNull { insns[it].fieldRef()?.definingClass == PLAYOFF }
            ?: throw PatchException("$where: no PlayOffMatchups field read after the score at $format")
        val tie = (insns[flagRead] as TwoRegisterInstruction).registerB
        if ((format + 3 until flagRead).any { insns[it].writesRegister(tie) }) throw PatchException("$where: v$tie is overwritten after the score at $format")
        Box(format + 2, move.registerA, tie, flagRead)
    }
    if (boxes.size != 2) throw PatchException("$where: ${boxes.size} formatted score boxes, expected two (home and away)")
    if (boxes.any { it.text == it.tie }) throw PatchException("$where: a score register is the tie register")
    for (box in boxes) requireEnteredOnlyAtStart(node.implementation!!.instructions, box.set, box.end, where)

    return {
        for (box in boxes.sortedByDescending { it.set }) {
            node.requireNoBranchTargetAt(box.set, "Bracket score")
            node.addInstructionsChecked(
                box.set,
                """
                    invoke-static { v${box.text}, v${box.tie} }, $SPOILER_FREE->maskBracketScore(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
                    move-result-object v${box.text}
                """,
            )
        }
    }
}
