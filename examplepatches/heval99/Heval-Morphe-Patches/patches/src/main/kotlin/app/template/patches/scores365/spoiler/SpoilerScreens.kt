package app.template.patches.scores365.spoiler

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.scores365.matchpage.fillStub
import app.template.patches.scores365.matchpage.matchTabFilter
import app.template.patches.scores365.matchpage.refuseTabLinks
import app.template.patches.scores365.matchpage.tabEnum
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val SPOILER_TABS = "Lapp/template/extension/scores365/SpoilerTabs;"
internal const val SPOILER_SCORES = "Lapp/template/extension/scores365/SpoilerScores;"
internal const val SPOILER_TABLES = "Lapp/template/extension/scores365/SpoilerTables;"

private const val SCORE_OBJ = "Lcom/scores365/entitys/ScoreObj;"
private const val TABLE_OBJ = "Lcom/scores365/entitys/TableObj;"
private const val TABLE_ROW_OBJ = "Lcom/scores365/entitys/TableRowObj;"
private const val GAME_EXTENSIONS = "Lcom/scores365/entitys/extensions/GameExtensionsKt;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"
private const val COMPETITION_OBJ = "Lcom/scores365/entitys/CompetitionObj;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"

/**
 * One GameObj getter the other classes read through a static bridge in GameObj instead: the bridge calls the
 * getter and hands the game and the answer to [hook] of [owner], which takes and returns [erased].
 */
internal class ScoreRead(
    val getter: String,
    val parameters: String,
    val returns: String,
    val hook: String,
    val erased: String = returns,
    val owner: String = SPOILER_SCORES,
) {
    val bridge = "morphe" + hook.replaceFirstChar(Char::uppercase)
    val bridgeSmali get() = "$GAME_OBJ->$bridge($GAME_OBJ$parameters)$returns"
}

internal val SCORE_READS = listOf(
    ScoreRead("getScores", "", "[$SCORE_OBJ", "scores", erased = "[$OBJECT"),
    ScoreRead("getAggregatedScore", "", ARRAY_LIST, "aggregatedScore"),
    ScoreRead("getSingleScore", "I", "I", "singleScore"),
    ScoreRead("getSingleStringScore", "I", STRING, "singleStringScore"),
    ScoreRead("getWinner", "", "I", "winner"),
    ScoreRead("getToQualify", "", "I", "toQualify"),
    ScoreRead("getWinDescription", "", STRING, "winDescription"),
    ScoreRead("getMajorEvents", "", "Ljava/util/List;", "majorEvents"),
    // What the app shows when the ones above answer nothing, or next to them.
    ScoreRead("getRedCardsCount", "", "[I", "redCards"),
    ScoreRead("getLatestNotification", "", "Lcom/scores365/entitys/GameObj\$LatestNotifications;", "latestNotification", erased = OBJECT),
    ScoreRead("getActiveVarEvents", "", ARRAY_LIST, "varEvents"),
    ScoreRead("tournamentPenaltyScore", "I", STRING, "penaltyScore"),
    ScoreRead("getGameSummaryPopupUrl", "", STRING, "gameSummary"),
    // What the match page header draws next to the score; the first two are in match rows too.
    ScoreRead("getPossession", "", "I", "possession"),
    ScoreRead("getBaseballStatusObj", "", "Lcom/scores365/entitys/BaseballStatusObj;", "baseballStatus", erased = OBJECT),
    ScoreRead("getHockeyStrength", "", "Lcom/scores365/entitys/HockeyStrength;", "hockeyStrength", erased = OBJECT),
)

/** GameObj.getTeamFoulsObj, basketball's fouls and "BONUS" in the match page header, whose type R8 renames. */
internal fun foulsRead(type: String) = ScoreRead("getTeamFoulsObj", "", type, "teamFouls", erased = OBJECT)

/** Hockey's shots: only the match page header, which is the reader of getHockeyStrength, reads them through the bridge. */
internal val HEADER_STATISTICS =
    ScoreRead("getStatistics", "", "[Lcom/scores365/entitys/StatObj;", "headerStatistics", erased = "[$OBJECT")

/** The status name, which the rows with set scores write themselves; every other reader keeps the real one. */
internal val SET_ROW_STATUS = ScoreRead("getGameStatusName", "", STRING, "statusName")

/** The lists of GameObj the other classes read from the field, and the SpoilerScores method that gets (game, list). */
internal val SCORE_FIELDS = mapOf("extraScore" to "extraScore", "stories" to "stories")

/** The ones whose later reads in a method only run when the first one answered a list. */
internal val ASKED_ONCE = setOf("stories")

internal const val ADD_VIDEO = "$SPOILER_SCORES->addVideo($ARRAY_LIST$OBJECT)Z"
private const val ADD_TO_LIST = "$ARRAY_LIST->add($OBJECT)Z"

/** GameObj.getWinningProbabilityInsights, whose type R8 renames; only the Details cards read it through the bridge. */
internal fun insightsRead(type: String) =
    ScoreRead("getWinningProbabilityInsights", "", type, "insights", erased = OBJECT, owner = SPOILER_TABS)

private fun Method.parameterText() = parameterTypes.joinToString("")
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.reads(read: ScoreRead) =
    (opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE) && methodRef()?.let {
        it.definingClass == GAME_OBJ && it.name == read.getter && it.parameterTypes.joinToString("") == read.parameters && it.returnType == read.returns
    } == true

/** Adds the bridge of [read] to GameObj. */
private fun BytecodePatchContext.addBridge(read: ScoreRead) {
    val game = mutableClassDefBy(GAME_OBJ)
    if (game.methods.none { it.name == read.getter && it.parameterText() == read.parameters && it.returnType == read.returns }) {
        throw PatchException("$GAME_OBJ has no ${read.getter}(${read.parameters})${read.returns}")
    }
    val kind = if (read.returns.length == 1) "" else "-object"
    val arguments = if (read.parameters.isEmpty()) "p0" else "p0, p1"
    val cast = if (read.returns == read.erased) "" else "check-cast v0, ${read.returns}"
    game.methods.add(
        ImmutableMethod(
            GAME_OBJ, read.bridge,
            (listOf(GAME_OBJ) + read.parameters.map(Char::toString)).map { ImmutableMethodParameter(it, null, null) }, read.returns,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
            null, null, MutableMethodImplementation(2 + read.parameters.length),
        ).toMutable().apply {
            addInstructionsChecked(
                0,
                """
                    invoke-virtual { $arguments }, $GAME_OBJ->${read.getter}(${read.parameters})${read.returns}
                    move-result$kind v0
                    invoke-static { p0, v0 }, ${read.owner}->${read.hook}($OBJECT${read.erased})${read.erased}
                    move-result$kind v0
                    $cast
                    return$kind v0
                """.lines().filter(String::isNotBlank).joinToString("\n"),
            )
        },
    )
}

/** Sends every call of [read] in this method to its bridge: same registers, same size. Returns the number of calls. */
private fun MutableMethod.useBridge(read: ScoreRead): Int {
    val calls = instructions.withIndex().filter { it.value.reads(read) }
    for ((index, _) in calls) callInstead(index, read.bridgeSmali)
    return calls.size
}

/** Asks [call] (a boolean) at entry; when it says yes, [answer] (which returns) runs instead of the stock code. */
private fun MutableMethod.answerFirst(call: String, answer: String) {
    requireLocal()
    addInstructionsWithLabelsChecked(
        0,
        "$call\nmove-result v0\nif-eqz v0, :spoiler_stock\n$answer",
        ExternalLabel("spoiler_stock", getInstruction(0)),
    )
}

/** Asks [call] (a text) at entry; an answer is returned instead of running the stock code. */
private fun MutableMethod.textFirst(call: String) {
    requireLocal()
    addInstructionsWithLabelsChecked(
        0,
        "$call\nmove-result-object v0\nif-eqz v0, :spoiler_stock\nreturn-object v0",
        ExternalLabel("spoiler_stock", getInstruction(0)),
    )
}

private fun Method.passing(parameter: Int) = "invoke-static/range { v${p(parameter)} .. v${p(parameter)} }"

// 7. The match page of a hidden match (surface 2).
//    a. The tab groups are filtered before they become pages, like "Hide match tabs" does; a link to a dropped tab
//       does nothing. Both patches work alone and together.
//    b. The page rebuilds its tabs when GameObj.availabilitySignature() changes, which it compares after every
//       live update and on resume. The signature gets the hidden state added, so the tabs come back at full time.
//       The toggle runs the same update at once.
//    c. Details picks its cards by match state; a hidden match takes the branch of a match that has not started.
//       What that branch still shows of the match (news, league position, winning chances, player cards) is left
//       out. The player cards say "season leaders" there, but the server sends the numbers of the running match.
//    d. The live tracker counts as not available.
internal fun BytecodePatchContext.hideMatchPage() {
    val tab = tabEnum()
    val filter = matchTabFilter(tab)
    val builder = filter.builder
    val game = builder.p(2)
    builder.requireUnwritten(game..game, "game")
    val scratch = builder.findFreeRegister(filter.index, filter.groups)
    if (scratch > 15) throw PatchException("${builder.where()}: free register v$scratch does not fit a 35c call")
    fillStub(SPOILER_TABS, "tabOf", filter.tabOf)
    builder.addInstructionsChecked(
        filter.index,
        """
            move-object/from16 v$scratch, v$game
            invoke-static { v${filter.groups}, v$scratch }, $SPOILER_TABS->filter(Ljava/util/Map;$OBJECT)V
        """,
    )
    refuseTabLinks(tab, "p0, p1", "$SPOILER_TABS->refusesLink(${OBJECT}Ljava/lang/Enum;)Z")

    val update = single(MatchPageUpdateFingerprint, "the match page update")
    if (!AccessFlags.PUBLIC.isSet(update.accessFlags)) throw PatchException("${update.where()} is not public")
    fillStub(
        SPOILER_TABS, "refreshPage",
        """
            check-cast p0, $GAME_CENTER_ACTIVITY
            check-cast p1, $GAME_OBJ
            invoke-virtual { p0, p1 }, $GAME_CENTER_ACTIVITY->${update.name}($GAME_OBJ)V
        """,
    )

    val gameMethods = mutableClassDefBy(GAME_OBJ).methods
    val signature = gameMethods.singleOrNull { it.name == "availabilitySignature" && it.parameterTypes.isEmpty() && it.returnType == "I" }
        ?: throw PatchException("$GAME_OBJ has no availabilitySignature()I")
    if (update.instructions.none { it.methodRef()?.let { ref -> ref.definingClass == GAME_OBJ && ref.name == signature.name } == true }) {
        throw PatchException("${update.where()} does not compare the availability signature")
    }
    signature.requireUnwritten(signature.p(0)..signature.p(0), "this")
    val end = signature.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }.map { it.index }.singleOrNull()
        ?: throw PatchException("${signature.where()} has more than one return")
    val hash = (signature.getInstruction(end) as OneRegisterInstruction).registerA
    val extra = if (hash == 0) 1 else 0
    if (hash > 15 || extra >= signature.p(0)) throw PatchException("${signature.where()}: no registers for the hidden state (v$hash)")
    signature.requireNoBranchTargetAt(end, "hidden state in the signature")
    signature.addInstructionsChecked(
        end,
        """
            ${signature.passing(0)}, $SPOILER_TABS->signature($OBJECT)I
            move-result v$extra
            add-int/2addr v$hash, v$extra
        """,
    )

    val tracker = gameMethods.singleOrNull { it.name == "shouldShowLiveMatchTracker" && it.parameterTypes.isEmpty() && it.returnType == "Z" }
        ?: throw PatchException("$GAME_OBJ has no shouldShowLiveMatchTracker()Z")
    tracker.answerFirst("${tracker.passing(0)}, $SPOILER_TABS->hides($OBJECT)Z", "const/4 v0, 0x0\nreturn v0")

    val details = single(DetailsListFingerprint, "the Details card list")
    val code = details.instructions.toList()
    val asked = code.indexOfFirst { it.methodRef()?.let { ref -> ref.definingClass == "Lcom/scores365/entitys/StatusObj;" && ref.name == "getIsNotStarted" } == true }
    val gameRead = (0 until maxOf(asked, 0)).lastOrNull { code[it].opcode == Opcode.IGET_OBJECT && code[it].fieldRef()?.type == GAME_OBJ }
        ?: throw PatchException("${details.where()} does not ask the match state")
    val answer = (code[asked + 1] as? OneRegisterInstruction)?.takeIf { code[asked + 1].opcode == Opcode.MOVE_RESULT }?.registerA
    if (answer == null || code[asked + 2].opcode != Opcode.IF_EQZ || (code[asked + 2] as OneRegisterInstruction).registerA != answer) {
        throw PatchException("${details.where()} does not branch on the match state")
    }
    val detailsGame = (code[gameRead] as TwoRegisterInstruction).registerA
    if (answer > 15 || detailsGame > 15 || (gameRead + 1..asked + 1).any { code[it].opcode.setsRegister() && (code[it] as? OneRegisterInstruction)?.registerA == detailsGame }) {
        throw PatchException("${details.where()}: the game is not in a usable register (v$detailsGame, v$answer)")
    }
    details.requireNoBranchTargetAt(asked + 2, "match state of a hidden match")
    details.addInstructionsChecked(
        asked + 2,
        """
            invoke-static { v$answer, v$detailsGame }, $SPOILER_TABS->detailsNotStarted(Z$OBJECT)Z
            move-result v$answer
        """,
    )
    val insights = insightsRead(
        gameMethods.singleOrNull { it.name == "getWinningProbabilityInsights" }?.returnType ?: throw PatchException("$GAME_OBJ has no winning chances"),
    )
    addBridge(insights)
    if (details.useBridge(insights) == 0) throw PatchException("${details.where()} does not read the winning chances")

    for ((fingerprint, what) in listOf(
        DetailsNewsFingerprint to "the Details news cards", DetailsStandingFingerprint to "the Details league position card",
        DetailsPlayersFingerprint to "the Details player cards",
    )) {
        val cards = single(fingerprint, what)
        val parameter = cards.parameterTypes.indexOfFirst { it.toString() == GAME_OBJ }
        if (parameter < 0) throw PatchException("${cards.where()} does not take the game")
        cards.answerFirst(
            "${cards.passing(parameter + 1)}, $SPOILER_TABS->hides($OBJECT)Z",
            "new-instance v0, $ARRAY_LIST\ninvoke-direct { v0 }, $ARRAY_LIST-><init>()V\nreturn-object v0",
        )
    }
}

// 8. The scores on every other screen (surface 5; the winner reads surface 4, the row's red cards surface 1).
//    About 50 methods read a score with GameObj's getters, each with its own text. Every such call outside GameObj
//    goes to a bridge that answers "no score yet" for a hidden match, which those screens know from matches before
//    kickoff. GameObj itself keeps the real values, so updates and full time work. The list row formatter and
//    ScoreBoxView keep reading the real score: they have hooks and switches of their own.
//    The match page header (15.0.4: c2b.j) also draws fouls, power play, shots, bases and who has the ball: the same
//    bridges answer "none" for them, which leaves the header of a sport without them.
//    Two lists are read from GameObj's field instead (a set's tie-break points, the stories button): each read hands
//    the list over right after it.
//    A missing score is -1 to the app. Its text is made empty, the shared "a - b" text shows only the dash, and the one
//    text that turns -1 into 0 (GameExtensionsKt) shows the kickoff time. A screen that writes the number into a text
//    itself gets a dash for it (ScoreTexts.kt).
internal fun BytecodePatchContext.maskScoreReads(rowFormatter: Method) {
    if (classDefBy(SCORE_OBJ).methods.none { it.name == "<init>" && it.parameterText() == "D" && AccessFlags.PUBLIC.isSet(it.accessFlags) }) {
        throw PatchException("$SCORE_OBJ has no public (double) constructor")
    }
    val fouls = classDefBy(GAME_OBJ).methods.singleOrNull { it.name == "getTeamFoulsObj" }?.returnType
        ?: throw PatchException("$GAME_OBJ has no team fouls")
    val scoreReads = SCORE_READS + foulsRead(fouls)
    val readers = mutableListOf<String>()
    val writers = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type != GAME_OBJ && classDef.type != SCORE_BOX && classDef.methods.any { method ->
                method.implementation?.instructions?.any { it.readsScore() } == true
            }
        ) writers += classDef.type
        if (classDef.type != GAME_OBJ && classDef.type != SCORE_BOX && classDef.methods.any { method ->
                method.implementation?.instructions?.any { insn -> scoreReads.any { insn.reads(it) } } == true
            }
        ) readers += classDef.type
    }
    scoreReads.forEach { addBridge(it) }
    addBridge(HEADER_STATISTICS)
    val hockey = scoreReads.single { it.getter == "getHockeyStrength" }
    val headers = mutableListOf<String>()
    val counts = scoreReads.associateWith { 0 }.toMutableMap()
    for (type in readers) {
        for (method in mutableClassDefBy(type).methods) {
            if (method.implementation == null) continue
            if (type == rowFormatter.definingClass && method.name == rowFormatter.name && method.parameterText() == rowFormatter.parameterText()) continue
            if (method.instructions.any { it.reads(hockey) }) {
                if (method.useBridge(HEADER_STATISTICS) == 0) throw PatchException("${method.where()} shows no hockey shots")
                headers += method.where()
            }
            for (read in scoreReads) counts[read] = counts.getValue(read) + method.useBridge(read)
        }
    }
    counts.filterValues { it == 0 }.keys.firstOrNull()?.let { throw PatchException("nothing reads $GAME_OBJ->${it.getter}") }
    if (headers.size != 1) throw PatchException("$headers show hockey's power play, expected the match page header only")

    var texts = 0
    for (type in writers) {
        for (method in mutableClassDefBy(type).methods) {
            if (method.implementation == null) continue
            for ((index, text) in scoreTexts(method.instructions.toList())) {
                method.callInstead(index, text.masked)
                texts++
            }
        }
    }
    if (texts == 0) throw PatchException("no screen writes a score into a text")
    SCORE_FIELDS.forEach { (field, hook) -> maskField(field, hook) }

    val scoreText = mutableClassDefBy(GAME_EXTENSIONS).methods.singleOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == STRING && it.parameterText() == "${GAME_OBJ}Z"
    } ?: throw PatchException("$GAME_EXTENSIONS has no single (GameObj, boolean) score text")
    val pairText = scoreText.instructions.mapNotNull { it.methodRef() }
        .filter { it.returnType == STRING && it.parameterTypes.joinToString("") == "II$STRING" }.distinctBy { "${it.definingClass}->${it.name}" }.singleOrNull()
        ?: throw PatchException("${scoreText.where()} does not use one shared \"a - b\" text")
    scoreText.textFirst("${scoreText.passing(0)}, $SPOILER_SCORES->text($OBJECT)$STRING")
    val pair = mutableClassDefBy(pairText.definingClass).methods.single {
        it.name == pairText.name && it.returnType == STRING && it.parameterText() == "II$STRING"
    }
    if (!AccessFlags.STATIC.isSet(pair.accessFlags)) throw PatchException("${pair.where()} is not static")
    pair.answerFirst("invoke-static/range { v${pair.p(0)} .. v${pair.p(1)} }, $SPOILER_SCORES->bothHidden(II)Z", "return-object p2")

    val stringScore = mutableClassDefBy(SCORE_OBJ).methods.singleOrNull { it.name == "getStringScore" && it.parameterTypes.isEmpty() && it.returnType == STRING }
        ?: throw PatchException("$SCORE_OBJ has no getStringScore()")
    stringScore.answerFirst("${stringScore.passing(0)}, $SPOILER_SCORES->isHidden($OBJECT)Z", "const-string v0, \"\"\nreturn-object v0")
}

/** Hands every read of GameObj's list [field] outside GameObj, with the game, to SpoilerScores.[hook], which answers what the screen gets. */
private fun BytecodePatchContext.maskField(field: String, hook: String) {
    requireField(GAME_OBJ, field, ARRAY_LIST)
    fun Instruction.readsField() = opcode == Opcode.IGET_OBJECT && fieldRef()?.let { it.definingClass == GAME_OBJ && it.name == field } == true
    val readers = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type != GAME_OBJ && classDef.methods.any { it.implementation?.instructions?.any { insn -> insn.readsField() } == true }) {
            readers += classDef.type
        }
    }
    if (readers.isEmpty()) throw PatchException("nothing reads $GAME_OBJ->$field")
    for (type in readers) {
        for (method in mutableClassDefBy(type).methods) {
            if (method.implementation == null) continue
            val reads = method.instructions.withIndex().filter { it.value.readsField() }.map { it.index }
            if (field in ASKED_ONCE && reads.size > 1) {
                val list = (method.getInstruction(reads[0]) as TwoRegisterInstruction).registerA
                val check = method.getInstruction(reads[0] + 1)
                if (check.opcode != Opcode.IF_EQZ || (check as OneRegisterInstruction).registerA != list ||
                    (check as BuilderOffsetInstruction).target.location.index in reads[0]..reads.last()
                ) throw PatchException("${method.where()} reads $field again without a check of the first read")
            }
            // The stories button reads its list again after the check that it is there. Only the first read is asked, so a
            // match that starts in between does not take the list away. Last first, so the earlier indexes stay valid.
            for (index in (if (field in ASKED_ONCE) reads.take(1) else reads).asReversed()) {
                val read = method.getInstruction(index) as TwoRegisterInstruction
                if (read.registerA == read.registerB) throw PatchException("${method.where()}: the read of $field overwrites the game")
                method.requireNoBranchTargetAt(index + 1, field)
                method.addInstructionsChecked(
                    index + 1,
                    """
                        invoke-static { v${read.registerB}, v${read.registerA} }, $SPOILER_SCORES->$hook($OBJECT$ARRAY_LIST)$ARRAY_LIST
                        move-result-object v${read.registerA}
                    """,
                )
            }
        }
    }
}

// 8a. The status (surface 3) outside the row binder of 5.: the match page header, the rows of the other lists and the
//     updates that write into a row later. All of them take GameExtensionsKt's status text, which is blank for a hidden
//     match; so is its variant with baseball's inning. Two methods write a running clock themselves and are asked too,
//     and the row with set scores (15.0.4: oy7.b, tennis and volleyball) writes the status name.
internal fun BytecodePatchContext.hideStatus() {
    fun Method.calls(owner: String, name: String) =
        implementation?.instructions?.any { insn -> insn.methodRef()?.let { it.definingClass == owner && it.name == name } == true } == true
    val texts = mutableClassDefBy(GAME_EXTENSIONS).methods.filter {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == CHAR_SEQUENCE && it.parameterText() == GAME_OBJ
    }
    val status = texts.singleOrNull { it.calls(GAME_OBJ, "getGameTimeToDisplay") } ?: throw PatchException("$GAME_EXTENSIONS has no single status text")
    texts.firstOrNull { it != status && !it.calls(GAME_EXTENSIONS, status.name) }?.let { throw PatchException("${it.where()} is no status text") }
    val headerClock = single(HeaderClockFingerprint, "the match page header's clock")
    val rowClock = single(RowClockFingerprint, "the match rows' clock")

    for (text in texts) text.textFirst("${text.passing(0)}, $SPOILER_FREE->statusText($OBJECT)$CHAR_SEQUENCE")
    fun MutableMethod.blankClock(game: Int, clock: Int) =
        answerFirst("invoke-static { v${p(game)}, v${p(clock)} }, $SPOILER_FREE->blanksClock($OBJECT$TEXT_VIEW)Z", "return-void")
    headerClock.blankClock(game = 2, clock = 1)
    rowClock.blankClock(game = 0, clock = 2)

    addBridge(SET_ROW_STATUS)
    fun Method.isSetRow() = parameterTypes.take(2).map(CharSequence::toString) == listOf(GAME_OBJ, COMPETITION_OBJ) &&
        implementation?.instructions?.any { it.reads(SET_ROW_STATUS) } == true
    val setRows = mutableListOf<String>()
    classDefForEach { classDef -> if (classDef.methods.any { it.isSetRow() }) setRows += classDef.type }
    val setRow = setRows.singleOrNull()?.let { type -> mutableClassDefBy(type).methods.singleOrNull { it.isSetRow() } }
        ?: throw PatchException("expected one row with set scores, found them in $setRows")
    if (setRow.useBridge(SET_ROW_STATUS) != 1) throw PatchException("${setRow.where()} reads its status more than once")
}

// 8b. The video highlights lists (surface 5): a card shows a match's video, its picture and its score. The card is the one
//     class that reads both the videos and the scores of a game; wherever a list gets one, SpoilerScores adds it only
//     when its match is not hidden. The list keeps its games, so loading more works as before. Runs before the score
//     reads are redirected, because it looks for them.
internal fun BytecodePatchContext.hideVideoCards() {
    fun Method.asksGame(name: String) =
        implementation?.instructions?.any { insn -> insn.methodRef()?.let { it.definingClass == GAME_OBJ && it.name == name } == true } == true
    val found = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type != GAME_OBJ && classDef.methods.any { it.asksGame("getVideos") && it.asksGame("getScores") }) found += classDef.type
    }
    val card = found.singleOrNull() ?: throw PatchException("${found.size} video highlight cards, expected one")
    if (classDefBy(card).fields.count { it.type == GAME_OBJ && !AccessFlags.STATIC.isSet(it.accessFlags) } != 1) {
        throw PatchException("the video highlight card $card does not hold one game")
    }
    fun Instruction.makesCard() = methodRef()?.let { it.definingClass == card && it.name == "<init>" } == true
    val makers = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type != card && classDef.methods.any { it.implementation?.instructions?.any { insn -> insn.makesCard() } == true }) makers += classDef.type
    }
    if (makers.isEmpty()) throw PatchException("nothing makes a video highlight card ($card)")
    for (type in makers) {
        for (method in mutableClassDefBy(type).methods) {
            if (method.implementation == null) continue
            val code = method.instructions.toList()
            for ((index, make) in code.withIndex().filter { it.value.makesCard() }) {
                val row = make.callRegisters().first()
                val add = (index + 1 until code.size).takeWhile { !code[it].writes(row) }
                    .firstOrNull { code[it].callee() == ADD_TO_LIST && code[it].callRegisters()[1] == row }
                    ?: throw PatchException("${method.where()} does not add its video highlight card to a list")
                method.callInstead(add, ADD_VIDEO)
            }
        }
    }
}

/** The bridge in TableObj that hands its rows to SpoilerTables. */
internal const val TABLE_ROWS_BRIDGE = "morpheRows"

/** The method in TableObj that answers the real rows, for the one reader that only looks which groups have rows. */
internal const val TABLE_GROUPS_BRIDGE = "morpheGroupRows"

// 9. Standings (surface 6): TableObj.getCompetitionTable() is the only way to the rows of a table (the class keeps
//    them in a private field), for the standings pages, the table cards and the match page. A hidden table has no
//    rows; every reader handles that, as a table can come without them. The page of a table with groups (zzi.a)
//    leaves out each group without a row, so a hidden table was a blank page. It reads nothing but the group number
//    of the rows, so it gets the real ones and shows the groups' headers; the rows below them are still asked.
internal fun BytecodePatchContext.hideStandings() {
    requireField(TABLE_OBJ, "competitionId", "I")
    requireField(TABLE_ROW_OBJ, "liveGameId", "I")
    requireField(TABLE_ROW_OBJ, "competitor", "Lcom/scores365/entitys/CompObj;")
    val table = mutableClassDefBy(TABLE_OBJ)
    val getter = table.methods.singleOrNull { it.name == "getCompetitionTable" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/util/List;" }
        ?: throw PatchException("$TABLE_OBJ has no getCompetitionTable()")
    val read = getter.getInstruction(0) as? TwoRegisterInstruction
    val rows = getter.getInstruction(0).fieldRef()
    if (read == null || rows == null || rows.type != ARRAY_LIST || read.registerB != getter.p(0) ||
        getter.instructions.count { it.fieldRef() != null } != 1
    ) throw PatchException("${getter.where()} is not the known getter")
    getter.requireNoBranchTargetAt(1, "standings rows")
    val groups = single(GroupedStandingsFingerprint, "the standings page with groups")
    val asked = groups.instructions.withIndex().filter { it.value.callee() == "$TABLE_OBJ->${getter.name}()Ljava/util/List;" }.map { it.index }
    val used = groups.instructions.mapNotNull { insn -> insn.fieldRef()?.takeIf { it.definingClass == TABLE_ROW_OBJ }?.name ?: insn.methodRef()?.takeIf { it.definingClass == TABLE_ROW_OBJ }?.name }
    if (asked.size != 1 || used != listOf("group")) throw PatchException("${groups.where()} reads more than the groups of the rows ($used)")
    table.methods.add(
        ImmutableMethod(
            TABLE_OBJ, TABLE_GROUPS_BRIDGE, listOf(ImmutableMethodParameter(TABLE_OBJ, null, null)), "Ljava/util/List;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
            null, null, MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructionsChecked(0, "iget-object v0, p0, $TABLE_OBJ->${rows.name}:$ARRAY_LIST\nreturn-object v0")
        },
    )
    groups.callInstead(asked.single(), "$TABLE_OBJ->$TABLE_GROUPS_BRIDGE($TABLE_OBJ)Ljava/util/List;")
    table.methods.add(
        ImmutableMethod(
            TABLE_OBJ, TABLE_ROWS_BRIDGE, listOf(ImmutableMethodParameter(TABLE_OBJ, null, null)), ARRAY_LIST,
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
            null, null, MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructionsChecked(
                0,
                """
                    iget-object v0, p0, $TABLE_OBJ->${rows.name}:$ARRAY_LIST
                    invoke-static { p0, v0 }, $SPOILER_TABLES->rows($OBJECT$ARRAY_LIST)$ARRAY_LIST
                    move-result-object v0
                    return-object v0
                """,
            )
        },
    )
    val target = read.registerA
    getter.replaceInstruction(0, "${getter.passing(0)}, $TABLE_OBJ->$TABLE_ROWS_BRIDGE($TABLE_OBJ)$ARRAY_LIST")
    getter.addInstructionsChecked(1, "move-result-object v$target")
}
