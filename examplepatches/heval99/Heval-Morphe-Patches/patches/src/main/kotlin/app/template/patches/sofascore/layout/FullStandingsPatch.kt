package app.template.patches.sofascore.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.flashscore.shared.findEnumConstantField
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_STANDINGS_DETAILS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import app.template.patches.sofascore.countries.methodReference
import app.template.patches.sofascore.details.enumWith
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.util.MethodUtil

internal val FULL_STANDINGS = HevalFeature(
    id = "sofascore.full_standings",
    name = "Full standings details",
    description = "Adds team logos and, in football, the goal difference to the Full view of the Standings tab on a phone.",
    category = SofascoreControlsCategory.PAGES,
    default = false,
    icon = "list",
)

/** Columns of the standings table: the constant names of its enum. */
internal val STANDINGS_COLUMNS = listOf("GOALS_STRING_RATIO", "SCORE_DIFF", "POINTS")
internal const val DIFFERENCE_COLUMN = "SCORE_DIFF"

// The generated toString of the standings row layout (card width, mode, isWide, zone inset, font scale): the layout
// is made once per table and says whether header and rows leave room for a logo.
internal object StandingsRowLayoutFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("StandingsRowLayout(cardWidth=")),
)

private fun Instruction.fieldReference() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.creates(type: String) = methodReference()?.let { it.definingClass == type && it.name == "<init>" } == true

private const val WIDE_DP = 580f

private fun Method.code(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

private fun List<Method>.one(what: String): Method =
    singleOrNull() ?: throw PatchException("$what: expected one method, found ${map { "${it.definingClass}->${it.name}" }}")

private fun BytecodePatchContext.mutable(method: Method): MutableMethod =
    mutableClassDefBy(method.definingClass).methods.single { MethodUtil.methodSignaturesMatch(it, method) }

/** Where [difference] is left out of the full table: `if (!sports.contains(sport)) { if (column == SCORE_DIFF) skip }`. */
private fun List<Instruction>.differenceSkip(difference: FieldReference): Int = indices.firstOrNull { at ->
    at >= 3 && this[at].opcode == Opcode.SGET_OBJECT && this[at].fieldReference() == difference &&
        this[at - 1].opcode == Opcode.IF_NEZ && this[at - 2].opcode == Opcode.MOVE_RESULT &&
        this[at - 3].methodReference()?.let { it.definingClass == "Ljava/util/Set;" && it.name == "contains" } == true &&
        this[at + 1].opcode == Opcode.IF_EQ
} ?: -1

// The full table of a phone lacks two things the short one has. The difference column is skipped for every sport but
// a few, and the row layout only leaves room for a logo in the short table or from 580 dp.
@Suppress("unused")
val fullStandingsPatch = sofascoreControls.featurePatch(
    FULL_STANDINGS,
    description = "Adds a switch for team logos and the goal difference in the full standings on a phone.",
    default = true,
) {
    // Validate every site before the first edit.
    classDefBy(SOFASCORE_STANDINGS_DETAILS)
    val layout = StandingsRowLayoutFingerprint.classDef
    val fields = layout.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
    val wide = fields.singleOrNull { it.type == "Z" } ?: throw PatchException("${layout.type} has no single boolean (isWide)")
    val mode = fields.singleOrNull { it.type.startsWith("L") } ?: throw PatchException("${layout.type} has no single object (the table's mode)")
    val modes = classDefBy(mode.type)
    if (modes.superclass != "Ljava/lang/Enum;" || findEnumConstantField(mode.type, modes.methods.single { it.name == "<clinit>" }.code(), "FULL") == null) {
        throw PatchException("${mode.type} has no FULL table")
    }
    val columns = enumWith(DIFFERENCE_COLUMN, STANDINGS_COLUMNS, "standings column")
    val difference = findEnumConstantField(columns.type, columns.methods.single { it.name == "<clinit>" }.code(), DIFFERENCE_COLUMN)
        ?: throw PatchException("${columns.type} has no field for $DIFFERENCE_COLUMN")

    val tables = mutableListOf<Method>()
    val builders = mutableListOf<Method>()
    val cells = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type == layout.type || classDef.type == columns.type) return@classDefForEach
        for (method in classDef.methods) {
            val code = method.code()
            if (code.differenceSkip(difference) > 0) tables += method
            // Another table is always short and never wide; the one meant here compares its width with 580 dp.
            if (code.any { it.creates(layout.type) } && code.any { it is NarrowLiteralInstruction && it.narrowLiteral == WIDE_DP.toRawBits() }) builders += method
            if (AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.any { it.toString() == layout.type } &&
                code.any { insn -> insn.opcode == Opcode.IGET_BOOLEAN && insn.fieldReference()?.let { it.definingClass == layout.type && it.name == wide.name } == true }
            ) cells += method
        }
    }

    // 1. The difference column: the answer of "does this sport's full table have it" goes through the extension.
    val tableMethod = mutable(tables.one("full standings columns"))
    val skip = tableMethod.instructions.toList().differenceSkip(difference)
    val has = (tableMethod.instructions[skip - 2] as OneRegisterInstruction).registerA
    val sport = (tableMethod.instructions[skip - 3] as FiveRegisterInstruction).registerD
    if ((tableMethod.instructions[skip - 1] as OneRegisterInstruction).registerA != has) throw PatchException("the difference column is not skipped by sport")
    tableMethod.requireNoBranchTargetAt(skip - 1, "standings difference")

    // 2. The logos: isWide of a full table's layout.
    val builderMethod = mutable(builders.one("standings row layout"))
    val creates = builderMethod.instructions.withIndex().filter { it.value.creates(layout.type) }
    val (create, made) = creates.singleOrNull() ?: throw PatchException("the standings make ${creates.size} row layouts, expected one")
    val arguments = made.methodReference()!!.parameterTypes.map(CharSequence::toString)
    val modeArgument = arguments.indexOf(mode.type)
    if (made !is RegisterRangeInstruction || arguments.take(modeArgument + 2) != listOf("F", mode.type, "Z") || arguments.count { it == "Z" } != 1) {
        throw PatchException("the standings row layout takes $arguments")
    }
    val modeRegister = made.startRegister + 1 + modeArgument

    // 3. The cells: "font scale > 1" lets their text shrink to the width.
    val cellMethod = mutable(cells.one("standings cells"))
    val asks = cellMethod.instructions.indices.filter { cellMethod.instructions[it].methodReference()?.let { call -> call.name == "getFontScale" && call.returnType == "F" } == true }
    val ask = asks.singleOrNull() ?: throw PatchException("the standings cells ask for the font scale ${asks.size} times, expected once")
    val scale = (cellMethod.instructions[ask + 1] as OneRegisterInstruction).registerA
    val one = cellMethod.instructions[ask + 2]
    val compare = cellMethod.instructions[ask + 3]
    if (cellMethod.instructions[ask + 1].opcode != Opcode.MOVE_RESULT || one !is NarrowLiteralInstruction || one !is OneRegisterInstruction ||
        one.narrowLiteral != 1f.toRawBits() || compare.opcode != Opcode.CMPL_FLOAT ||
        (compare as ThreeRegisterInstruction).let { it.registerB != scale || it.registerC != one.registerA }
    ) throw PatchException("the standings cells do not compare the font scale with 1")
    cellMethod.requireNoBranchTargetAt(ask + 2, "standings cell text")
    val layoutParameter = cellMethod.parameterTypes.map(CharSequence::toString).let { types ->
        types.takeWhile { it != layout.type }.map { if (it == "J" || it == "D") 2 else 1 }.sum()
    }

    tableMethod.addInstructionsChecked(
        skip - 1,
        """
            invoke-static { v$has, v$sport }, $SOFASCORE_STANDINGS_DETAILS->showsDifference(ZLjava/lang/Object;)Z
            move-result v$has
        """.trimIndent(),
    )
    // The two ways to the zone inset both jump here.
    builderMethod.addInstructionsAtControlFlowLabelChecked(
        create,
        """
            invoke-static/range { v$modeRegister .. v${modeRegister + 1} }, $SOFASCORE_STANDINGS_DETAILS->showsLogos(Ljava/lang/Object;Z)Z
            move-result v${modeRegister + 1}
        """.trimIndent(),
    )
    // The register of the 1.0 that follows is free until then.
    val free = one.registerA
    cellMethod.addInstructionsChecked(
        ask + 2,
        """
            move-object/from16 v$free, p$layoutParameter
            iget-object v$free, v$free, ${layout.type}->${mode.name}:${mode.type}
            invoke-static { v$scale, v$free }, $SOFASCORE_STANDINGS_DETAILS->cellScale(FLjava/lang/Object;)F
            move-result v$scale
        """.trimIndent(),
    )
}
