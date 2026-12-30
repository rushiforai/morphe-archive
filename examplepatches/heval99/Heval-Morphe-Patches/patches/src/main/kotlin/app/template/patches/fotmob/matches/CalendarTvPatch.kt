package app.template.patches.fotmob.matches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.fotmob.models.T_MATCH
import app.template.patches.fotmob.models.modelSource
import app.template.patches.fotmob.models.toStringField
import app.template.patches.fotmob.models.writeFieldReader
import app.template.patches.fotmob.models.writeReader
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val CALENDAR_TV = "Lapp/template/extension/fotmob/CalendarTv;"
private const val INTENT = "Landroid/content/Intent;"
private const val TV_MODELS = "Lcom/fotmob/android/feature/tvschedule/model/"
internal const val TV_SCHEDULES = "${TV_MODELS}TvSchedules;"
internal const val TV_INFO = "${TV_MODELS}TvInfo;"

internal val CALENDAR_TV_CHANNELS = HevalFeature(
    id = "fotmob.calendar_tv",
    name = "Add TV channels to calendar entries",
    description = "Adds up to three of your TV channels when you add a match to your calendar.",
    category = FotMobControlsCategory.MATCH_PAGE,
    default = false,
    icon = "clock",
    keywords = "television broadcast where to watch",
)

/** The one builder of a match's calendar entry (246: fs8.b), behind the match page's menu and the match rows' menu. */
internal object CalendarEntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", T_MATCH, "Ljava/lang/String;"),
    filters = listOf(
        string("vnd.android.cursor.item/event"),
        string("endTime"),
        methodCall(definingClass = INTENT, name = "putExtra", parameters = listOf("Ljava/lang/String;", "J")),
    ),
)

/** TvSchedules' toString counts the live broadcasts by match id: the map the app itself asks for one match's channels. */
internal object TvSchedulesTextFingerprint : Fingerprint(
    definingClass = TV_SCHEDULES,
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("TvSchedules for {liveTvMatchesByMatchId.size()=", StringComparisonType.STARTS_WITH)),
)

// 2026-12-27. The app loads the TV listings for its own match lists and builds a new TvSchedules from every answer; its
// constructor hands itself to CalendarTv, which looks up the match when its entry is made. FotMob's entry has no
// description, so the channels become one. No request is made.
@Suppress("unused")
val calendarTvPatch = fotMobControls.featurePatch(
    CALENDAR_TV_CHANNELS,
    description = "Adds a switch that puts your TV channels in calendar entries.",
    default = true,
) {
    val source = modelSource()
    val liveMatches = TvSchedulesTextFingerprint.originalMethod.implementation!!.instructions
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .singleOrNull { it.definingClass == TV_SCHEDULES && it.type == "Ljava/util/LinkedHashMap;" }
        ?: throw PatchException("$TV_SCHEDULES->toString does not read one map")
    val stations = classDefBy(TV_INFO).methods.filter {
        it.returnType == "Ljava/util/List;" && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.NEW_INSTANCE && (insn as ReferenceInstruction).reference.toString() == "${TV_MODELS}TvScheduleChannel;"
            } == true
    }.let { it.singleOrNull() ?: throw PatchException("$TV_INFO has ${it.size} station lists, expected one") }
    val stationName = toStringField(classDefBy("${TV_MODELS}TvScheduleChannel;"), ", name=", source)
    val matchId = toStringField(classDefBy(T_MATCH), "Match(id:", source)

    val schedules = mutableClassDefBy(TV_SCHEDULES).methods.singleOrNull { it.name == "<init>" }
        ?: throw PatchException("$TV_SCHEDULES does not have one constructor")
    val end = schedules.instructions.indices.filter { schedules.instructions[it].opcode == Opcode.RETURN_VOID }.singleOrNull()
        ?: throw PatchException("$TV_SCHEDULES's constructor does not return once")
    schedules.requireNoBranchTargetAt(end, "TV schedules")

    val builder = CalendarEntryFingerprint.method
    val put = CalendarEntryFingerprint.instructionMatches.last().index
    val insns = builder.instructions
    val result = insns[put + 1].takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }
        ?: throw PatchException("the calendar entry is not built from putExtra's answer")
    val intent = (result as OneRegisterInstruction).registerA
    // The builder reuses its parameters' registers, but only after this place.
    val match = builder.implementation!!.registerCount - 2
    if ((0..put + 1).any { insns[it].opcode.setsRegister() && (insns[it] as? OneRegisterInstruction)?.registerA == match }) {
        throw PatchException("the calendar entry's match register is reused before the end time")
    }
    builder.requireNoBranchTargetAt(put + 2, "Calendar TV channels")

    writeFieldReader(CALENDAR_TV, "matchId", matchId)
    writeFieldReader(CALENDAR_TV, "liveMatches", liveMatches)
    writeFieldReader(CALENDAR_TV, "stationName", stationName)
    writeReader(
        CALENDAR_TV, "stations",
        """
            check-cast p0, $TV_INFO
            invoke-virtual { p0 }, $TV_INFO->${stations.name}()Ljava/util/List;
            move-result-object p0
            return-object p0
        """.trimIndent(),
    )
    schedules.addInstructionsChecked(end, "invoke-static/range { p0 .. p0 }, $CALENDAR_TV->remember(Ljava/lang/Object;)V")
    builder.addInstructionsChecked(
        put + 2,
        "invoke-static { v$match, v$intent }, $CALENDAR_TV->addChannels(Ljava/lang/Object;$INTENT)V",
    )
}
