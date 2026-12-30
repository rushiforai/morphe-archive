import app.template.patches.flashscore.competitions.COMPETITION_FILTER
import app.template.patches.flashscore.competitions.EVENT_ENTITY_TO_STRING
import app.template.patches.flashscore.competitions.FILTER_EVENTS_LOG
import app.template.patches.flashscore.competitions.HIDDEN_COUNTRIES
import app.template.patches.flashscore.competitions.HIDDEN_COUNTRIES_IN_SPORT
import app.template.patches.flashscore.competitions.LEAGUE_INDEX_LOG
import app.template.patches.flashscore.competitions.LEAGUE_MODEL_TO_STRING
import app.template.patches.flashscore.competitions.LIST_TABS
import app.template.patches.flashscore.competitions.MATCH_INFO
import app.template.patches.flashscore.competitions.ONLY_SHOW_COUNTRIES
import app.template.patches.flashscore.lineup.AVERAGE_RATING_VALUE
import app.template.patches.flashscore.lineup.LINEUP_FIELD_AVERAGE
import app.template.patches.flashscore.lineup.LINEUP_FIELD_PLAYER
import app.template.patches.flashscore.lineup.LINEUP_RATINGS
import app.template.patches.flashscore.lineup.LINEUP_ROW
import app.template.patches.flashscore.lineup.LINEUP_SUBSTITUTIONS
import app.template.patches.flashscore.lineup.RATING_INPUT
import app.template.patches.flashscore.lineup.RATING_VALUE
import app.template.patches.flashscore.misc.clock.CLOCK_TEXT
import app.template.patches.flashscore.misc.clock.dateTimeTexts
import app.template.patches.flashscore.misc.clock.isDateTimeText
import app.template.patches.flashscore.misc.news.MATCH_NEWS
import app.template.patches.flashscore.misc.news.MATCH_NEWS_ITEM
import app.template.patches.flashscore.misc.news.MATCH_NEWS_VIEW
import app.template.patches.flashscore.misc.news.NEWS_WORDS
import app.template.patches.flashscore.misc.news.RELATED_ARTICLES
import app.template.patches.flashscore.misc.news.SECTION_ARTICLE
import app.template.patches.flashscore.misc.news.TRENDING_ARTICLES
import app.template.patches.flashscore.misc.notifications.ALERT_CHANNELS
import app.template.patches.flashscore.misc.notifications.ALERT_DATA_TO_STRING
import app.template.patches.flashscore.misc.notifications.FLASHSCORE_QUIET_HOURS
import app.template.patches.flashscore.misc.notifications.QUIET_HOURS
import app.template.patches.flashscore.misc.notifications.VOICE_CHANNEL
import app.template.patches.flashscore.misc.notifications.alertBuilders
import app.template.patches.flashscore.spoiler.CONFIG_TO_STRING
import app.template.patches.flashscore.spoiler.SPOILER_FREE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue

private const val ARRAY_LIST = "Ljava/util/ArrayList;"

/** Hide competitions and Hide countries: their groups, picks and texts. */
private fun FlashscoreRun.assertHiddenCompetitionsAndCountries() {
    assertCompetitionGroups(classes.associateBy { it.type }, COMPETITION_FILTER, "Lapp/template/extension/flashscore/FlashscoreKinds;")
    assertCountryLists(
        classes.associateBy { it.type }, "Lapp/template/extension/flashscore/CountryFilter;", listOf(HIDDEN_COUNTRIES.id, HIDDEN_COUNTRIES_IN_SPORT.id),
        ONLY_SHOW_COUNTRIES.id,
    )
    assertTrue(
        classes.single { it.type == COMPETITION_FILTER }.methods.flatMap { it.instructions() }
            .any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { m -> m.definingClass.endsWith("flashscore/CountryFilter;") && m.name == "hides" } == true },
        "CompetitionFilter does not ask CountryFilter",
    )
    val competitionStrings = classes.filter { it.type.startsWith(COMPETITION_FILTER.removeSuffix(";")) }
        .flatMap { c -> c.methods.filter { it.implementation != null }.flatMap { it.strings() } }
    for (text in listOf("Hide this competition", "Show this competition", "flashscore.hidden_competitions", "FILTER_MYFS")) {
        assertTrue(text in competitionStrings, "CompetitionFilter no longer has \"$text\"")
    }
    assertTrue(
        classes.single { it.type == SPOILER_FREE }.methods.single { it.name == "legacyListsWanted" }.instructions()
            .any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { m -> m.definingClass.endsWith("flashscore/CountryFilter;") && m.name == "picks" } == true },
        "legacyListsWanted ignores the picked countries",
    )
}


/** Returns the type of the filter that the event list hands over. */
internal fun FlashscoreRun.assertEventFilter(): String {
    // Hide competitions (2026-11-14, stage B2): the event filter (the only method with "FILTER_EVENTS: ")
    // calls CompetitionFilter.filterEvents(filter, list) right after it casts its list filter out of p0's
    // field; the returned list (one new ArrayList) is the call's second argument and every return-object
    // comes after it. The stubs read the resolved R8 fields; the row dialog offers the competition entry.
    fun Instruction.callsCompetition(name: String) =
        ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let { it.definingClass == COMPETITION_FILTER && it.name == name } == true
    val filterMethods = appClasses.flatMap { c -> c.methods.filter { m -> m.implementation != null && FILTER_EVENTS_LOG in m.strings() } }
    assertEquals(1, filterMethods.size, "methods with \"$FILTER_EVENTS_LOG\": ${filterMethods.map { "${it.definingClass}->${it.name}" }}")
    val eventFilter = filterMethods.single()
    val filterInsns = eventFilter.instructions()
    val filterP0 = eventFilter.implementation!!.registerCount - 1
    val hookAt = filterInsns.indexOfFirst { it.callsCompetition("filterEvents") }
    assertEquals(1, filterInsns.count { it.callsCompetition("filterEvents") }, "expected one CompetitionFilter.filterEvents call")
    val hook = filterInsns[hookAt] as FiveRegisterInstruction
    val returnsAt = filterInsns.indices.filter { filterInsns[it].opcode == Opcode.RETURN_OBJECT }
    assertEquals(2, returnsAt.size, "the event filter's return-objects changed")
    val returned = returnsAt.map { (filterInsns[it] as OneRegisterInstruction).registerA }.toSet().single()
    val castBefore = filterInsns[hookAt - 1]
    assertTrue(
        hook.registerCount == 2 && hook.registerC == filterP0 && hook.registerD == returned &&
            castBefore.opcode == Opcode.CHECK_CAST && (castBefore as OneRegisterInstruction).registerA == filterP0 &&
            returnsAt.all { it > hookAt },
        "CompetitionFilter.filterEvents(p0, v$returned) is not right after the filter cast, before every return-object",
    )
    assertTrue(
        filterInsns.take(hookAt).any { it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == "Ljava/util/ArrayList;" &&
            (it as OneRegisterInstruction).registerA == returned },
        "the returned list is not a new ArrayList made before the hook",
    )
    val filterType = ((castBefore as ReferenceInstruction).reference as TypeReference).type
    val competition = klass(COMPETITION_FILTER)
    val entityType = classByToString(EVENT_ENTITY_TO_STRING).type
    val leagueType = classByToString(LEAGUE_MODEL_TO_STRING).type
    val isEventStub = competition.method("isEvent", listOf("Ljava/lang/Object;")).instructions()
    assertTrue(
        isEventStub[0].opcode == Opcode.INSTANCE_OF && ((isEventStub[0] as ReferenceInstruction).reference as TypeReference).type == entityType &&
            isEventStub[1].opcode == Opcode.RETURN,
        "CompetitionFilter.isEvent was not rewritten",
    )
    fun assertReadStub(name: String, owner: String, fieldType: String? = null): FieldReference {
        val body = competition.method(name, listOf("Ljava/lang/Object;")).instructions()
        val field = body.getOrNull(1)?.fieldRef()
        assertTrue(
            body[0].opcode == Opcode.CHECK_CAST && body[1].opcode == Opcode.IGET_OBJECT && field?.definingClass == owner &&
                (fieldType == null || field.type == fieldType) && body[2].opcode == Opcode.RETURN_OBJECT,
            "CompetitionFilter.$name was not rewritten to read a $owner field",
        )
        return field!!
    }
    assertReadStub("eventModel", entityType, eventModel.type)
    val sportType = assertReadStub("eventSport", eventModel.type).type
    val sportNames = klass(sportType).methods.single { it.name == "<clinit>" }.strings().toSet()
    // Every sport FlashscoreKinds names must be a constant of the app's enum ("SOCCER"), or its picks would do nothing.
    val knownSports = klass("Lapp/template/extension/flashscore/FlashscoreKinds;").methods.single { it.name == "<clinit>" }
        .strings().filter { it.matches(Regex("[A-Z_]{3,}")) }.toSet()
    assertEquals(40, knownSports.size, "sports in FlashscoreKinds")
    assertEquals(emptySet<String>(), knownSports - sportNames, "sports the app's enum $sportType does not have")
    val holderType = assertReadStub("leagueHolder", eventModel.type).type
    assertReadStub("league", holderType, leagueType)
    val leagueFields = listOf("leagueId", "leagueTemplateId", "leagueName", "leaguePrefix", "leagueTitle")
        .map { assertReadStub(it, leagueType, "Ljava/lang/String;").name }
    assertEquals(5, leagueFields.toSet().size, "the league id, template id and name stubs read the same field: $leagueFields")
    // The header name parts are the fields the league holder's key switch stores NAME_PART_1/NAME_PART_2 in
    // (they are what the app passes to LeagueRowModel as prefix and leagueName).
    val holderSwitch = klass(holderType).methods.single { m ->
        m.implementation != null && m.instructions().any { it.opcode == Opcode.PACKED_SWITCH } &&
            m.instructions().any { it.opcode == Opcode.CHECK_CAST }
    }
    val storedFields = holderSwitch.instructions().mapNotNull { it.fieldRef()?.takeIf { f -> it.opcode == Opcode.IPUT_OBJECT && f.definingClass == leagueType }?.name }.toSet()
    assertTrue(storedFields.containsAll(leagueFields.drop(1)), "the name/template stubs read fields the key switch never stores: $leagueFields vs $storedFields")
    val typeField = assertReadStub("filterType", filterType)
    assertTrue(
        klass(typeField.type).methods.any { m -> m.name == "<clinit>" && "FILTER_MYFS" in m.strings() },
        "the filter's type field ${typeField.type} is not the enum with FILTER_MYFS",
    )
    val rowModelStub = spoiler.method("eventModel", listOf("Ljava/lang/Object;")).instructions()
    assertTrue(
        rowModelStub[0].opcode == Opcode.CHECK_CAST && rowModelStub[1].fieldRef()?.type == eventModel.type &&
            rowModelStub[2].opcode == Opcode.RETURN_OBJECT,
        "SpoilerFree.eventModel was not rewritten",
    )
    assertInserted(eventFilter, hookAt, 1)
    return filterType
}

internal fun FlashscoreRun.assertHideCompetitionInDialog() {
    // The dialog entry: the shared action list adds CompetitionFilter's toggle when its switch is on.
    assertTrue(
        spoiler.method("actions", listOf(SPOILER_FREE.removeSuffix(";") + "\$Row;")).instructions().any { insn ->
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let { it.definingClass == COMPETITION_FILTER && it.name == "TOGGLE" } == true
        },
        "SpoilerFree.actions() does not offer the competition entry",
    )
    assertHiddenCompetitionsAndCountries()
}

/** [filterType]: see [assertEventFilter]. */
internal fun FlashscoreRun.assertMainListFilter(filterType: String) {
    val competition = klass(COMPETITION_FILTER)
    // Hook B: the main screen's competition list. The fresh copy of the events passes CompetitionFilter.filterIndex
    // between its constructor and the one interface call that takes it.
    val indexMethods = appClasses.flatMap { c -> c.methods.filter { m -> m.implementation != null && LEAGUE_INDEX_LOG in m.strings() } }
    val index = indexMethods.single()
    val indexInsns = index.instructions()
    val indexAt = indexInsns.indices.single { indexInsns[it].calls(COMPETITION_FILTER, "filterIndex") }
    val indexCall = indexInsns[indexAt] as RegisterRangeInstruction
    val copyCall = indexInsns[indexAt - 1]
    val groupCall = indexInsns[indexAt + 1]
    assertTrue(
        indexCall.registerCount == 1 && copyCall.calls(ARRAY_LIST, "<init>") && copyCall.methodRef()!!.parameterTypes.size == 1 &&
            (copyCall as FiveRegisterInstruction).registerC == indexCall.startRegister && groupCall.opcode == Opcode.INVOKE_INTERFACE &&
            (groupCall as FiveRegisterInstruction).registerD == indexCall.startRegister,
        "CompetitionFilter.filterIndex does not sit between the copy of the events and the call that groups them",
    )
    assertInserted(index, indexAt, 1)


    // The filter's tab and "one competition" flag, and the match accessors.
    val tabStub = competition.method("filterTab", listOf("Ljava/lang/Object;")).instructions()
    assertTrue(
        klass(tabStub[1].fieldRef()!!.type).methods.any { m -> m.name == "<clinit>" && m.strings().containsAll(LIST_TABS) } && tabStub[2].opcode == Opcode.RETURN_OBJECT,
        "CompetitionFilter.filterTab does not read the list tab",
    )
    val oneLeagueStub = competition.method("filterOneLeague", listOf("Ljava/lang/Object;")).instructions()
    assertTrue(
        oneLeagueStub[1].opcode == Opcode.IGET_BOOLEAN && oneLeagueStub[1].fieldRef()?.definingClass == filterType && oneLeagueStub[2].opcode == Opcode.RETURN,
        "CompetitionFilter.filterOneLeague does not read the filter's flag",
    )
    val info = klass(MATCH_INFO)
    fun infoField(name: String, opcode: Opcode): String {
        val body = info.method(name, listOf("Ljava/lang/Object;")).instructions()
        assertTrue(
            body[0].opcode == Opcode.CHECK_CAST && body[1].opcode == opcode && body[1].fieldRef()?.definingClass == eventModel.type &&
                body[2].opcode == (if (opcode == Opcode.IGET) Opcode.RETURN else Opcode.RETURN_OBJECT),
            "MatchInfo.$name was not rewritten to read an event model field",
        )
        return body[1].fieldRef()!!.name
    }
    val intFields = listOf("stageType", "stage", "startSeconds").map { infoField(it, Opcode.IGET) }
    assertEquals(3, intFields.toSet().size, "MatchInfo's ids read the same field: $intFields")
    assertNotEquals(infoField("homeName", Opcode.IGET_OBJECT), infoField("awayName", Opcode.IGET_OBJECT), "both teams read one field")
    assertEquals(
        spoiler.method("stageType", listOf("Ljava/lang/Object;")).instructions()[1].fieldRef()!!.name, intFields[0],
        "MatchInfo and SpoilerFree read another stage type",
    )

    // The switches reach the lists and the dialog: legacy lists while a rule is on, the entries behind their ids.
    assertTrue(
        spoiler.method("legacyListsWanted", emptyList()).calls("Lapp/template/extension/flashscore/ListRules;", "first"),
        "legacyListsWanted ignores the list rules",
    )
    // Only show matches between two times: the rules read the two times like quiet hours do, and the filter asks for them.
    val rules = classes.single { it.type == "Lapp/template/extension/flashscore/ListRules;" }
    assertTrue(rules.methods.any { it.implementation != null && it.calls(QUIET_HOURS, "of") }, "ListRules never reads the start times")
    val filter = classes.single { it.type == "Lapp/template/extension/flashscore/CompetitionFilter;" }
    assertTrue(filter.methods.any { it.implementation != null && it.calls(rules.type, "hidesStart") }, "the list filter ignores the start times")
    assertTrue(
        spoiler.method("longPressWanted", emptyList()).calls("Lapp/template/extension/flashscore/MatchActions;", "wanted"),
        "longPressWanted ignores the copy and calendar entries",
    )
    val extensionStrings = classes.filter { it.type.startsWith("Lapp/template/extension/flashscore/") }
        .flatMap { c -> c.methods.filter { it.implementation != null }.flatMap { it.strings() } }.toSet()
    // The switch that turns the country list around is asked for by the list's id (assertCountryLists).
    for (feature in FLASHSCORE_OPT_IN_FEATURES - FLASHSCORE_QUIET_HOURS - ONLY_SHOW_COUNTRIES) assertTrue(feature.id in extensionStrings, "the extension never asks for ${feature.id}")
}

internal fun FlashscoreRun.assertQuietHours() {
    // Quiet hours: both methods start with QuietHours.active(id); off falls to the unchanged stock body.
    fun assertQuiet(method: Method, quiet: List<Opcode>) {
        val insns = method.instructions()
        assertTrue(
            insns[0].stringRef() == FLASHSCORE_QUIET_HOURS.id && insns[1].calls(QUIET_HOURS, "active") && insns[2].opcode == Opcode.MOVE_RESULT &&
                insns[3].opcode == Opcode.IF_EQZ && insns.drop(4).take(quiet.size).map { it.opcode } == quiet &&
                insns.indexOfInstruction(insns.branchTarget(3)) == 4 + quiet.size,
            "${method.definingClass}->${method.name} does not start with the quiet hours gate: ${insns.take(8).map { it.opcode }}",
        )
        assertInserted(method, 0, 4 + quiet.size)
    }
    val alertData = classByToString(ALERT_DATA_TO_STRING).type
    val post = appClasses.flatMap { it.methods }.single {
        it.implementation != null && it.returnType == "V" && it.params() == listOf("Landroid/content/Context;", alertData) && "android.permission.POST_NOTIFICATIONS" in it.strings()
    }
    assertQuiet(post, listOf(Opcode.RETURN_VOID))
    val voice = appClasses.flatMap { it.methods }.single {
        it.implementation != null && it.returnType == "Z" && it.params() == listOf("J", "Ljava/lang/String;") && VOICE_CHANNEL in it.strings()
    }
    assertQuiet(voice, listOf(Opcode.CONST_4, Opcode.RETURN))
    assertEquals(0, (voice.instructions()[4] as NarrowLiteralInstruction).narrowLiteral, "quiet hours let an alert be spoken")
}

internal fun FlashscoreRun.assertDateAndTimeTexts() {
    // 12-hour time and Date order: each formatter answers ClockText's text unless it is null.
    val stockTexts = dateTimeTexts(original.values.flatMap { c -> c.methods.filter { it.isDateTimeText() } })
    assertEquals(listOf(2, 2, 2), listOf(stockTexts.times, stockTexts.shortDates, stockTexts.longDates).map { it.size }, "formatters")
    for ((name, found) in listOf("time" to stockTexts.times, "shortDate" to stockTexts.shortDates, "longDate" to stockTexts.longDates)) {
        for (stock in found) {
            val method = klass(stock.definingClass).methods.single { it.name == stock.name && it.isDateTimeText() }
            val insns = method.instructions()
            val date = method.implementation!!.registerCount - 1
            val answer = (insns[2] as OneRegisterInstruction).registerA
            assertTrue(
                insns[0].opcode == Opcode.IGET_OBJECT && (insns[0] as TwoRegisterInstruction).registerB == date &&
                    insns[0].fieldRef()?.type == "Ljava/time/LocalDateTime;" && insns[1].calls(CLOCK_TEXT, name) &&
                    insns[2].opcode == Opcode.MOVE_RESULT_OBJECT && insns[3].opcode == Opcode.IF_EQZ && insns[4].opcode == Opcode.RETURN_OBJECT &&
                    (insns[4] as OneRegisterInstruction).registerA == answer && insns.indexOfInstruction(insns.branchTarget(3)) == 5,
                "${stock.definingClass}->${stock.name} does not ask ClockText.$name first",
            )
            assertInserted(method, 0, 5)
        }
    }
}

internal fun FlashscoreRun.assertLineupRatingsHidden() {
    // Hide line-up ratings: every rating passes LineupRatings.filter and keeps its register and type.
    fun assertRatings(type: String, labels: List<String?>) {
        val init = klass(type).methods.single { it.name == "<init>" && it.parameterTypes.isNotEmpty() }
        val insns = init.instructions()
        val hooks = insns.indices.filter { insns[it].calls(LINEUP_RATINGS, "filter") }
        assertEquals(labels.size, hooks.size, "$type: rating hooks")
        val seen = hooks.map { at ->
            val register = (insns[at] as RegisterRangeInstruction).startRegister
            val cast = insns[at + 2]
            assertTrue(
                (insns[at] as RegisterRangeInstruction).registerCount == 1 && insns[at + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                    (insns[at + 1] as OneRegisterInstruction).registerA == register && cast.opcode == Opcode.CHECK_CAST &&
                    (cast as OneRegisterInstruction).registerA == register,
                "$type: the filtered rating does not go back to v$register",
            )
            val castType = ((cast as ReferenceInstruction).reference as TypeReference).type
            if (at == 0) {
                assertTrue(register == init.implementation!!.registerCount - 1 && castType == init.params().last(), "$type: not the rating parameter")
                null
            } else {
                val read = insns[at - 1]
                assertTrue(read.opcode == Opcode.IGET_OBJECT && (read as OneRegisterInstruction).registerA == register && read.fieldRef()!!.type == castType, "$type: no rating read before the hook")
                val labelsOfOwner = klass(read.fieldRef()!!.definingClass).methods.single { it.name == "toString" && it.parameterTypes.isEmpty() }.strings()
                labels.filterNotNull().single { it in labelsOfOwner }
            }
        }
        assertEquals(labels.toSet(), seen.toSet(), "$type: ratings")
        assertEquals(stockOf(init).instructions().size + 3 * hooks.size, insns.size, "$type: only the hooks were added")
    }
    assertRatings(LINEUP_ROW, listOf(null))
    assertRatings(LINEUP_FIELD_PLAYER, listOf(RATING_VALUE))
    assertRatings(LINEUP_FIELD_AVERAGE, listOf(AVERAGE_RATING_VALUE))
    assertRatings(LINEUP_SUBSTITUTIONS, listOf(RATING_INPUT, AVERAGE_RATING_VALUE))
}

internal fun FlashscoreRun.assertSeparateAlertTypes() {
    val alertData = classByToString(ALERT_DATA_TO_STRING).type
    // Separate alert types: the alert builder notes the config first and filters the channel id right before it
    // creates the alert data; App.onCreate prepares the channels before it returns.
    val configType = classByToString(CONFIG_TO_STRING).type
    val (builder, createAt) = alertBuilders(appClasses, configType, alertData).single()
    val builderInsns = builder.instructions()
    val begin = builderInsns[0]
    val create = builderInsns[createAt] as RegisterRangeInstruction
    val channelCall = builderInsns[createAt - 2]
    assertTrue(
        begin.calls(ALERT_CHANNELS, "begin") && (begin as RegisterRangeInstruction).startRegister == builder.implementation!!.registerCount - 2 && begin.registerCount == 1,
        "the alert builder does not start with AlertChannels.begin(config)",
    )
    assertTrue(
        channelCall.calls(ALERT_CHANNELS, "channel") && (channelCall as RegisterRangeInstruction).startRegister == create.startRegister + 1 &&
            channelCall.registerCount == 1 && builderInsns[createAt - 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
            (builderInsns[createAt - 1] as OneRegisterInstruction).registerA == create.startRegister + 1 &&
            (builderInsns[createAt] as ReferenceInstruction).let { (it.reference as MethodReference).parameterTypes.first().toString() == "Ljava/lang/String;" },
        "the alert's channel id does not go through AlertChannels.channel",
    )
    assertEquals(stockOf(builder).instructions().size + 3, builderInsns.size, "the alert builder gains 3 instructions")
    val typeStub = klass(ALERT_CHANNELS).method("alertType", listOf("Ljava/lang/Object;")).instructions()
    assertTrue(typeStub[1].opcode == Opcode.IGET && typeStub[1].fieldRef()?.definingClass == configType && typeStub[2].opcode == Opcode.RETURN, "AlertChannels.alertType was not rewritten")
    val appStart = klass("Leu/livesport/LiveSport_cz/App;").method("onCreate", emptyList()).instructions()
    assertTrue(
        appStart.indices.filter { appStart[it].opcode == Opcode.RETURN_VOID }.let { ends -> ends.isNotEmpty() && ends.all { appStart[it - 1].calls(ALERT_CHANNELS, "prepare") } },
        "App.onCreate does not prepare the alert channels before it returns",
    )
}

/**
 * Hide news with chosen words (2026-12-27): the four places where the app has collected its articles hand their list to
 * NewsWords.keep and go on with the answer in the same register; NewsWords.title knows the four article classes.
 */
internal fun FlashscoreRun.assertNewsWords() {
    fun Instruction.creates(type: String) = opcode == Opcode.NEW_INSTANCE && (this as ReferenceInstruction).reference.toString() == type
    val hooked = appClasses.flatMap { it.methods }.filter { it.implementation != null && it.calls(NEWS_WORDS, "keep") }
    val article = classByToString(SECTION_ARTICLE)
    val matchNews = classByToString(MATCH_NEWS)
    val section = hooked.single { m -> m.instructions().any { it.creates(article.type) } }
    val getters = listOf(TRENDING_ARTICLES, RELATED_ARTICLES).map { text -> hooked.single { it.definingClass == classByToString(text).type } }
    val matchPage = hooked.single { m -> m.instructions().any { it.creates(MATCH_NEWS_VIEW) } }
    assertEquals(4, hooked.size, "methods that ask NewsWords: ${hooked.map { "${it.definingClass}->${it.name}" }}")

    for (method in listOf(section, matchPage) + getters) {
        val label = "${method.definingClass}->${method.name}"
        val insns = method.instructions()
        val at = insns.indices.single { insns[it].calls(NEWS_WORDS, "keep") }
        val register = (insns[at] as RegisterRangeInstruction).let { assertEquals(1, it.registerCount, label); it.startRegister }
        assertTrue(insns[at + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (insns[at + 1] as OneRegisterInstruction).registerA == register, "$label: the kept list goes to another register")
        if (method === section) {
            assertTrue(insns[at + 2].opcode == Opcode.CHECK_CAST && (insns[at + 2] as OneRegisterInstruction).registerA == register &&
                (insns[at + 2] as ReferenceInstruction).reference.toString() == ARRAY_LIST, "$label: no ArrayList for the section")
            val store = insns[at + 3] as FiveRegisterInstruction
            assertTrue(insns[at + 3].methodRef()?.let { it.name == "<init>" && it.definingClass == method.returnType } == true && store.registerE == register, "$label: the section does not get the kept list")
            assertInserted(method, at, 3)
        } else {
            val read = insns[at - 1]
            val list = read.fieldRef()
            assertTrue(read.opcode == Opcode.IGET_OBJECT && (read as TwoRegisterInstruction).registerA == register &&
                list?.definingClass == (if (method === matchPage) matchNews.type else method.definingClass), "$label: not right after the articles are read")
            assertInserted(method, at, 2)
        }
    }

    // The app itself drops a section without articles, and shows no trending or related block without one.
    val collector = original.values.flatMap { it.methods }.filter { it.implementation != null }.single { it.calls(section.definingClass, section.name) && it.definingClass != section.definingClass }
    val collected = collector.instructions().let { code -> code.drop(code.indexOfFirst { it.calls(section.definingClass, section.name) }) }
    assertTrue(collected.withIndex().any { (i, insn) -> insn.fieldRef()?.definingClass == section.returnType && collected[i + 1].methodRef()?.name == "isEmpty" }, "sections without articles stay")
    for (getter in getters) {
        val block = original.values.flatMap { it.methods }.filter { it.implementation != null }.single { it.calls(getter.definingClass, getter.name) }.instructions()
        val asked = block.indexOfFirst { it.calls(getter.definingClass, getter.name) }
        assertTrue(block.drop(asked).take(4).any { it.methodRef()?.name == "isEmpty" }, "${getter.definingClass}: the block does not ask whether it is empty")
    }

    val title = klass(NEWS_WORDS).methods.single { it.name == "title" }.instructions()
    val known = title.filter { it.opcode == Opcode.IGET_OBJECT }.map { it.fieldRef()!! }
    assertEquals(4, known.map { it.definingClass }.toSet().size, "article classes NewsWords.title knows")
    assertTrue(known.map { it.definingClass }.containsAll(listOf(article.type, classByToString(MATCH_NEWS_ITEM).type)), "NewsWords.title misses a list")
    for (field in known) {
        assertEquals("Ljava/lang/String;", field.type, "a title is text")
        // The id comes first in all four texts and the title second.
        val texts = original.getValue(field.definingClass).methods.single { it.name == "toString" }.instructions().mapNotNull { it.fieldRef()?.name }
        assertEquals(field.name, texts[1], "${field.definingClass}: the title")
    }
}
