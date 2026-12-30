package app.template.patches.scores365.matches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.scores365.controls.SCORES365_EXTENSION
import app.template.patches.scores365.controls.Scores365ControlsCategory
import app.template.patches.scores365.controls.scores365Controls
import app.template.patches.scores365.matchpage.fillStub
import app.template.patches.shared.Constants.COMPATIBILITY_365SCORES
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val SCORES365_FINISHED = "Lapp/template/extension/scores365/FinishedMatches;"
private const val GAME = "Lcom/scores365/entitys/GameObj;"
private const val COMPETITION = "Lcom/scores365/entitys/CompetitionObj;"
private const val LIST = "Ljava/util/List;"

internal val HIDE_FINISHED = HevalFeature(
    id = "scores365.hide_finished",
    name = "Hide finished matches",
    description = "Hides today's finished matches on All Scores. My Scores keeps them.",
    category = Scores365ControlsCategory.LEAGUES,
    default = false,
)

/** All Scores: builds the rows of a competition for the whole page (15.0.4: sv.b). */
internal object AllScoresRowsFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("L", "L", COMPETITION, "Z", "L"),
    strings = listOf("AllScoresData", "invalid game found: "),
)

/** All Scores: builds the rows of a competition the user opens (15.0.4: h57.G). */
internal object OpenedCompetitionRowsFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("L", "L", "L", COMPETITION, "L"),
    filters = listOf(fieldAccess(definingClass = GAME, name = "showInHalfExpandedMode", type = "Z")),
)

private fun Instruction.method() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference

/** The section enum: the type with the constants POPULAR, REGULAR and FINAL that [method] compares with. */
private fun BytecodePatchContext.sectionType(method: MutableMethod): String =
    method.instructions.filter { it.opcode == Opcode.SGET_OBJECT }.map { it.field()!! }
        .filter { it.definingClass == it.type }.map { it.type }.distinct()
        .singleOrNull { type ->
            val names = classDefByOrNull(type)?.methods?.singleOrNull { it.name == "<clinit>" }?.implementation?.instructions
                ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.orEmpty()
            names.containsAll(listOf("POPULAR", "REGULAR", "FINAL"))
        } ?: throw PatchException("${method.definingClass}->${method.name}: no single section type")

/**
 * Hands the matches the page asked for to FinishedMatches.filter, with the competition and the section, right
 * before they are listed. Returns the item's match field.
 */
private fun BytecodePatchContext.filterRows(method: MutableMethod): FieldReference {
    val where = "${method.definingClass}->${method.name}"
    val code = method.instructions.toList()
    val asked = code.indices.singleOrNull { index ->
        code[index].method()?.let { it.returnType == LIST && it.parameterTypes.map(CharSequence::toString) == listOf("I", "Z") } == true
    } ?: throw PatchException("$where: no single read of the competition's matches")
    if (code[asked + 1].opcode != Opcode.MOVE_RESULT_OBJECT || code[asked + 2].method()?.name != "iterator") {
        throw PatchException("$where: the matches are not listed right after they are read")
    }
    val matches = (code[asked + 1] as OneRegisterInstruction).registerA
    if ((code[asked + 2] as FiveRegisterInstruction).registerC != matches) throw PatchException("$where: another list is walked")

    // The section: compared with one of the enum's constants after the matches are read, and not written until then.
    val type = sectionType(method)
    val constant = (asked + 2..code.lastIndex).first { code[it].opcode == Opcode.SGET_OBJECT && code[it].field()?.type == type }
    val constantRegister = (code[constant] as OneRegisterInstruction).registerA
    val compare = (constant + 1..minOf(constant + 3, code.lastIndex)).firstOrNull {
        code[it].opcode in setOf(Opcode.IF_EQ, Opcode.IF_NE) &&
            constantRegister in (code[it] as TwoRegisterInstruction).let { test -> listOf(test.registerA, test.registerB) }
    } ?: throw PatchException("$where: the section is not compared")
    val section = (code[compare] as TwoRegisterInstruction).let { if (it.registerA == constantRegister) it.registerB else it.registerA }
    val rewritten = (asked + 1 until compare).any { code[it].opcode.setsRegister() && (code[it] as? OneRegisterInstruction)?.registerA == section }
    if (rewritten || section == matches) throw PatchException("$where: the section register v$section is reused")

    // The item class: what the loop casts to before it reads the match.
    val read = (asked + 2..code.lastIndex).first { code[it].opcode == Opcode.IGET_OBJECT && code[it].field()?.type == GAME }
    val game = code[read].field()!!
    if (code[read - 1].opcode != Opcode.CHECK_CAST) throw PatchException("$where: the items are not cast right before their match is read")

    val insertAt = asked + 2
    method.requireNoBranchTargetAt(insertAt, HIDE_FINISHED.name)
    val competition = method.findFreeRegister(insertAt, matches, section)
    val parameter = method.parameterTypes.indexOfFirst { it.toString() == COMPETITION } + if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    method.addInstructionsChecked(
        insertAt,
        """
            move-object/from16 v$competition, p$parameter
            invoke-static { v$matches, v$competition, v$section }, $SCORES365_FINISHED->filter(${LIST}Ljava/lang/Object;Ljava/lang/Object;)$LIST
            move-result-object v$matches
        """,
    )
    return game
}

/** The names the extension calls by reflection: a rename fails the patch instead of the hook. */
private fun BytecodePatchContext.requireModel() {
    for ((type, name, returnType) in listOf(
        Triple(GAME, "isFinished", "Z"), Triple(GAME, "isAbnormal", "Z"), Triple(GAME, "getSTime", "Ljava/util/Date;"),
        Triple(COMPETITION, "isHalfExpanded", "Z"), Triple(COMPETITION, "getGamesCount", "I"),
    )) {
        val found = classDefBy(type).methods.any {
            it.name == name && it.returnType == returnType && it.parameterTypes.isEmpty() && AccessFlags.PUBLIC.isSet(it.accessFlags)
        }
        if (!found) throw PatchException("$type has no public $name()$returnType")
    }
    if (classDefBy(GAME).fields.none { it.name == "showInHalfExpandedMode" && it.type == "Z" && AccessFlags.PUBLIC.isSet(it.accessFlags) }) {
        throw PatchException("$GAME has no public showInHalfExpandedMode")
    }
}

// 2026-12-24, 15.0.4: the two places where All Scores turns the matches of a competition into rows. The parsed
// response itself stays whole (86 methods read it: match pages, followed matches, updates), and so does My Scores,
// which lists followed teams.
@Suppress("unused")
val hideFinishedMatches365Patch = bytecodePatch(
    name = "Hide finished matches",
    description = "Hides today's finished matches on All Scores.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_365SCORES)

    dependsOn(scores365Controls.patch)

    extendWith(SCORES365_EXTENSION)

    execute {
        requireModel()
        val fields = listOf(AllScoresRowsFingerprint.method, OpenedCompetitionRowsFingerprint.method).map { filterRows(it) }
        val game = fields.distinctBy { "${it.definingClass}->${it.name}" }.singleOrNull()
            ?: throw PatchException("the two row builders read different items: $fields")
        fillStub(
            SCORES365_FINISHED, "gameOf",
            """
                check-cast p0, ${game.definingClass}
                iget-object p0, p0, ${game.definingClass}->${game.name}:$GAME
                return-object p0
            """.trimIndent(),
        )
        scores365Controls.register(HIDE_FINISHED)
    }
}
