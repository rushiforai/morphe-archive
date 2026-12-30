package app.template.patches.fotmob.models

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * Patch-time resolution of FotMob's R8-renamed model fields (243: com.fotmob.models.* keep their
 * class names, their fields became a, b, c ...). Nothing here trusts a letter: every field is found
 * from something R8 keeps, and a field with no candidate or several throws a PatchException (never a
 * silent fallback), because Spoiler-free hides scores only if these names are right.
 *
 *  - by type: the only instance field of a type on the class (Match.league, Match status, ...);
 *  - by toString label: Kotlin data classes keep their toString text ("Match(id:", ",homeTeam:"), and
 *    the value appended right after a label is the field ([toStringFields]); R8 outlines most of
 *    those toStrings into helper methods, which are replayed with the call's arguments bound;
 *  - by shape or call site for the few fields neither covers (League.parentId, countryName, ...).
 *
 * The resolvers work on dexlib2 ClassDefs through [ModelSource], not on the patch context, so a test
 * can hand them any class.
 */

/** Where the resolvers look classes up: [classOrNull] by type, [eachClass] over the whole dex. */
internal class ModelSource(
    val classOrNull: (String) -> ClassDef?,
    val eachClass: ((ClassDef) -> Unit) -> Unit,
) {
    fun cls(type: String): ClassDef = classOrNull(type) ?: throw PatchException("$type is not in the app")

    fun method(ref: MethodReference): Method? = classOrNull(ref.definingClass)?.methods?.firstOrNull {
        it.name == ref.name && it.returnType == ref.returnType &&
            it.parameterTypes.map(CharSequence::toString) == ref.parameterTypes.map(CharSequence::toString)
    }
}

private val FieldReference.smali get() = "$definingClass->$name:$type"

private fun ClassDef.instanceFields() = fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }

/** The one instance field of [this] with exactly [type]; none or several throws. */
internal fun ClassDef.fieldOfType(type: String): FieldReference {
    val found = instanceFields().filter { it.type == type }
    return found.singleOrNull()
        ?: throw PatchException("${this.type}: ${found.size} instance fields of type $type, expected one")
}

// -------------------------------------------------------------------------------------------------
// toString replay
// -------------------------------------------------------------------------------------------------

internal sealed interface Emitted
internal data class Text(val value: String) : Emitted
internal data class Value(val field: FieldReference) : Emitted
internal object Opaque : Emitted

private const val STRING_BUILDER = "Ljava/lang/StringBuilder;"
private const val MAX_DEPTH = 3

private fun Instruction.isBranch() = opcode.key().let {
    it.startsWith("IF_") || it.startsWith("GOTO") || it.endsWith("_SWITCH") || it == "THROW"
}

private fun Instruction.invokeRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> throw PatchException("not an invoke: $opcode")
}

private fun isGetOpcode(op: Opcode) = op == Opcode.IGET || op == Opcode.IGET_OBJECT || op == Opcode.IGET_BOOLEAN ||
    op == Opcode.IGET_WIDE || op == Opcode.IGET_BYTE || op == Opcode.IGET_CHAR || op == Opcode.IGET_SHORT

/**
 * Replays [method] (a straight-line toString or one of its outlined helpers) with the registers of
 * its parameters bound to [args] and returns what it appends to a StringBuilder, in order: the label
 * strings ([Text]) and the fields of [owner] ([Value]). Anything it cannot follow throws: a branch,
 * or a call that gets a label or a field but is neither StringBuilder nor a method of the app.
 */
private fun replay(
    owner: String,
    method: Method,
    args: List<Emitted>,
    source: ModelSource,
    depth: Int,
): List<Emitted> {
    val where = "${method.definingClass}->${method.name}"
    if (depth > MAX_DEPTH) throw PatchException("$where: toString helpers nest deeper than $MAX_DEPTH")
    val impl = method.implementation ?: throw PatchException("$where has no body")
    val words = method.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    val registers = HashMap<Int, Emitted>()
    val base = impl.registerCount - words
    args.forEachIndexed { i, value -> registers[base + i] = value }

    val out = mutableListOf<Emitted>()
    for (insn in impl.instructions) {
        val op = insn.opcode
        when {
            insn.isBranch() -> throw PatchException("$where: not straight-line ($op)")
            op == Opcode.CONST_STRING || op == Opcode.CONST_STRING_JUMBO ->
                registers[(insn as OneRegisterInstruction).registerA] =
                    Text(((insn as ReferenceInstruction).reference as StringReference).string)
            isGetOpcode(op) -> {
                val field = (insn as ReferenceInstruction).reference as FieldReference
                registers[(insn as TwoRegisterInstruction).registerA] =
                    if (field.definingClass == owner) Value(field) else Opaque
            }
            op == Opcode.MOVE || op == Opcode.MOVE_OBJECT || op == Opcode.MOVE_FROM16 || op == Opcode.MOVE_OBJECT_FROM16 -> {
                val move = insn as TwoRegisterInstruction
                registers[move.registerA] = registers[move.registerB] ?: Opaque
            }
            op.key().startsWith("INVOKE_") -> {
                val ref = (insn as ReferenceInstruction).reference as MethodReference
                val values = insn.invokeRegisters().map { registers[it] ?: Opaque }
                if (ref.definingClass == STRING_BUILDER) {
                    val appended = ref.name == "append" || (ref.name == "<init>" && ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;"))
                    if (appended) out += values[1]
                } else {
                    val instance = op.key().let { !it.startsWith("INVOKE_STATIC") }
                    val interesting = values.drop(if (instance) 1 else 0).any { it is Text || it is Value }
                    if (interesting) {
                        val helper = source.method(ref)
                            ?: throw PatchException("$where: ${ref.definingClass}->${ref.name} gets a label or a field but is not an app method")
                        out += replay(owner, helper, values, source, depth + 1)
                    }
                }
            }
            op.key().startsWith("MOVE_RESULT") -> registers[(insn as OneRegisterInstruction).registerA] = Opaque
            op.setsRegister() && insn is OneRegisterInstruction -> registers[insn.registerA] = Opaque
        }
    }
    return out
}

/** What [owner]'s toString appends, in order (labels and its own fields). */
internal fun toStringEmitted(owner: ClassDef, source: ModelSource): List<Emitted> {
    val toString = owner.methods.singleOrNull {
        it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    } ?: throw PatchException("${owner.type}: no single toString")
    return replay(owner.type, toString, listOf(Opaque), source, 0)
}

/**
 * The field [owner]'s toString appends right after the label [label] (exactly one occurrence, followed
 * directly by one of the class's own fields).
 */
internal fun toStringField(owner: ClassDef, label: String, source: ModelSource): FieldReference {
    val emitted = toStringEmitted(owner, source)
    val at = emitted.indices.filter { (emitted[it] as? Text)?.value == label }
    if (at.size != 1) {
        throw PatchException("${owner.type}: toString has the label \"$label\" ${at.size} times, expected once; it appends $emitted; toString opcodes ${
            owner.methods.single { it.name == "toString" }.implementation?.instructions?.take(12)?.map { it.opcode.key() }
        }")
    }
    val next = emitted.getOrNull(at.single() + 1)
    return (next as? Value)?.field
        ?: throw PatchException("${owner.type}: no field follows the toString label \"$label\" (got $next)")
}

// -------------------------------------------------------------------------------------------------
// The models
// -------------------------------------------------------------------------------------------------

internal const val T_MATCH = "Lcom/fotmob/models/Match;"
internal const val T_MATCH_STATUS = "Lcom/fotmob/models/Match\$MatchStatus;"
internal const val T_AGGREGATE_STATUS = "Lcom/fotmob/models/Match\$AggregateStatus;"
internal const val T_LEAGUE = "Lcom/fotmob/models/League;"
internal const val T_TEAM = "Lcom/fotmob/models/Team;"
internal const val T_LEAGUE_TABLE = "Lcom/fotmob/models/LeagueTable;"
internal const val T_TABLE = "Lcom/fotmob/models/Table;"
internal const val T_LEAGUE_MATCHES = "Lcom/fotmob/models/LeagueMatches;"
internal const val T_LIVE_MATCHES = "Lcom/fotmob/models/LiveMatches;"
internal const val T_LOCALIZED_NAME = "Lcom/fotmob/models/LocalizedName;"
internal const val T_VENUE = "Lcom/fotmob/models/Venue;"
private const val SEARCH = "Lcom/fotmob/models/search/"
private const val T_LOCALIZATION_MAP = "Lcom/fotmob/models/LocalizationMap;"
private const val T_FIFA_COUNTRIES = "Lcom/fotmob/models/FIFACountries;"

/** The extension's FotMobModels key ("League.id") to the field R8 named. */
internal typealias ResolvedNames = LinkedHashMap<String, String>

private fun ResolvedNames.put(key: String, field: FieldReference, expectedType: String? = null) {
    if (expectedType != null && field.type != expectedType) {
        throw PatchException("$key resolved to ${field.smali}, expected type $expectedType")
    }
    if (containsKey(key)) throw PatchException("$key resolved twice")
    this[key] = field.name
}

/** Fails when two keys of the same class resolved to one field (a resolver pointed at the wrong one). */
private fun ResolvedNames.requireDistinct(prefix: String) {
    val byName = entries.filter { it.key.startsWith("$prefix.") }.groupBy { it.value }
    byName.values.firstOrNull { it.size > 1 }?.let { clash ->
        throw PatchException("${clash.map { it.key }} all resolved to the field ${clash.first().value}")
    }
}

/** The fields Spoiler-free's checks read: Match.id/league/status/aggregate status and League.id/parentId. */
internal fun resolveSpoilerFields(source: ModelSource): ResolvedNames {
    val names = ResolvedNames()
    val match = source.cls(T_MATCH)
    names.put("Match.id", toStringField(match, "Match(id:", source), "Ljava/lang/String;")
    names.put("Match.league", match.fieldOfType(T_LEAGUE))
    names.put("Match.StatusOfMatch", match.fieldOfType(T_MATCH_STATUS))
    names.put("Match.StatusAggregate", match.fieldOfType(T_AGGREGATE_STATUS))
    val league = source.cls(T_LEAGUE)
    val leagueId = toStringField(league, "League(id:", source)
    names.put("League.id", leagueId, "I")
    names.put("League.parentId", leagueParentId(league, leagueId), "I")
    // 2026-12-15: the kickoff of a marked match (kept with the mark for "Keep final scores hidden" on
    // league tables) and the league table's id, sub-table list and two extra Table fields.
    names.put("Match.matchDate", toStringField(match, ",matchDateEx:", source), "Ljava/util/Date;")
    val table = source.cls(T_LEAGUE_TABLE)
    names.put("LeagueTable.id", toStringField(table, "', id=", source), "I")
    names.put("LeagueTable.tables", table.fieldOfType("Ljava/util/List;"))
    // The two extra Table fields (standings the parser builds next to the sub-table list) get the same
    // treatment, so which one is "1" does not matter: they are taken in field order, one helper each.
    val extra = table.instanceFields().filter { it.type == T_TABLE }.sortedBy { it.name }
    if (extra.size != 2) throw PatchException("$T_LEAGUE_TABLE: ${extra.size} Table fields, expected two")
    names.put("LeagueTable.table1", extra[0])
    names.put("LeagueTable.table2", extra[1])
    names.requireDistinct("Match")
    names.requireDistinct("League")
    names.requireDistinct("LeagueTable")
    return names
}

/**
 * League.parentId: the instance ()I method that reads one int field, returns it when it is positive
 * and otherwise returns [id] (242's League.n(): the stage's competition id, else its own).
 */
internal fun leagueParentId(league: ClassDef, id: FieldReference): FieldReference {
    val candidates = league.methods.filter { m ->
        m.returnType == "I" && m.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.implementation?.instructions?.map { it.opcode }?.toList() ==
            listOf(Opcode.IGET, Opcode.IF_LEZ, Opcode.RETURN, Opcode.IGET, Opcode.RETURN)
    }.mapNotNull { m ->
        val insns = m.implementation!!.instructions.toList()
        val first = (insns[0] as ReferenceInstruction).reference as FieldReference
        val second = (insns[3] as ReferenceInstruction).reference as FieldReference
        first.takeIf { second.name == id.name && first.name != id.name }
    }
    return candidates.singleOrNull()
        ?: throw PatchException("${league.type}: ${candidates.size} parent id getters (iget X; if-lez; return X; iget id; return), expected one")
}

/** The fields and getters the list filters read (countries, competitions, competition types and names, finished matches). */
internal fun resolveFilterFields(source: ModelSource): ResolvedNames {
    val names = ResolvedNames()
    val match = source.cls(T_MATCH)
    names.put("Match.HomeTeam", toStringField(match, ",homeTeam:", source), T_TEAM)
    names.put("Match.AwayTeam", toStringField(match, ",awayTeam:", source), T_TEAM)
    names.put("Match.StatusOfMatch", match.fieldOfType(T_MATCH_STATUS))
    names.put("Match.matchDate", toStringField(match, ",matchDateEx:", source), "Ljava/util/Date;")
    names.requireDistinct("Match")

    val team = source.cls(T_TEAM)
    names.put("Team.id", toStringField(team, "', ID=", source), "I")
    names.put("Team.gender", toStringField(team, ", gender=", source), "Ljava/lang/String;")

    val league = source.cls(T_LEAGUE)
    val leagueId = toStringField(league, "League(id:", source)
    names.put("League.id", leagueId, "I")
    names.put("League.parentId", leagueParentId(league, leagueId), "I")
    val rawCountryCode = toStringField(league, ",countryCode:", source)
    names.put("League.rawCountryCode", rawCountryCode, "Ljava/lang/String;")
    val name = toStringField(league, ",name:", source)
    names.put("League.nameNoLocalization", name, "Ljava/lang/String;")
    names.put("League.female", toStringField(league, ",female:", source), "Z")
    val shown = shownNames(league)
    names.put("League.parentName", shown.otherThan(name).stock, "Ljava/lang/String;")
    names.put("League.countryName", leagueCountryName(source, league, rawCountryCode), "Ljava/lang/String;")
    names.put("League.isSuggested", leagueIsSuggested(league), "Z")
    names.requireDistinct("League")
    names["League.shownName"] = shown.of(name).getter.name
    names["League.shownParentName"] = shown.otherThan(name).getter.name
    names["LocalizedName.shown"] = shown.of(name).localized.name

    val leagueMatches = source.cls(T_LEAGUE_MATCHES)
    names.put("LeagueMatches.league", leagueMatches.fieldOfType(T_LEAGUE))
    names.put("LeagueMatches.Matches", leagueMatches.fieldOfType("Ljava/util/List;"))
    names.put("LeagueMatches.sortPriority", leagueMatches.fieldOfType("I"))
    names.requireDistinct("LeagueMatches")
    names.put("LiveMatches.leagueMatches", source.cls(T_LIVE_MATCHES).fieldOfType("Ljava/util/List;"))

    names.put("LeagueSuggestions.leagues", source.cls("${SEARCH}LeagueSuggestions;").fieldOfType("Ljava/util/List;"))
    names.put("TeamSuggestions.teams", source.cls("${SEARCH}TeamSuggestions;").fieldOfType("Ljava/util/List;"))
    names.put("MatchSuggestions.matches", source.cls("${SEARCH}MatchSuggestions;").fieldOfType("Ljava/util/List;"))
    for (hit in listOf("LeagueSuggestion", "TeamSuggestion")) {
        val cls = source.cls("$SEARCH$hit;")
        names.put("$hit.nameAndId", toStringField(cls, ", nameAndId=", source), "Ljava/lang/String;")
        names.put("$hit.payload", toStringField(cls, ", payload=", source))
    }
    names.put("LeagueSuggestion.translatedName", toStringField(source.cls("${SEARCH}LeagueSuggestion;"), ", translatedName=", source), T_LOCALIZED_NAME)
    names.put("TeamSuggestion.translatedLeagueName", toStringField(source.cls("${SEARCH}TeamSuggestion;"), ", translatedLeagueName=", source), T_LOCALIZED_NAME)
    names.put("MatchSuggestion.payload", toStringField(source.cls("${SEARCH}MatchSuggestion;"), ", payload=", source))
    names.put("LeagueSuggestionPayload.countryCode", source.cls("${SEARCH}LeagueSuggestionPayload;").fieldOfType("Ljava/lang/String;"))
    names.put("TeamSuggestionPayload.leagueId", toStringField(source.cls("${SEARCH}TeamSuggestionPayload;"), ", leagueId=", source), "Ljava/lang/String;")
    names.put("TeamSuggestionPayload.leagueName", toStringField(source.cls("${SEARCH}TeamSuggestionPayload;"), "TeamSuggestionPayload(leagueName=", source), "Ljava/lang/String;")
    names.requireDistinct("TeamSuggestionPayload")
    val matchPayload = source.cls("${SEARCH}MatchSuggestionPayload;")
    names.put("MatchSuggestionPayload.leagueId", toStringField(matchPayload, ", leagueId=", source), "Ljava/lang/String;")
    names.put("MatchSuggestionPayload.homeTeamId", toStringField(matchPayload, ", homeTeamId=", source), "Ljava/lang/String;")
    names.put("MatchSuggestionPayload.awayTeamId", toStringField(matchPayload, ", awayTeamId=", source), "Ljava/lang/String;")
    names.put("MatchSuggestionPayload.leagueName", toStringField(matchPayload, ", leagueName=", source), "Ljava/lang/String;")
    names.put("MatchSuggestionPayload.translatedLeagueName", toStringField(matchPayload, ", translatedLeagueName=", source), T_LOCALIZED_NAME)
    names.requireDistinct("MatchSuggestionPayload")
    return names
}

/** The fields and getters "Copy match details" reads (2026-12-24). */
internal fun resolveCopyNames(source: ModelSource): ResolvedNames {
    val names = ResolvedNames()
    val match = source.cls(T_MATCH)
    names.put("Match.id", toStringField(match, "Match(id:", source), "Ljava/lang/String;")
    names.put("Match.HomeTeam", toStringField(match, ",homeTeam:", source), T_TEAM)
    names.put("Match.AwayTeam", toStringField(match, ",awayTeam:", source), T_TEAM)
    names.put("Match.homeScore", toStringField(match, ",homeScore:", source), "I")
    names.put("Match.awayScore", toStringField(match, ",awayScore:", source), "I")
    names.put("Match.league", match.fieldOfType(T_LEAGUE))
    names.put("Match.StatusOfMatch", match.fieldOfType(T_MATCH_STATUS))
    names.put("Match.matchDate", toStringField(match, ",matchDateEx:", source), "Ljava/util/Date;")
    names.put("Match.venue", match.fieldOfType(T_VENUE))
    names.requireDistinct("Match")
    names.put("Venue.name", toStringField(source.cls(T_VENUE), "Venue(name=", source), "Ljava/lang/String;")
    val league = source.cls(T_LEAGUE)
    names["League.shownName"] = shownNames(league).of(toStringField(league, ",name:", source)).getter.name
    names["Team.shownName"] = teamShownName(source.cls(T_TEAM), toStringField(source.cls(T_TEAM), "Team{Name='", source)).name
    return names
}

private const val T_STAT_COLOURS = "Lcom/fotmob/android/feature/match/model/MatchTeamColors;"
private const val T_NUMBER_FORMAT = "Ljava/text/NumberFormat;"
private const val T_NUMBER = "Ljava/lang/Number;"
private const val T_LIST = "Ljava/util/List;"

/** The one class whose toString starts with [label] (outlined or not, the label is a string of that method). */
private fun ModelSource.classWithToString(label: String): ClassDef {
    val found = mutableListOf<ClassDef>()
    eachClass { cls ->
        val names = cls.methods.any { method ->
            method.name == "toString" && method.parameterTypes.isEmpty() && method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == label
            } == true
        }
        if (names) found += cls
    }
    return found.singleOrNull() ?: throw PatchException("${found.size} classes with the toString \"$label\", expected one")
}

/**
 * The fields of [owner] that its only constructor starting with the parameters [types] fills from them, in their order
 * (each parameter is stored directly).
 */
internal fun constructorFields(owner: ClassDef, types: List<String>): List<FieldReference> {
    val constructor = owner.methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.take(types.size).map(CharSequence::toString) == types
    } ?: throw PatchException("${owner.type}: no single constructor that starts with $types")
    if (types.any { it == "J" || it == "D" }) throw PatchException("${owner.type}: wide parameters are not supported")
    val code = constructor.implementation!!
    val first = code.registerCount - constructor.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    return types.indices.map { parameter ->
        code.instructions.filter {
            it.opcode.key().startsWith("IPUT") && (it as TwoRegisterInstruction).registerA == first + parameter
        }.map { (it as ReferenceInstruction).reference as FieldReference }.singleOrNull()
            ?.takeIf { it.definingClass == owner.type && it.type == types[parameter] }
            ?: throw PatchException("${owner.type}: the constructor's parameter $parameter is not stored in one field")
    }
}

/**
 * What "Copy match statistics" reads (2026-12-26): a match's id, teams, score and status, and the rows of the Stats tab.
 * Three row classes keep their toString; the possession row has none and is the one row class with two floats, a number
 * format and the teams' colours, whose constructor takes title, home and away in that order.
 */
internal fun resolveStatisticsNames(source: ModelSource): ResolvedNames {
    val names = ResolvedNames()
    val copied = resolveCopyNames(source)
    for (key in listOf("Match.id", "Match.HomeTeam", "Match.AwayTeam", "Match.homeScore", "Match.awayScore", "Match.StatusOfMatch", "Team.shownName")) {
        names[key] = copied.getValue(key)
    }
    fun type(key: String, cls: ClassDef) {
        names["$key.class"] = cls.type.removeSurrounding("L", ";").replace('/', '.')
    }

    val row = source.classWithToString("StatItem(statTitle=")
    type("StatRow", row)
    names.put("StatRow.title", toStringField(row, "StatItem(statTitle=", source), "I")
    names.put("StatRow.home", toStringField(row, ", homeTeamStat=", source), T_NUMBER)
    names.put("StatRow.away", toStringField(row, ", awayTeamStat=", source), T_NUMBER)
    names.put("StatRow.format", row.fieldOfType(T_NUMBER_FORMAT))
    names.put("StatRow.words", row.fieldOfType("Lkotlin/jvm/functions/Function1;"))
    names.requireDistinct("StatRow")

    val pair = source.classWithToString("MultiValueStatItem(statTitle=")
    type("PairRow", pair)
    names.put("PairRow.title", toStringField(pair, "MultiValueStatItem(statTitle=", source), "I")
    names.put("PairRow.home", toStringField(pair, ", homeTeamValues=", source), T_LIST)
    names.put("PairRow.away", toStringField(pair, ", awayTeamValues=", source), T_LIST)
    names.requireDistinct("PairRow")
    names["PairRow.text"] = pair.methods.filter {
        it.returnType == "Ljava/lang/String;" && it.parameterTypes.map(CharSequence::toString) == listOf(T_LIST) && !AccessFlags.STATIC.isSet(it.accessFlags)
    }.singleOrNull()?.name ?: throw PatchException("${pair.type}: no single (List)String, the text of its values")

    val possession = mutableListOf<ClassDef>()
    source.eachClass { cls ->
        if (cls.superclass == row.superclass) {
            val types = cls.instanceFields().map { it.type }
            if (types.count { it == "F" } == 2 && types.count { it == "I" } == 1 && T_NUMBER_FORMAT in types && T_STAT_COLOURS in types) possession += cls
        }
    }
    val share = possession.singleOrNull() ?: throw PatchException("${possession.size} possession rows, expected one")
    type("PossessionRow", share)
    val (title, home, away, format) = constructorFields(share, listOf("I", "F", "F", T_NUMBER_FORMAT))
    names.put("PossessionRow.title", title)
    names.put("PossessionRow.home", home)
    names.put("PossessionRow.away", away)
    names.put("PossessionRow.format", format)
    names.requireDistinct("PossessionRow")

    val header = source.classWithToString("GenericCardHeaderItem(text=")
    type("HeaderRow", header)
    names.put("HeaderRow.text", toStringField(header, "GenericCardHeaderItem(text=", source), "Ljava/lang/String;")
    names.put("HeaderRow.id", header.fieldOfType("Ljava/lang/Integer;"))
    return names
}

/** A getter that answers with a LocalizedName's text and else with the [stock] name: [localized] is what it asks the LocalizedName. */
internal class ShownName(val getter: Method, val stock: FieldReference, val localized: MethodReference)

private fun List<ShownName>.of(name: FieldReference) = single { it.stock.name == name.name }
private fun List<ShownName>.otherThan(name: FieldReference) = single { it.stock.name != name.name }

/**
 * League's two such getters: of its own name and of its parent's. Each is an instance ()String that reads one
 * String and one LocalizedName field of League and asks that LocalizedName for its text (the country name getter
 * reads two Strings). Both must ask it the same way.
 */
internal fun shownNames(league: ClassDef): List<ShownName> {
    val found = league.methods.filter {
        it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
    }.mapNotNull { method ->
        val references = method.implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference }?.toList() ?: return@mapNotNull null
        val fields = references.filterIsInstance<FieldReference>().filter { it.definingClass == league.type }.distinctBy { it.name }
        val asked = references.filterIsInstance<MethodReference>().filter { it.definingClass == T_LOCALIZED_NAME }.distinctBy { it.name }
        if (fields.map { it.type }.sorted() != listOf(T_LOCALIZED_NAME, "Ljava/lang/String;").sorted() || asked.size != 1) return@mapNotNull null
        ShownName(method, fields.single { it.type == "Ljava/lang/String;" }, asked.single())
    }
    if (found.size != 2 || found[0].stock.name == found[1].stock.name || found[0].localized.name != found[1].localized.name) {
        throw PatchException("${league.type}: expected a shown name getter for the league and one for its parent, got ${
            found.map { "${it.getter.name}(${it.stock.name}, ${it.localized.name})" }
        }")
    }
    return found
}

/** Team's (boolean short, boolean markWomen)String: the only instance method of that shape, and it falls back to [name]. */
internal fun teamShownName(team: ClassDef, name: FieldReference): Method {
    val found = team.methods.filter {
        it.returnType == "Ljava/lang/String;" && it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z") &&
            !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    return found.singleOrNull()?.takeIf { method ->
        method.implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == name.name } == true
    } ?: throw PatchException("${team.type}: ${found.size} (ZZ)String getters, expected one that reads the name")
}

/**
 * League.countryName: the second argument of `LocalizationMap.a(String, String)` whose first argument
 * is [rawCountryCode] (the localized country lookup). Both arguments are found as the nearest
 * preceding League field read into their registers; every call site must agree.
 */
internal fun leagueCountryName(source: ModelSource, league: ClassDef, rawCountryCode: FieldReference): FieldReference {
    val found = mutableSetOf<String>()
    source.eachClass { cls ->
        for (method in cls.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            for ((index, insn) in insns.withIndex()) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (insn.opcode != Opcode.INVOKE_STATIC || ref.definingClass != T_LOCALIZATION_MAP ||
                    ref.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Ljava/lang/String;")
                ) continue
                val args = insn.invokeRegisters()
                fun leagueFieldInto(register: Int): FieldReference? {
                    val write = (index - 1 downTo 0).firstOrNull { i ->
                        val candidate = insns[i]
                        candidate.opcode.setsRegister() && candidate is OneRegisterInstruction && candidate.registerA == register
                    } ?: return null
                    val candidate = insns[write]
                    if (!isGetOpcode(candidate.opcode)) return null
                    return ((candidate as ReferenceInstruction).reference as FieldReference).takeIf { it.definingClass == league.type }
                }
                val first = leagueFieldInto(args[0]) ?: continue
                val second = leagueFieldInto(args[1]) ?: continue
                if (first.name == rawCountryCode.name) found += second.name
            }
        }
    }
    if (found.size == 1) return league.instanceFields().single { it.name == found.single() }
    if (found.size > 1) {
        throw PatchException("${league.type}: ${found.size} country name fields passed to LocalizationMap.a with the country code, expected one ($found)")
    }

    // 245: LocalizationMap is gone. The country name is League.f, read by the single ()String getter
    // that falls back through FIFACountries.a(countryCode). The other String field read there is the
    // raw country code; keep the model key a String (q.a() would change the key type).
    val getter = league.methods.singleOrNull { method ->
        method.returnType == "Ljava/lang/String;" &&
            method.parameterTypes.isEmpty() &&
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ref?.definingClass == T_FIFA_COUNTRIES &&
                    ref.name == "a" &&
                    ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                    ref.returnType == "Ljava/lang/String;"
            } == true
    } ?: throw PatchException("${league.type}: no single country-name getter calling FIFACountries.a")
    val reads = getter.implementation!!.instructions.mapNotNull { insn ->
        if (insn.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
        ((insn as ReferenceInstruction).reference as FieldReference)
            .takeIf { it.definingClass == league.type && it.type == "Ljava/lang/String;" }
    }.distinctBy { it.name }
    if (reads.size != 2 || reads.none { it.name == rawCountryCode.name }) {
        throw PatchException("${league.type}: country-name getter reads ${reads.map { it.name }}")
    }
    return league.instanceFields().single { it.name == reads.single { read -> read.name != rawCountryCode.name }.name }
}

/**
 * League.isSuggested has no label or getter of its own in 243, so it is found by position: 242's
 * constructor stores the four booleans isCup, isSuggested, isNationalTeams, isGrp in a row, and isGrp
 * is the one the ()I method that chooses between the parent and the own id reads (iget-boolean X;
 * if-eqz). 243 keeps that run (declared in constructor order), so isSuggested is the boolean two
 * places before isGrp. This is the only positional anchor; the run's shape is checked first.
 */
internal fun leagueIsSuggested(league: ClassDef): FieldReference {
    val booleans = league.instanceFields().filter { it.type == "Z" }
    val groupGetters = league.methods.filter { m ->
        m.returnType == "I" && m.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.implementation?.instructions?.firstOrNull()?.opcode == Opcode.IGET_BOOLEAN
    }
    val isGrp = groupGetters.singleOrNull()?.let {
        ((it.implementation!!.instructions.first() as ReferenceInstruction).reference as FieldReference)
    } ?: throw PatchException("${league.type}: ${groupGetters.size} ()I methods start with a boolean read, expected one (the group flag)")
    val at = booleans.indexOfFirst { it.name == isGrp.name }
    if ((booleans.size != 5 && booleans.size != 6) || (at != 3 && at != 4)) {
        throw PatchException("${league.type}: expected 5 or 6 booleans with the group flag fourth or fifth, got ${booleans.map { it.name }} / ${isGrp.name}")
    }
    return booleans[at - 2]
}

// -------------------------------------------------------------------------------------------------
// Match.MatchStatus constants
// -------------------------------------------------------------------------------------------------

/**
 * The enum constants of Match.MatchStatus by their runtime name: <clinit> builds each as
 * `const-string NAME; const ordinal; ...; sput-object FIELD`, so the name before an sput-object is the
 * constant's field. Constants R8 left without a static field (After90Minutes) have a name here and no
 * field, so [fields] holds only the ones that have one and [names] all of them.
 */
internal class StatusConstants(val names: Set<String>, val fields: Map<String, String>)

internal fun matchStatusConstants(status: ClassDef): StatusConstants {
    val clinit = status.methods.singleOrNull { it.name == "<clinit>" }
        ?: throw PatchException("${status.type}: no single <clinit>")
    val names = linkedSetOf<String>()
    val fields = linkedMapOf<String, String>()
    var lastName: String? = null
    for (insn in clinit.implementation!!.instructions) {
        if (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) {
            lastName = ((insn as ReferenceInstruction).reference as StringReference).string
            names += lastName
        } else if (insn.opcode == Opcode.SPUT_OBJECT) {
            val field = (insn as ReferenceInstruction).reference as FieldReference
            if (field.definingClass == status.type && field.type == status.type) {
                val name = lastName ?: throw PatchException("${status.type}: a constant is stored without a name")
                if (fields.put(name, field.name) != null) throw PatchException("${status.type}: constant $name stored twice")
                lastName = null
            }
        }
    }
    return StatusConstants(names, fields)
}

/** dexlib2's Opcode.name is the smali spelling (invoke-static/range); this is the enum-style key (INVOKE_STATIC_RANGE). */
internal fun Opcode.key(): String = name.uppercase().replace('-', '_').replace('/', '_')
