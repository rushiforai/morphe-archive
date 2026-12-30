package app.template.patches.fotmob.lineups

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.fotmob.models.ModelSource
import app.template.patches.fotmob.models.modelSource
import app.template.patches.fotmob.models.toStringField
import app.template.patches.fotmob.spoiler.fieldRef
import app.template.patches.fotmob.spoiler.stringRef
import app.template.patches.fotmob.spoiler.writesRegister
import app.template.patches.shared.Constants.COMPATIBILITY_FOTMOB
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val LINE_UPS = "Lapp/template/extension/fotmob/LineUps;"
private const val LINEUP = "Lcom/fotmob/models/lineup/"
internal const val T_PERFORMANCE = "${LINEUP}PlayerPerformance;"
internal const val T_LINEUP_TEAM = "${LINEUP}LineupTeam;"
internal const val T_LINEUP_PLAYER = "${LINEUP}LineupPlayer;"
internal const val T_LINEUP_FILTER = "${LINEUP}LineupFilter;"
internal const val T_EVENT_TYPES = "[${LINEUP}PlayerEventType;"

private fun option(key: String, label: String, name: String, description: String) = HevalFeature(
    id = "fotmob.lineup_hide_$key",
    name = name,
    description = description,
    checklist = "Hide in line-ups",
    label = label,
    category = FotMobControlsCategory.MATCH_PAGE,
    default = false,
)

internal val LINE_UP_FEATURES = listOf(
    option("ratings", "Ratings", "Hide ratings in line-ups", "Hides player and team ratings in match line-ups."),
    option("events", "Event icons", "Hide event icons in line-ups", "Hides goals, cards and substitutions on the pitch in match line-ups."),
)

/** The model fields the drawing code reads, by their toString labels. */
internal class LineUpFields(
    val rating: FieldReference,
    val best: FieldReference,
    val substitutions: FieldReference,
    val teamRating: FieldReference,
)

/** One read of a field by the drawing code: the method, the `iget`, and the register of its LineupFilter parameter (-1 without). */
private class Read(val method: MutableMethod, val index: Int, val filter: Int)

/** The register of [method]'s one LineupFilter parameter, which nothing may overwrite; null without such a parameter. */
internal fun filterRegister(method: Method): Int? {
    val at = method.parameterTypes.indexOfFirst { it.toString() == T_LINEUP_FILTER }
    if (at < 0) return null
    val code = method.implementation ?: return null
    val words = method.parameterTypes.map { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    val register = code.registerCount - words.sum() + words.take(at).sum()
    return register.takeIf { code.instructions.none { insn -> insn.writesRegister(register) } }
        ?: throw PatchException("${method.definingClass}->${method.name}: the filter's register v$register is overwritten")
}

private fun FieldReference.isReadBy(method: Method) = method.implementation?.instructions?.any {
    (it.opcode == Opcode.IGET_OBJECT || it.opcode == Opcode.IGET_BOOLEAN) && it.fieldRef()?.same(this) == true
} == true

private fun FieldReference.same(other: FieldReference) = definingClass == other.definingClass && name == other.name && type == other.type

private fun MutableMethod.readsOf(field: FieldReference) = instructions.withIndex()
    .filter { (_, insn) -> insn.opcode.name.startsWith("iget") && insn.fieldRef()?.same(field) == true }.map { it.index }

/** Whether [method] (static, without a result) is Compose code that draws from a [parameters] start. */
private fun draws(method: Method, vararg parameters: String) = AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
    method.name != "<init>" && method.parameterTypes.take(parameters.size).map(CharSequence::toString) == parameters.toList()

private fun BytecodePatchContext.drawingMethods(wanted: (Method) -> Boolean): List<MutableMethod> {
    val found = mutableListOf<Method>()
    classDefForEach { cls ->
        if (!cls.type.startsWith("Lcom/fotmob/models/") && !cls.type.startsWith("Lapp/template/")) found += cls.methods.filter(wanted)
    }
    return found.map { method ->
        mutableClassDefBy(method.definingClass).methods.single {
            it.name == method.name && it.returnType == method.returnType &&
                it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
        }
    }
}

// 2026-12-24. FotMob has one set of Compose methods that draw a line-up (245: wu7 for the players, lk8.p for the team's
// row). The patch changes what those read and leaves the models alone, so the player sheet, the statistics tab and the
// ratings of other screens stay. Every value it takes away is one the stock code already handles as missing:
//  1. ratings: before each read of PlayerPerformance's rating (null) and best-player mark (false) in the two methods that
//     draw a player's badge and spoken text. Both know the LineupFilter: the team of the week uses the same code and
//     keeps its ratings (LineUps.hidesRatings);
//  2. the team's average rating: the one read of LineupTeam's rating;
//  3. event icons: PlayerPerformance's (PlayerEventType...)ArrayList, which only the drawing code calls (goals, own
//     goals, assists, cards), answers an empty list, and the substitution list on the way to its icon is null. The
//     minutes in the list of substitutes stay.
@Suppress("unused")
val hideInLineUpsPatch = bytecodePatch(
    name = "Hide in line-ups",
    description = "Adds switches that hide ratings and event icons in match line-ups.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    dependsOn(fotMobControls.patch)

    execute {
        classDefBy(LINE_UPS)
        val fields = lineUpFields(modelSource())
        if (classDefBy(T_LINEUP_FILTER).methods.none { m -> m.name == "<clinit>" && m.implementation?.instructions?.any { it.stringRef() == "TOTW" } == true }) {
            throw PatchException("$T_LINEUP_FILTER has no TOTW constant any more")
        }

        // Find every site before the first edit.
        val badges = drawingMethods { method ->
            T_LINEUP_FILTER in method.parameterTypes.map(CharSequence::toString) && draws(method) &&
                (fields.rating.isReadBy(method) || fields.best.isReadBy(method))
        }
        val ratingReads = badges.flatMap { method ->
            val filter = filterRegister(method)!!
            listOf(fields.rating, fields.best).map { field ->
                val index = method.readsOf(field).singleOrNull()
                    ?: throw PatchException("${method.definingClass}->${method.name}: expected one read of PlayerPerformance.${field.name}")
                Read(method, index, filter)
            }
        }
        if (badges.size != 2) throw PatchException("expected two methods that draw a line-up rating, found ${badges.map { "${it.definingClass}->${it.name}" }}")
        val team = singleRead(drawingMethods { draws(it, T_LINEUP_TEAM) && fields.teamRating.isReadBy(it) }, fields.teamRating)
        val swaps = singleRead(drawingMethods { draws(it, T_LINEUP_PLAYER, T_LINEUP_FILTER) && fields.substitutions.isReadBy(it) }, fields.substitutions)
        val events = mutableClassDefBy(T_PERFORMANCE).methods.singleOrNull {
            it.returnType == "Ljava/util/ArrayList;" && it.parameterTypes.map(CharSequence::toString) == listOf(T_EVENT_TYPES)
        } ?: throw PatchException("$T_PERFORMANCE: expected one ($T_EVENT_TYPES)ArrayList method")
        if (events.implementation!!.registerCount < 3) throw PatchException("$T_PERFORMANCE->${events.name} has no local register")

        // 1. Players' ratings and best-player marks.
        ratingReads.sortedByDescending { it.index }.forEach { it.hideRating() }

        // 2. The team's rating, 3. substitutions: through a helper of the value's own type.
        team.passThrough("teamRating(Ljava/lang/Double;)Ljava/lang/Double;")
        swaps.passThrough("substitutions(Ljava/util/List;)Ljava/util/List;")

        // 3. Goals, assists and cards.
        events.addInstructionsWithLabelsChecked(
            0,
            """
                invoke-static { }, $LINE_UPS->events()Ljava/util/ArrayList;
                move-result-object v0
                if-eqz v0, :heval_stock
                return-object v0
            """.trimIndent(),
            ExternalLabel("heval_stock", events.getInstruction(0)),
        )

        LINE_UP_FEATURES.forEach { fotMobControls.register(it) }
    }
}

internal fun lineUpFields(source: ModelSource): LineUpFields {
    val performance = source.cls(T_PERFORMANCE)
    fun field(label: String, type: String) = toStringField(performance, label, source).also {
        if (it.type != type) throw PatchException("PlayerPerformance$label is ${it.type}, expected $type")
    }
    return LineUpFields(
        rating = field("PlayerPerformance(rating=", "Ljava/lang/Double;"),
        best = field(", playerOfTheMatch=", "Z"),
        substitutions = field(", substitutionEvents=", "Ljava/util/List;"),
        teamRating = toStringField(source.cls(T_LINEUP_TEAM), ", rating=", source).also {
            if (it.type != "Ljava/lang/Double;") throw PatchException("LineupTeam.rating is ${it.type}")
        },
    )
}

private fun singleRead(methods: List<MutableMethod>, field: FieldReference): Read {
    val method = methods.singleOrNull()
        ?: throw PatchException("${field.definingClass}->${field.name}: ${methods.size} drawing methods read it, expected one")
    val index = method.readsOf(field).singleOrNull()
        ?: throw PatchException("${method.definingClass}->${method.name}: expected one read of ${field.definingClass}->${field.name}")
    return Read(method, index, -1)
}

/** The value just read goes through LineUps.[helper] in its own register; a jump to the next instruction runs it too. */
private fun Read.passThrough(helper: String) {
    val v = "v${(method.getInstruction(index) as TwoRegisterInstruction).registerA}"
    method.addInstructionsAtControlFlowLabelChecked(
        index + 1,
        "invoke-static/range { $v .. $v }, $LINE_UPS->$helper\nmove-result-object $v",
    )
}

/**
 * In front of the read (and for jumps to it): while the ratings are hidden for this filter, the read's own target gets
 * 0 (null or false) and the read is skipped. That register is free up to the read, which overwrites it.
 */
private fun Read.hideRating() {
    val read = method.getInstruction(index) as TwoRegisterInstruction
    if (read.registerA == read.registerB) {
        throw PatchException("${method.definingClass}->${method.name}: the read at $index overwrites its own object")
    }
    val v = "v${read.registerA}"
    method.addInstructionsAtControlFlowLabelChecked(
        index,
        """
            invoke-static/range { v$filter .. v$filter }, $LINE_UPS->hidesRatings(Ljava/lang/Object;)Z
            move-result $v
            if-eqz $v, :heval_stock
            const/4 $v, 0x0
            goto :heval_done
        """.trimIndent(),
        ExternalLabel("heval_stock", method.getInstruction(index)),
        ExternalLabel("heval_done", method.getInstruction(index + 1)),
    )
}
