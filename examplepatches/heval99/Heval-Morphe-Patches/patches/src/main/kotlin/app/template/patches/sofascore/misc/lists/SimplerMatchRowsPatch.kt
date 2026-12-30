package app.template.patches.sofascore.misc.lists

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.previewPicturesPatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import app.template.patches.sofascore.spoiler.EventRowModelToStringFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val SOFASCORE_MATCH_ROWS = "Lapp/template/extension/sofascore/MatchRows;"

private fun rowSwitch(id: String, name: String, description: String) = HevalFeature(
    id = "sofascore.$id",
    name = name,
    description = description,
    category = SofascoreControlsCategory.DISPLAY,
    default = false,
    restartRequired = true,
)

internal val HIDE_TEAM_LOGOS = rowSwitch("hide_team_logos", "Hide team logos", "Hides the team logos in match lists.")
internal val HIDE_ROW_BELL = rowSwitch("hide_row_bell", "Hide the bell in match lists", "Hides the notification bell at the end of each match.")
internal val HIDE_ROW_LIVE_STREAM = rowSwitch("hide_row_live_stream", "Hide live stream icons", "Hides the live stream icon in match lists.")
internal val HIDE_ROW_CROWDSOURCING =
    rowSwitch("hide_row_crowdsourcing", "Hide fan update icons", "Hides the icon of matches whose scores fans can send in.")
internal val MATCH_ROW_FEATURES = listOf(HIDE_TEAM_LOGOS, HIDE_ROW_BELL, HIDE_ROW_LIVE_STREAM, HIDE_ROW_CROWDSOURCING)

private open class ToStringFingerprint(start: String) : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string(start, StringComparisonType.STARTS_WITH)),
)

/** One team's line of a match row, and of a cricket match row. */
private object TeamLineFingerprint : ToStringFingerprint("EventTeamLine(name=")
private object CricketTeamLineFingerprint : ToStringFingerprint("CricketTeamLine(name=")

/** The bell at a row's end; the other thing that can stand there is a won/drawn/lost mark. */
private object RowBellFingerprint : ToStringFingerprint("Bell(key=")

private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference

/** The field a data class's toString prints after [label]: its source name survives there. */
private fun Method.fieldPrintedAs(label: String): FieldReference {
    val code = implementation!!.instructions.toList()
    val at = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == label }
    val next = if (at < 0) null else code.drop(at + 1).firstOrNull { it.fieldRef() != null || it.opcode == Opcode.CONST_STRING }
    return next?.fieldRef() ?: throw PatchException("$definingClass->toString prints no field after \"$label\"")
}

/** The only constructor of [line]'s class starts with MatchRows.logo for its logo. */
private fun BytecodePatchContext.hideLogo(line: Method) {
    val logo = line.fieldPrintedAs(", logo=")
    val constructor = mutableClassDefBy(line.definingClass).methods.singleOrNull { it.name == "<init>" }
        ?: throw PatchException("${line.definingClass} has several constructors, expected one")
    val store = constructor.implementation!!.instructions.singleOrNull { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef() == logo }
        ?: throw PatchException("${line.definingClass}.<init> does not store $logo once")
    val register = (store as OneRegisterInstruction).registerA
    val firstParameter = constructor.implementation!!.registerCount - constructor.parameterTypes.sumOf { if (it == "J" || it == "D") 2L else 1L }.toInt()
    if (register < firstParameter) throw PatchException("${line.definingClass}.<init> stores a local (v$register) as $logo, not a parameter")
    constructor.requireNoBranchTargetAt(0, "team logo")
    constructor.addInstructionsChecked(0, filter("logo", register, logo.type))
}

private fun filter(helper: String, register: Int, type: String) =
    """
        invoke-static/range { v$register .. v$register }, $SOFASCORE_MATCH_ROWS->$helper(Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v$register
        check-cast v$register, $type
    """.trimIndent()

// The match lists are Compose: a row model holds each team's line (with its logo), two small icons and what
// stands at the row's end, and the row's drawing code leaves out whatever is null. The logo is taken out as a
// line is built. The icons are taken out where the drawing code reads them, the bell where the end of the row
// is drawn: the model itself may not lack an end, and a won/drawn/lost mark there stays.
@Suppress("unused")
val simplerMatchRowsPatch = bytecodePatch(
    name = "Simpler match rows",
    description = "Adds switches to hide team logos, the bell and small icons in the main match lists.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch, previewPicturesPatch("sofascore", "hide_team_logos", "hide_row_bell"))

    execute {
        hideLogo(TeamLineFingerprint.method)
        hideLogo(CricketTeamLineFingerprint.method)

        val row = EventRowModelToStringFingerprint.method
        val icons = mapOf(row.fieldPrintedAs(", liveStream=") to "liveStream", row.fieldPrintedAs(", crowdsourcing=") to "crowdsourcing")
        val end = row.fieldPrintedAs(", endAction=").type
        val bell = RowBellFingerprint.method.definingClass

        // The drawing code: static functions of one class.
        val iconReaders = mutableListOf<Method>()
        val endDrawers = mutableListOf<Method>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "V") return@forEach
                val first = method.parameterTypes.firstOrNull()?.toString() ?: return@forEach
                val code = method.implementation?.instructions ?: return@forEach
                if (first == row.definingClass && code.any { it.opcode == Opcode.IGET_OBJECT && it.fieldRef() in icons }) iconReaders += method
                if (first == end && code.any { it.opcode == Opcode.INSTANCE_OF && (it as ReferenceInstruction).reference.toString() == bell }) endDrawers += method
            }
        }
        val reader = mutable(iconReaders, "draw the icons of ${row.definingClass}")
        val drawer = mutable(endDrawers, "draw the end of a row ($end)")

        val reads = reader.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.IGET_OBJECT && it.value.fieldRef() in icons }
        if (reads.map { it.value.fieldRef() }.toSet() != icons.keys) throw PatchException("${reader.name} reads only ${reads.map { it.value.fieldRef() }}")
        reads.reversed().forEach { (index, read) ->
            reader.requireNoBranchTargetAt(index + 1, "match row icon")
            val field = read.fieldRef()!!
            reader.addInstructionsChecked(index + 1, filter(icons.getValue(field), (read as OneRegisterInstruction).registerA, field.type))
        }

        // v0 is a free local at the start; instance-of needs both registers below v16.
        val registers = drawer.implementation!!.registerCount
        if (registers > 16 || registers <= drawer.parameterTypes.size) throw PatchException("${drawer.name} has $registers registers")
        drawer.requireNoBranchTargetAt(0, "match row bell")
        drawer.addInstructionsWithLabelsChecked(
            0,
            """
                instance-of v0, p0, $bell
                if-eqz v0, :stock
                invoke-static { p0 }, $SOFASCORE_MATCH_ROWS->bell(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p0
                check-cast p0, $end
                :stock
                nop
            """.trimIndent(),
        )

        MATCH_ROW_FEATURES.forEach { sofascoreControls.register(it) }
    }
}

private fun BytecodePatchContext.mutable(found: List<Method>, what: String): MutableMethod {
    val method = found.singleOrNull() ?: throw PatchException("${found.size} methods $what, expected one")
    return mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name && it.returnType == method.returnType &&
            it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
    }
}
