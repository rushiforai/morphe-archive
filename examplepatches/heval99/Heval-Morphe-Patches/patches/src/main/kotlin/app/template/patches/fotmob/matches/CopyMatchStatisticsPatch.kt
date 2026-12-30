package app.template.patches.fotmob.matches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.fotmob.misc.screen.MATCH_ACTIVITY
import app.template.patches.fotmob.models.STATISTICS_NAMES_STUB
import app.template.patches.fotmob.models.T_MATCH
import app.template.patches.fotmob.models.T_MATCH_STATUS
import app.template.patches.fotmob.models.fieldOfType
import app.template.patches.fotmob.models.matchStatusConstants
import app.template.patches.fotmob.models.modelSource
import app.template.patches.fotmob.models.resolveStatisticsNames
import app.template.patches.fotmob.models.writeModelNames
import app.template.patches.fotmob.spoiler.menuBuilder
import app.template.patches.fotmob.spoiler.writesRegister
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val COPY_STATISTICS = "Lapp/template/extension/fotmob/CopyStatistics;"
internal const val T_MATCH_FACT = "Lcom/fotmob/android/feature/match/model/MatchFact;"
private const val T_SHOT_MAP = "Lcom/fotmob/models/ShotMap;"
private const val STATS_MODE_LOG = "statsMode, %s, matchResource: %s"

internal val COPY_MATCH_STATISTICS = HevalFeature(
    id = "fotmob.copy_statistics",
    name = "Copy match statistics",
    description = "Adds an entry to the match page's menu that copies the opened stats as a text table.",
    category = FotMobControlsCategory.MATCH_PAGE,
    default = false,
    keywords = "stats table share text clipboard",
)

/** Builds the rows of the match page's Stats tab for the picked period (246: tr8.invokeSuspend), on a background thread. */
internal object StatisticsRowsFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string(STATS_MODE_LOG),
        string("Got exception while creating stat items for match "),
    ),
)

/** The point where every way of building the rows has met: [scratch] is about to be filled again there. */
internal class FinishedRows(val index: Int, val rows: Int, val fact: Int, val self: Int, val scratch: Int, val period: FieldReference)

private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference

/**
 * After the rows are finished, whatever they were built from, the method casts its MatchFact again and reads the
 * match's shot map: `check-cast fact; iget-object x, fact, match; iget-object x, x, shot map`. The rows are the value it
 * keeps in its own Object field afterwards, the period the enum it reads from itself before it logs both.
 */
internal fun Method.finishedRows(isEnum: (String) -> Boolean): FinishedRows {
    val where = "$definingClass->$name"
    val code = implementation!!.instructions.toList()
    val cast = code.indices.filter { i ->
        code[i].opcode == Opcode.CHECK_CAST && ((code[i] as ReferenceInstruction).reference as TypeReference).type == T_MATCH_FACT &&
            code.getOrNull(i + 1)?.field()?.let { it.definingClass == T_MATCH_FACT && it.type == T_MATCH } == true &&
            code.getOrNull(i + 2)?.field()?.let { it.definingClass == T_MATCH && it.type == T_SHOT_MAP } == true
    }.singleOrNull() ?: throw PatchException("$where does not read the shot map of its match once")
    val fact = (code[cast] as OneRegisterInstruction).registerA
    val match = code[cast + 1] as TwoRegisterInstruction
    if (match.registerB != fact) throw PatchException("$where does not read the match from its MatchFact")

    val log = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == STATS_MODE_LOG }
    val read = code.indices.filter { it < log && code[it].opcode == Opcode.IGET_OBJECT && code[it].field()!!.let { f -> f.definingClass == definingClass && isEnum(f.type) } }
        .singleOrNull() ?: throw PatchException("$where does not read one period")
    val self = (code[read] as TwoRegisterInstruction).registerB
    if ((read + 1..cast).any { code[it].writesRegister(self) }) throw PatchException("$where: v$self is not the method's own object any more")

    val keep = (cast + 2 until code.size).firstOrNull {
        code[it].opcode == Opcode.IPUT_OBJECT && code[it].field()!!.let { f -> f.definingClass == definingClass && f.type == "Ljava/lang/Object;" }
    } ?: throw PatchException("$where does not keep its rows")
    val rows = (code[keep] as TwoRegisterInstruction).registerA
    if ((cast..keep).any { code[it].writesRegister(rows) } || setOf(rows, fact, self, match.registerA).size != 4) {
        throw PatchException("$where: the rows are not ready where the shot map is read")
    }
    return FinishedRows(cast + 1, rows, fact, self, match.registerA, code[read].field()!!)
}

internal fun ClassDef.isEnumOfPeriods() = superclass == "Ljava/lang/Enum;" && methods.any { method ->
    method.name == "<clinit>" && method.implementation?.instructions?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        ?.toSet().orEmpty().containsAll(STATISTICS_PERIODS)
}

/** The periods CopyStatistics knows the button text of. */
internal val STATISTICS_PERIODS = listOf("ALL", "FIRST", "SECOND", "EXTRA_TIME_FIRST", "EXTRA_TIME_SECOND")

// 2026-12-26. The rows are handed over where the method that builds them for the picked period is done, in a register
// whose old value is dead there. CopyStatistics asks the switch, keeps the rows of the last few matches and shows its
// entry in the match page's menu (the builder that "Copy match details" and Spoiler-free use too) once it has some.
@Suppress("unused")
val copyMatchStatisticsPatch = fotMobControls.featurePatch(COPY_MATCH_STATISTICS, default = true) {
    classDefBy(COPY_STATISTICS)
    val pageMenu = menuBuilder("activity_match_facts_v2")
    // CopyMatch.only finds these fields by their type.
    classDefBy(pageMenu.definingClass).fieldOfType(MATCH_ACTIVITY)
    classDefBy(MATCH_ACTIVITY).fieldOfType(T_MATCH)
    classDefBy(T_MATCH_FACT).fieldOfType(T_MATCH)
    val missing = STATUSES_WITHOUT_SCORE - matchStatusConstants(classDefBy(T_MATCH_STATUS)).names
    if (missing.isNotEmpty()) throw PatchException("$T_MATCH_STATUS no longer has the constants $missing")
    val builder = StatisticsRowsFingerprint.method
    val finished = builder.finishedRows { type -> classDefByOrNull(type)?.isEnumOfPeriods() == true }
    builder.requireNoBranchTargetAt(finished.index, "Copy match statistics")
    writeModelNames(STATISTICS_NAMES_STUB, resolveStatisticsNames(modelSource()))

    with(finished) {
        builder.addInstructionsChecked(
            index,
            """
                iget-object v$scratch, v$self, ${period.definingClass}->${period.name}:${period.type}
                invoke-static { v$rows, v$fact, v$scratch }, $COPY_STATISTICS->onRows(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
            """.trimIndent(),
        )
    }
    pageMenu.addInstructionsChecked(
        0,
        "invoke-static/range { p0 .. p1 }, $COPY_STATISTICS->addPageItem(Ljava/lang/Object;Landroid/view/Menu;)V",
    )
}
