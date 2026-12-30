package app.template.patches.flashscore.lineup

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.flashscore.competitions.fieldAfter
import app.template.patches.flashscore.controls.FlashscoreControlsCategory
import app.template.patches.flashscore.controls.flashscoreControls
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val LINEUP_RATINGS = "Lapp/template/extension/flashscore/LineupRatings;"

/** The line-up component models keep their names (Compose previews and view-model wiring refer to them). */
private const val MODELS = "Lflashplatform/components/match/lineups/MatchLineupsParticipant"
internal const val LINEUP_ROW = "${MODELS}RowContentComponentModel;"
internal const val LINEUP_FIELD_PLAYER = "${MODELS}FieldComponentModel\$MatchRatingAndIncidents;"
internal const val LINEUP_FIELD_AVERAGE = "${MODELS}FieldComponentModel\$AverageRating;"
internal const val LINEUP_SUBSTITUTIONS = "${MODELS}SubstitutionsRowContentComponentModel;"

/** Labels of the rating in the toString of the data the models are built from. */
internal const val RATING_VALUE = ", ratingValue="
internal const val RATING_INPUT = ", ratingInput="
internal const val AVERAGE_RATING_VALUE = "AverageRating(ratingValue="

internal val HIDE_LINEUP_RATINGS = HevalFeature(
    id = "flashscore.lineup_hide_ratings",
    name = "Hide line-up ratings",
    description = "Hides the player ratings in match line-ups.",
    category = FlashscoreControlsCategory.MATCH_PAGE,
    default = false,
    restartRequired = false,
    icon = "eye_off",
)

private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.stringRef() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

/** One spot where a model's constructor holds a rating: right before instruction [index], in [register]. */
private class RatingSite(val constructor: MutableMethod, val index: Int, val register: Int, val type: String)

private fun BytecodePatchContext.constructor(model: String): MutableMethod {
    val found = mutableClassDefBy(model).methods.filter { it.name == "<init>" && it.implementation != null && it.parameterTypes.isNotEmpty() }
    return found.singleOrNull() ?: throw PatchException("$model has ${found.size} constructors with parameters, expected one")
}

/** The one read of a rating in [constructor]: of the field that the data class's toString prints after [label]. */
private fun BytecodePatchContext.ratingRead(constructor: MutableMethod, label: String): RatingSite {
    val insns = constructor.instructions.toList()
    val reads = insns.indices.mapNotNull { i ->
        val field = insns[i].fieldRef()?.takeIf { insns[i].opcode == Opcode.IGET_OBJECT } ?: return@mapNotNull null
        val toString = classDefByOrNull(field.definingClass)?.methods?.firstOrNull {
            it.name == "toString" && it.parameterTypes.isEmpty() && it.implementation?.instructions?.any { insn -> insn.stringRef() == label } == true
        } ?: return@mapNotNull null
        (i to field).takeIf { toString.fieldAfter(label, field.definingClass, Opcode.IGET_OBJECT).name == field.name }
    }
    val (at, field) = reads.singleOrNull()
        ?: throw PatchException("${constructor.definingClass}: ${reads.size} reads of the rating (\"$label\"), expected one")
    constructor.requireNoBranchTargetAt(at + 1, "Line-up rating hook")
    return RatingSite(constructor, at + 1, (insns[at] as OneRegisterInstruction).registerA, field.type)
}

// Hide line-up ratings (2026-12-24, owner request): the app draws line-ups without ratings when a competition has none, so
// each place that reads a rating gets null while the switch is on (LineupRatings.filter).
// 1. The list row: the constructor's last parameter (null: no badge).
// 2. The pitch: a player's rating (null: no badge) and, in the average view, the season average (null: the app's grey dash).
// 3. The substitutions list: the same two (null: no badge; a dash).
@Suppress("unused")
val hideLineupRatingsPatch = flashscoreControls.featurePatch(
    HIDE_LINEUP_RATINGS,
    description = "Adds a switch to hide player ratings in line-ups.",
    default = true,
) {
    classDefBy(LINEUP_RATINGS)

    // Find every site before the first edit.
    val row = constructor(LINEUP_ROW)
    val rowInsns = row.instructions.toList()
    val rating = row.implementation!!.registerCount - 1
    val ratingType = row.parameterTypes.last().toString()
    if (!ratingType.startsWith("L") || ratingType.startsWith("Ljava/")) throw PatchException("$LINEUP_ROW: the last parameter is $ratingType, not the rating")
    // The stock constructor must check that parameter for null: the line-ups without ratings.
    if (rowInsns.none { (it.opcode == Opcode.IF_EQZ || it.opcode == Opcode.IF_NEZ) && (it as OneRegisterInstruction).registerA == rating }) {
        throw PatchException("$LINEUP_ROW no longer accepts a row without a rating")
    }
    row.requireNoBranchTargetAt(0, "Line-up rating hook")

    val substitutions = constructor(LINEUP_SUBSTITUTIONS)
    val sites = listOf(
        RatingSite(row, 0, rating, ratingType),
        ratingRead(constructor(LINEUP_FIELD_PLAYER), RATING_VALUE),
        ratingRead(constructor(LINEUP_FIELD_AVERAGE), AVERAGE_RATING_VALUE),
        ratingRead(substitutions, RATING_INPUT),
        ratingRead(substitutions, AVERAGE_RATING_VALUE),
    )

    // Later index first, so the earlier sites of one constructor stay valid.
    sites.sortedByDescending { it.index }.forEach { site ->
        site.constructor.addInstructionsChecked(
            site.index,
            """
                invoke-static/range { v${site.register} .. v${site.register} }, $LINEUP_RATINGS->filter(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v${site.register}
                check-cast v${site.register}, ${site.type}
            """,
        )
    }
}
