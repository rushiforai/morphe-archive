package app.template.patches.flashscore.competitions

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.flashscore.controls.flashscoreControls
import app.template.patches.flashscore.spoiler.EVENT_MODEL_TO_STRING
import app.template.patches.flashscore.spoiler.FINISHED_STAGE_TYPE
import app.template.patches.flashscore.spoiler.classByToString
import app.template.patches.flashscore.spoiler.rewriteStub
import app.template.patches.flashscore.spoiler.stringFieldAfter
import app.template.patches.flashscore.spoiler.stub
import app.template.patches.shared.Constants.COMPATIBILITY_FLASHSCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val COMPETITION_FILTER = "Lapp/template/extension/flashscore/CompetitionFilter;"

/** The app's event filter logs this (EQUALS); it is the only method with the string (26.11.6: nz4.s()). */
internal const val FILTER_EVENTS_LOG = "FILTER_EVENTS: "

/** EventEntity.toString() and LeagueModel.toString() start with these (R8 renames the classes). */
internal const val EVENT_ENTITY_TO_STRING = "EventEntity{model="
internal const val LEAGUE_MODEL_TO_STRING = "LeagueModel{name='"
internal const val LEAGUE_ID_LABEL = "', id='"

/** The Favourites list's filter type (an enum constant name, kept as the enum's name string). */
internal const val FAVOURITES_FILTER = "FILTER_MYFS"

private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"

internal const val MATCH_INFO = "Lapp/template/extension/flashscore/MatchInfo;"

/** The main screen's competition list builder (26.12.2: wj.i) is the only method with this log text. */
internal const val LEAGUE_INDEX_LOG = "LeagueListDataProvider: build on UI thread"

/** The list filter's toString: its head and the label before its "one competition" flag. */
internal const val FILTER_TO_STRING = "EventListDataProviderSettingsImpl{addShowMore="
internal const val FILTER_ONE_LEAGUE = ", addLinks="

/** Constants of the sport enum FlashscoreKinds knows, enough to tell it from the app's other sport lists. */
internal val SPORT_NAMES = listOf("SOCCER", "TENNIS", "BASKETBALL", "HOCKEY", "HANDBALL", "VOLLEYBALL", "AUTORACING", "KABADDI")

/** Constants of the list tab enum; ListRules only applies to the first two. */
internal val LIST_TABS = listOf("MATCHES", "LIVE_MATCHES", "MYFS", "TABLES")

/** The stage ids MatchInfo counts as played to a result (MatchInfo.PLAYED), by the app's own names. */
internal val PLAYED_STAGES = mapOf("Finished" to 3, "Retired" to 8, "Walkover" to 9, "AfterET" to 10, "AfterPen" to 11, "Awarded" to 54)
private const val INTERRUPTED_STAGE = 36

private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)
private fun Instruction.stringRef() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.typeRef() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

/** The one instance field of [owner] typed [type]; throws on any other count. */
private fun instanceField(owner: ClassDef, type: String, what: String): FieldReference {
    val found = owner.fields.filter { it.type == type && !AccessFlags.STATIC.isSet(it.accessFlags) }
    return found.singleOrNull() ?: throw PatchException("${owner.type} has ${found.size} $type fields, expected one ($what)")
}

/** The one method whose code holds the string [value] exactly. */
private fun BytecodePatchContext.methodWithString(value: String): Pair<String, Method> {
    val found = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.implementation?.instructions?.any { it.stringRef() == value } == true) found += classDef.type to method
        }
    }
    return found.singleOrNull() ?: throw PatchException("${found.size} methods with \"$value\", expected one")
}

/**
 * For every call of one of [enum]'s own constructors in its <clinit>: the parameter types and the constant each
 * parameter register holds there (String or Int, null when it is not a plain constant).
 */
internal fun enumConstructorArguments(enum: ClassDef): List<Pair<List<String>, List<Any?>>> {
    val calls = mutableListOf<Pair<List<String>, List<Any?>>>()
    val regs = mutableMapOf<Int, Any>()
    enum.methods.single { it.name == "<clinit>" }.implementation!!.instructions.forEach { insn ->
        val ref = insn.methodRef()
        if ((insn.opcode == Opcode.INVOKE_DIRECT || insn.opcode == Opcode.INVOKE_DIRECT_RANGE) && ref?.name == "<init>" &&
            ref.definingClass == enum.type
        ) {
            val args = when (insn) {
                is FiveRegisterInstruction -> listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount)
                is RegisterRangeInstruction -> (insn.startRegister until insn.startRegister + insn.registerCount).toList()
                else -> emptyList()
            }
            val types = ref.parameterTypes.map(CharSequence::toString)
            // Without wide parameters the registers line up with the types (the first one is the new object).
            if (args.size == types.size + 1) calls += types to args.drop(1).map { regs[it] }
            return@forEach
        }
        when (insn.opcode) {
            Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> regs[(insn as OneRegisterInstruction).registerA] = insn.stringRef()!!
            Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST ->
                regs[(insn as OneRegisterInstruction).registerA] = (insn as NarrowLiteralInstruction).narrowLiteral
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16, Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16 -> {
                val move = insn as TwoRegisterInstruction
                val value = regs[move.registerB]
                if (value != null) regs[move.registerA] = value else regs.remove(move.registerA)
            }
            else -> if (insn.opcode.setsRegister()) {
                (insn as? OneRegisterInstruction)?.registerA?.let { regs.remove(it); if (insn.opcode.setsWideRegister()) regs.remove(it + 1) }
            }
        }
    }
    return calls
}

/**
 * Fails unless [enum] still gives the constants of [expected] these ids. Its constructor takes the name, the ordinal and
 * the id in an order R8 picks, so one parameter must hold exactly these ids.
 */
internal fun requireEnumIds(enum: ClassDef, expected: Map<String, Int>) {
    val calls = enumConstructorArguments(enum)
    val columns = (0 until (calls.maxOfOrNull { it.first.size } ?: 0)).map { column ->
        calls.mapNotNull { (_, values) ->
            val name = values.filterIsInstance<String>().firstOrNull { it in expected } ?: return@mapNotNull null
            (values.getOrNull(column) as? Int)?.let { name to it }
        }.toMap()
    }
    if (expected !in columns) throw PatchException("${enum.type}: the ids changed (${columns.filter { it.isNotEmpty() }}), expected $expected")
}

/** Feed-key enum constant names (26.11.6: ohc; ZA, ZAA, ZAB, ZH). */
internal const val FEED_NAME = "NAME"
internal const val FEED_NAME_PART_1 = "NAME_PART_1"
internal const val FEED_NAME_PART_2 = "NAME_PART_2"
internal const val FEED_TEMPLATE_ID = "TEMPLATE_ID"

/** Feed keys Spoiler-free mode reads (26.12.1: unc; ZC, ZE): the league's stage and season ids. */
internal const val FEED_HEADER_ID = "HEADER_ID"
internal const val FEED_TOURNAMENT_ID = "TOURNAMENT_ID"

/**
 * The LeagueModel String field each feed key is stored in: the feed-key enum's constant name gives its
 * ordinal (the <clinit> constructor calls, register values tracked), and the league holder's key method
 * switches on that ordinal; each case's first iput-object of a [league] String field is the key's field.
 */
internal fun BytecodePatchContext.leagueFeedFields(
    holder: String,
    league: String,
    wanted: List<String> = listOf(FEED_NAME, FEED_NAME_PART_1, FEED_NAME_PART_2, FEED_TEMPLATE_ID),
): Map<String, FieldReference> {
    val enums = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.superclass == "Ljava/lang/Enum;") {
            val strings = classDef.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions
                ?.mapNotNull { it.stringRef() }?.toSet() ?: return@classDefForEach
            if (strings.containsAll(wanted)) enums += classDef
        }
    }
    val enum = enums.singleOrNull() ?: throw PatchException("${enums.size} enums name ${wanted.joinToString()}, expected one (the league feed keys)")
    // Constant name -> ordinal.
    val ordinals = mutableMapOf<String, Int>()
    enumConstructorArguments(enum).forEach { (types, values) ->
        if (types.size < 2 || types[0] != STRING || types[1] != "I") return@forEach
        val name = values[0] as? String
        val ordinal = values[1] as? Int
        if (name != null && ordinal != null) ordinals[name] = ordinal
    }
    wanted.forEach { if (it !in ordinals) throw PatchException("${enum.type}: no ordinal found for $it") }
    if (ordinals.values.toSet().size != ordinals.size) throw PatchException("${enum.type}: duplicate ordinals $ordinals")

    // The holder's key method: the one with a packed-switch that casts to the enum.
    val methods = classDefBy(holder).methods.filter { m ->
        val code = m.implementation?.instructions?.toList() ?: return@filter false
        code.any { it.opcode == Opcode.PACKED_SWITCH } && code.any { it.opcode == Opcode.CHECK_CAST && it.typeRef() == enum.type }
    }
    val method = methods.singleOrNull() ?: throw PatchException("$holder: ${methods.size} key switches over ${enum.type}, expected one")
    val insns = method.implementation!!.instructions.toList()
    val addresses = IntArray(insns.size)
    insns.indices.drop(1).forEach { addresses[it] = addresses[it - 1] + insns[it - 1].codeUnits }
    val switches = insns.indices.filter { insns[it].opcode == Opcode.PACKED_SWITCH }
    val switchAt = switches.singleOrNull() ?: throw PatchException("$holder->${method.name}: ${switches.size} packed-switches, expected one")
    val payloadAddress = addresses[switchAt] + (insns[switchAt] as OffsetInstruction).codeOffset
    val payload = insns.getOrNull(addresses.indexOf(payloadAddress)) as? com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
        ?: throw PatchException("$holder->${method.name}: no packed-switch payload")
    val cases = payload.switchElements.associate { it.key to addresses.indexOf(addresses[switchAt] + it.offset) }
    return wanted.associateWith { key ->
        val start = cases[ordinals.getValue(key)]?.takeIf { it >= 0 }
            ?: throw PatchException("$holder->${method.name}: no switch case for $key (ordinal ${ordinals[key]})")
        insns.drop(start).takeWhile { it.opcode != Opcode.RETURN_VOID && it.opcode != Opcode.GOTO && it.opcode != Opcode.GOTO_16 }
            .firstNotNullOfOrNull { insn ->
                insn.fieldRef()?.takeIf { insn.opcode == Opcode.IPUT_OBJECT && it.definingClass == league && it.type == STRING }
            } ?: throw PatchException("$holder->${method.name}: the $key case stores no $league String field")
    }
}

/** The first field of [owner] that [method] reads with [opcode] after the const-string [marker]. */
internal fun Method.fieldAfter(marker: String, owner: String, opcode: Opcode): FieldReference {
    val insns = implementation!!.instructions.toList()
    val at = insns.indexOfFirst { it.stringRef() == marker }
    if (at < 0) throw PatchException("$definingClass->$name has no \"$marker\"")
    return insns.drop(at + 1).firstNotNullOfOrNull { insn -> insn.fieldRef()?.takeIf { insn.opcode == opcode && it.definingClass == owner } }
        ?: throw PatchException("$definingClass->$name reads no $owner field with $opcode after \"$marker\"")
}

private fun ClassDef.toStringMethod() =
    methods.single { it.name == "toString" && it.parameterTypes.isEmpty() && it.implementation != null }

internal fun ClassDef.clinitStrings() =
    methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions?.mapNotNull { it.stringRef() }?.toSet().orEmpty()

/**
 * Writes the accessors that lead from an event to its model, competition, state, start and teams into
 * CompetitionFilter and MatchInfo. No behaviour of its own: the list filters and the long-press entries build on it.
 */
internal val flashscoreMatchDataPatch = bytecodePatch(
    description = "Lets the Flashscore extension read a match's competition, teams and start.",
) {
    compatibleWith(COMPATIBILITY_FLASHSCORE)

    // The Flashscore extension comes with the Patch settings host.
    dependsOn(flashscoreControls.patch)

    execute {
        classDefBy(COMPETITION_FILTER)
        classDefBy(MATCH_INFO)

        // Find every site before the first edit.
        // 1. The element chain: EventEntity -> EventModel -> league holder -> LeagueModel.
        val entity = classByToString(EVENT_ENTITY_TO_STRING)
        val model = classByToString(EVENT_MODEL_TO_STRING)
        val league = classByToString(LEAGUE_MODEL_TO_STRING)
        val modelField = instanceField(entity, model.type, "the event model")
        val holderFields = model.fields.filter { field ->
            !AccessFlags.STATIC.isSet(field.accessFlags) && field.type.startsWith("L") && !field.type.startsWith("Ljava/") &&
                field.type != league.type && classDefByOrNull(field.type)?.fields?.count {
                    it.type == league.type && !AccessFlags.STATIC.isSet(it.accessFlags)
                } == 1
        }
        val holderField = holderFields.singleOrNull()
            ?: throw PatchException("${model.type} has ${holderFields.size} fields holding one ${league.type}, expected one (the league)")
        val leagueField = instanceField(classDefBy(holderField.type), league.type, "the league")
        val leagueToString = league.methods.single { it.name == "toString" && it.parameterTypes.isEmpty() && it.implementation != null }
        val nameField = leagueToString.stringFieldAfter(LEAGUE_MODEL_TO_STRING, league.type)
        val idField = leagueToString.stringFieldAfter(LEAGUE_ID_LABEL, league.type)
        val myLeague = league.methods.filter {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && !it.isStatic() && it.implementation != null
        }.singleOrNull() ?: throw PatchException("${league.type} has no single ()Z method (the my-league check)")
        // The template id is the String field whose iget feeds the String argument of the static (I, String)Z
        // "is my league" call (26.11.6: iget-object p0, p0, mhc.f; invoke-static {v0, p0}, mqg.d(I, String)Z).
        val myLeagueInsns = myLeague.implementation!!.instructions.toList()
        val lookups = myLeagueInsns.indices.filter { i ->
            val insn = myLeagueInsns[i]
            (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) && insn.methodRef()?.let {
                it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf("I", STRING)
            } == true
        }
        val lookup = lookups.singleOrNull()
            ?: throw PatchException("${league.type}->${myLeague.name} calls ${lookups.size} static (I, String)Z, expected one")
        val stringArg = when (val call = myLeagueInsns[lookup]) {
            is FiveRegisterInstruction -> call.registerD.takeIf { call.registerCount == 2 }
            is RegisterRangeInstruction -> (call.startRegister + 1).takeIf { call.registerCount == 2 }
            else -> null
        } ?: throw PatchException("${league.type}->${myLeague.name}: the (I, String)Z call does not pass two registers")
        val argWrite = (lookup - 1 downTo 0).firstOrNull { i ->
            val insn = myLeagueInsns[i]
            insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == stringArg ||
                insn.opcode.setsWideRegister() && (insn as? OneRegisterInstruction)?.registerA == stringArg - 1
        } ?: throw PatchException("${league.type}->${myLeague.name}: nothing writes the String argument v$stringArg")
        val templateField = myLeagueInsns[argWrite].fieldRef()?.takeIf {
            myLeagueInsns[argWrite].opcode == Opcode.IGET_OBJECT && it.definingClass == league.type && it.type == STRING
        } ?: throw PatchException("${league.type}->${myLeague.name}: the (I, String)Z call's String argument is not an iget of a ${league.type} String field")
        // No branch may land between that iget and the call (another value could reach the argument).
        val myAddresses = IntArray(myLeagueInsns.size)
        myLeagueInsns.indices.drop(1).forEach { myAddresses[it] = myAddresses[it - 1] + myLeagueInsns[it - 1].codeUnits }
        myLeagueInsns.forEachIndexed { i, insn ->
            if (insn is OffsetInstruction) {
                val target = myAddresses[i] + insn.codeOffset
                if (target > myAddresses[argWrite] && target <= myAddresses[lookup]) {
                    throw PatchException("${league.type}->${myLeague.name}: a branch lands between the template-id read and the call")
                }
            }
        }
        if (templateField.name == idField.name || templateField.name == nameField.name) {
            throw PatchException("${league.type}: the template id field ${templateField.name} is the id or the name")
        }

        // 2. The display name. The feed's NAME field (mhc.b) is not sent for list leagues (only toString reads
        //     it; the emulator stored the key as the label); the league header shows NAME_PART_1 (prefix,
        //     "AFRICA") and NAME_PART_2 (league name), which the app passes to its LeagueRowModel as prefix and
        //     leagueName. Their fields come from the feed-key enum (constant name -> ordinal) and the holder's
        //     key switch (ordinal -> the LeagueModel field it stores the value in). TEMPLATE_ID (feed key ZH, the
        //     row model's tournamentTemplateId) must be the template field found above.
        val feedFields = leagueFeedFields(holderField.type, league.type)
        val prefixField = feedFields[FEED_NAME_PART_1] ?: throw PatchException("no LeagueModel field for $FEED_NAME_PART_1")
        val titleField = feedFields[FEED_NAME_PART_2] ?: throw PatchException("no LeagueModel field for $FEED_NAME_PART_2")
        if (feedFields[FEED_TEMPLATE_ID]?.name != templateField.name) {
            throw PatchException("${league.type}: $FEED_TEMPLATE_ID is stored in ${feedFields[FEED_TEMPLATE_ID]?.name}, the my-league check reads ${templateField.name}")
        }
        if (feedFields[FEED_NAME]?.name != nameField.name) {
            throw PatchException("${league.type}: $FEED_NAME is stored in ${feedFields[FEED_NAME]?.name}, toString names ${nameField.name}")
        }

        // 3. The match itself. The model's own "is over" check compares the stage type with Finished (3) and the stage
        //    with Interrupted (36): its two int reads are those fields, in that order.
        val overChecks = model.methods.filter { m ->
            m.returnType == "Z" && m.parameterTypes.isEmpty() && !m.isStatic() &&
                m.implementation?.instructions?.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
                    ?.containsAll(listOf(FINISHED_STAGE_TYPE, INTERRUPTED_STAGE)) == true
        }
        val overCheck = overChecks.singleOrNull() ?: throw PatchException("${model.type}: ${overChecks.size} \"is over\" checks, expected one")
        val overInsns = overCheck.implementation!!.instructions.toList()
        val stageReads = overInsns.filter { it.opcode == Opcode.IGET }.mapNotNull { it.fieldRef() }
            .filter { it.definingClass == model.type && it.type == "I" }.distinctBy { it.name }
        if (stageReads.size != 2) throw PatchException("${model.type}->${overCheck.name} reads ${stageReads.size} int fields, expected the stage type and the stage")
        val (stageTypeField, stageField) = stageReads
        val stageEnums = overInsns.filter { it.opcode == Opcode.SGET_OBJECT }.mapNotNull { it.fieldRef()?.definingClass }.distinct()
            .mapNotNull { classDefByOrNull(it) }.filter { it.clinitStrings().containsAll(PLAYED_STAGES.keys) }
        val stageEnum = stageEnums.singleOrNull() ?: throw PatchException("${model.type}->${overCheck.name} uses ${stageEnums.size} stage enums, expected one")
        // Its constructor takes the ordinal and the id: one of the two columns must hold the ids MatchInfo knows.
        requireEnumIds(stageEnum, PLAYED_STAGES)

        // The kick-off: what the model's kept getStartTime()I wrappers answer (this.model.start).
        val startFields = mutableSetOf<String>()
        classDefForEach { classDef ->
            classDef.methods.forEach { m ->
                if (m.name != "getStartTime" || m.returnType != "I" || m.parameterTypes.isNotEmpty()) return@forEach
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                if (code.size == 3 && code[0].opcode == Opcode.IGET_OBJECT && code[0].fieldRef()?.type == model.type && code[1].opcode == Opcode.IGET) {
                    code[1].fieldRef()?.takeIf { it.definingClass == model.type }?.let { startFields += it.name }
                }
            }
        }
        val startField = startFields.singleOrNull() ?: throw PatchException("${model.type}: getStartTime() wrappers read the fields $startFields, expected one")
        if (setOf(startField, stageField.name, stageTypeField.name).size != 3) throw PatchException("${model.type}: the start and stage fields are the same")

        // The plain team names (without the serving and advancing marks the shown names can carry).
        val homeField = model.toStringMethod().stringFieldAfter(EVENT_HOME_LABEL, model.type)
        val awayField = model.toStringMethod().stringFieldAfter(EVENT_AWAY_LABEL, model.type)
        if (homeField.name == awayField.name) throw PatchException("${model.type}: both team names are ${homeField.name}")

        // Its sport: the enum constant toString starts with. A league's id does not tell it (its number is the region).
        val sportField = model.toStringMethod().fieldAfter(EVENT_MODEL_TO_STRING, model.type, Opcode.IGET_OBJECT)
        val sportEnum = classDefByOrNull(sportField.type)
        if (sportEnum?.superclass != "Ljava/lang/Enum;" || !sportEnum.clinitStrings().containsAll(SPORT_NAMES)) {
            throw PatchException("${model.type}: the sport field ${sportField.name} is a ${sportField.type}, expected the sport enum")
        }

        // 4. The stubs.
        val filterMethods = mutableClassDefBy(COMPETITION_FILTER).methods
        val infoMethods = mutableClassDefBy(MATCH_INFO).methods
        val stubs = listOf(
            "isEvent", "eventModel", "eventSport", "leagueHolder", "league", "leagueId", "leagueTemplateId", "leagueName", "leaguePrefix", "leagueTitle",
        ).associateWith { filterMethods.stub(COMPETITION_FILTER, it) }
        val infoStubs = listOf("stageType", "stage", "startSeconds", "homeName", "awayName").associateWith { infoMethods.stub(MATCH_INFO, it) }

        // Edits.
        stubs.getValue("isEvent").rewriteStub(
            """
                instance-of p0, p0, ${entity.type}
                return p0
            """,
        )
        fun read(stubName: String, owner: String, field: FieldReference) = stubs.getValue(stubName).rewriteStub(objectRead(owner, field))
        read("eventModel", entity.type, modelField)
        read("eventSport", model.type, sportField)
        read("leagueHolder", model.type, holderField)
        read("league", holderField.type, leagueField)
        read("leagueId", league.type, idField)
        read("leagueTemplateId", league.type, templateField)
        read("leagueName", league.type, nameField)
        read("leaguePrefix", league.type, prefixField)
        read("leagueTitle", league.type, titleField)
        mapOf("stageType" to stageTypeField.name, "stage" to stageField.name, "startSeconds" to startField).forEach { (stub, field) ->
            infoStubs.getValue(stub).rewriteStub(
                """
                    check-cast p0, ${model.type}
                    iget p0, p0, ${model.type}->$field:I
                    return p0
                """,
            )
        }
        infoStubs.getValue("homeName").rewriteStub(objectRead(model.type, homeField))
        infoStubs.getValue("awayName").rewriteStub(objectRead(model.type, awayField))
    }
}

/** EventModel.toString()'s labels right before the plain team names. */
internal const val EVENT_HOME_LABEL = "', homeNameRaw='"
internal const val EVENT_AWAY_LABEL = ", awayNameRaw='"

private fun objectRead(owner: String, field: FieldReference) = """
    check-cast p0, $owner
    iget-object p0, p0, $owner->${field.name}:${field.type}
    return-object p0
"""

/**
 * The two list hooks (2026-12-24, split out of "Hide competitions", which only had the first): what they drop is
 * decided in CompetitionFilter and ListRules by the switches that are on.
 *  A. CompetitionFilter.filterEvents(filter, list) in the app's event filter, which every match list reads.
 *  B. CompetitionFilter.filterIndex(list) in the builder of the main screen's competition list (26.12.2: wj.i, the
 *     only method that logs "LeagueListDataProvider: build on UI thread"). It takes all events of the sport and day
 *     from a map, not through A, so a hidden competition kept its row there. The builder copies the map's values into a
 *     fresh ArrayList and passes it to one interface call; the hook sits right before that call.
 */
internal val flashscoreEventFilterPatch = bytecodePatch(
    description = "Lets the Flashscore extension drop matches from the match lists.",
) {
    compatibleWith(COMPATIBILITY_FLASHSCORE)

    dependsOn(flashscoreMatchDataPatch)

    execute {
        classDefBy(COMPETITION_FILTER)

        // Find every site before the first edit.
        // 1. The event filter and its hook point.
        val (filterOwner, filterFound) = methodWithString(FILTER_EVENTS_LOG)
        if (filterFound.returnType != ARRAY_LIST) throw PatchException("$filterOwner->${filterFound.name} returns ${filterFound.returnType}, expected ArrayList")
        if (filterFound.isStatic()) throw PatchException("$filterOwner->${filterFound.name} is static")
        val filter = mutableClassDefBy(filterOwner).methods.single {
            it.name == filterFound.name && it.parameterTypes == filterFound.parameterTypes && it.returnType == ARRAY_LIST
        }
        val code = filter.implementation!!
        val insns = code.instructions.toList()
        val p0 = code.registerCount - 1 - filter.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
        val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
        if (returns.isEmpty()) throw PatchException("$filterOwner->${filter.name} has no return-object")
        val listRegs = returns.map { (insns[it] as OneRegisterInstruction).registerA }.toSet()
        val list = listRegs.singleOrNull() ?: throw PatchException("$filterOwner->${filter.name} returns registers $listRegs, expected one")
        val listWrites = insns.indices.filter { i ->
            val insn = insns[i]
            insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == list ||
                insn.opcode.setsWideRegister() && (insn as? OneRegisterInstruction)?.registerA == list - 1
        }
        val listWrite = listWrites.singleOrNull()
            ?: throw PatchException("$filterOwner->${filter.name} writes the returned v$list ${listWrites.size} times, expected once")
        if (insns[listWrite].opcode != Opcode.NEW_INSTANCE || insns[listWrite].typeRef() != ARRAY_LIST) {
            throw PatchException("$filterOwner->${filter.name}: the returned list is not a new ArrayList")
        }
        // The cast of the list filter out of p0's Object field: iget-object p0, p0, <owner>->x:Object; check-cast p0, T.
        val casts = insns.indices.filter { i ->
            i > 0 && insns[i].opcode == Opcode.CHECK_CAST && (insns[i] as OneRegisterInstruction).registerA == p0 &&
                insns[i - 1].opcode == Opcode.IGET_OBJECT && (insns[i - 1] as TwoRegisterInstruction).let { it.registerA == p0 && it.registerB == p0 } &&
                insns[i - 1].fieldRef()?.let { it.definingClass == filterOwner && it.type == OBJECT } == true &&
                i > listWrite && returns.all { r -> r > i }
        }
        val cast = casts.singleOrNull()
            ?: throw PatchException("$filterOwner->${filter.name}: ${casts.size} filter casts of p0 between the list and the returns, expected one")
        val filterType = insns[cast].typeRef()!!
        val hookAt = cast + 1
        filter.requireNoBranchTargetAt(hookAt, "Hide competitions filter hook")
        // Every return must come through the hook: no branch from before the cast may land after it.
        val addresses = IntArray(insns.size)
        insns.indices.drop(1).forEach { addresses[it] = addresses[it - 1] + insns[it - 1].codeUnits }
        insns.indices.filter { it < cast }.forEach { i ->
            val insn = insns[i]
            if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) {
                throw PatchException("$filterOwner->${filter.name} switches before the filter cast")
            }
            if (insn is OffsetInstruction) {
                val target = addresses[i] + insn.codeOffset
                if (target > addresses[cast]) throw PatchException("$filterOwner->${filter.name}: a branch before the filter cast skips the hook")
            }
        }
        // Nor may an exception handler land between the cast and the last return (it could return the list
        // without passing the hook), nor code after the last return jump back into that stretch.
        val lastReturn = returns.max()
        code.tryBlocks.flatMap { it.exceptionHandlers }.forEach { handler ->
            if (handler.handlerCodeAddress > addresses[cast] && handler.handlerCodeAddress <= addresses[lastReturn]) {
                throw PatchException("$filterOwner->${filter.name}: an exception handler lies between the filter cast and the returns")
            }
        }
        insns.indices.filter { it > lastReturn }.forEach { i ->
            val insn = insns[i]
            if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) {
                throw PatchException("$filterOwner->${filter.name} switches after its last return")
            }
            if (insn is OffsetInstruction) {
                val target = addresses[i] + insn.codeOffset
                if (target > addresses[cast] && target <= addresses[lastReturn]) {
                    throw PatchException("$filterOwner->${filter.name}: code after the last return jumps between the filter cast and the returns")
                }
            }
        }
        if (p0 > 15 || list > 15) throw PatchException("$filterOwner->${filter.name}: v$p0 / v$list do not fit a 4-bit invoke")

        // 2. The Favourites exemption: the filter's only field of the enum with FILTER_MYFS.
        val enums = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.superclass == "Ljava/lang/Enum;" && classDef.methods.any { m ->
                    m.name == "<clinit>" && m.implementation?.instructions?.any { it.stringRef() == FAVOURITES_FILTER } == true
                }
            ) enums += classDef.type
        }
        val filterClass = classDefBy(filterType)
        val typeFields = enums.mapNotNull { enum ->
            filterClass.fields.filter { it.type == enum && !AccessFlags.STATIC.isSet(it.accessFlags) }.takeIf { it.isNotEmpty() }
        }
        val typeField = typeFields.singleOrNull()?.singleOrNull()
            ?: throw PatchException("$filterType has ${typeFields.flatten().size} fields of the $FAVOURITES_FILTER enum ($enums), expected one")

        // 3. The filter's tab and its "one competition" flag: the added rules only apply to the main lists.
        val filterToString = filterClass.toStringMethod()
        if (filterToString.implementation!!.instructions.none { it.stringRef() == FILTER_TO_STRING }) {
            throw PatchException("$filterType is not the list filter (no \"$FILTER_TO_STRING\")")
        }
        val oneLeagueField = filterToString.fieldAfter(FILTER_ONE_LEAGUE, filterType, Opcode.IGET_BOOLEAN)
        val tabFields = filterClass.fields.filter { field ->
            !AccessFlags.STATIC.isSet(field.accessFlags) && field.type.startsWith("L") &&
                classDefByOrNull(field.type)?.let { it.superclass == "Ljava/lang/Enum;" && it.clinitStrings().containsAll(LIST_TABS) } == true
        }
        val tabField = tabFields.singleOrNull() ?: throw PatchException("$filterType has ${tabFields.size} list tab fields, expected one")

        // 4. Hook B: ArrayList.<init>(Collection) on vL, then the interface call that takes vL.
        val (indexOwner, indexFound) = methodWithString(LEAGUE_INDEX_LOG)
        val index = mutableClassDefBy(indexOwner).methods.single {
            it.name == indexFound.name && it.parameterTypes == indexFound.parameterTypes && it.returnType == indexFound.returnType
        }
        val indexInsns = index.instructions.toList()
        val indexCalls = indexInsns.indices.filter { i ->
            val call = indexInsns[i]
            val copy = indexInsns.getOrNull(i - 1)
            call.opcode == Opcode.INVOKE_INTERFACE && call.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf(ARRAY_LIST) &&
                copy?.opcode == Opcode.INVOKE_DIRECT && copy.methodRef()?.let {
                    it.definingClass == ARRAY_LIST && it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/Collection;")
                } == true && (copy as FiveRegisterInstruction).registerC == (call as FiveRegisterInstruction).registerD
        }
        val indexAt = indexCalls.singleOrNull()
            ?: throw PatchException("$indexOwner->${index.name}: ${indexCalls.size} calls take a fresh copy of the events, expected one")
        val events = (indexInsns[indexAt] as FiveRegisterInstruction).registerD
        index.requireNoBranchTargetAt(indexAt, "Competition list hook")

        // Edits.
        val stubs = mutableClassDefBy(COMPETITION_FILTER).methods
        stubs.stub(COMPETITION_FILTER, "filterType").rewriteStub(objectRead(filterType, typeField))
        stubs.stub(COMPETITION_FILTER, "filterTab").rewriteStub(
            """
                check-cast p0, $filterType
                iget-object p0, p0, $filterType->${tabField.name}:${tabField.type}
                return-object p0
            """,
        )
        stubs.stub(COMPETITION_FILTER, "filterOneLeague").rewriteStub(
            """
                check-cast p0, $filterType
                iget-boolean p0, p0, $filterType->${oneLeagueField.name}:Z
                return p0
            """,
        )
        filter.addInstructionsChecked(
            hookAt,
            "invoke-static { v$p0, v$list }, $COMPETITION_FILTER->filterEvents($OBJECT$ARRAY_LIST)V",
        )
        index.addInstructionsChecked(indexAt, "invoke-static/range { v$events .. v$events }, $COMPETITION_FILTER->filterIndex($ARRAY_LIST)V")
    }
}
