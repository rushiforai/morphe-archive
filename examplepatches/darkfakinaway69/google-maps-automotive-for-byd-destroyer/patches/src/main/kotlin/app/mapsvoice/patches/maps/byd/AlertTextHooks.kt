package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.maps.fieldRef
import app.mapsvoice.patches.maps.isMapsCode
import app.mapsvoice.patches.maps.mutable
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.util.logging.Logger

// The low-battery alert on a route ("Arriving with 6% battery", with "Add charging stop"; owner's photo, 2026-12-21).
// Its texts come from Google's server, so they don't pass through BatteryOnArrivalInfo. The alert's prompt is the one
// class whose constructor loads the "Add charging stop" button text (WAYPOINT_ALERT_PROMPT_FIND_EV_STATIONS); at the end
// of that constructor, every text it stored (CharSequence fields: the title and the line under it) passes through
// HybridBattery.alertText, which changes only a text with a percentage, in Hybrid.

private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val BUTTON = "WAYPOINT_ALERT_PROMPT_FIND_EV_STATIONS"
private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.AlertTextHooks")

internal fun passAlertTexts(hybrid: String) {
    val id = resourceId(ResourceType.STRING, BUTTON).toInt()
    val found = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        val ctor = classDef.methods.filter { it.name == "<init>" }
        if (ctor.any { m -> m.implementation?.instructions?.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == id } == true }) {
            found += classDef
        }
    }
    val classDef = found.singleOrNull() ?: throw PatchException("Expected one prompt loading $BUTTON in its constructor, found ${found.map { it.type }}")
    val method = classDef.methods.filter { it.name == "<init>" }.singleOrNull()
        ?: throw PatchException("${classDef.type} has more than one constructor")
    val instructions = method.implementation!!.instructions.toList()
    // The texts it stores on itself: iput-object into CharSequence fields (its prompt's title and line under it).
    val fields = instructions.filter { it.opcode == Opcode.IPUT_OBJECT }
        .mapNotNull { it.fieldRef() }.filter { it.type == CHAR_SEQUENCE }
        .distinctBy { "${it.definingClass}->${it.name}" }
    if (fields.isEmpty()) throw PatchException("${classDef.type}'s constructor stores no text")
    if (method.implementation!!.registerCount < 1) throw PatchException("${classDef.type}'s constructor has no register")
    val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
    if (returns.isEmpty()) throw PatchException("${classDef.type}'s constructor has no return")
    // p0 is the last register; iget/iput reach v0-v15 only, so p0 must be one of them, or it is copied to v1 first.
    val registers = method.implementation!!.registerCount
    val parameterRegisters = method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } + 1
    val self = registers - parameterRegisters
    if (registers - parameterRegisters < 2) throw PatchException("${classDef.type}'s constructor has too few local registers")
    val m = mutable(classDef, method)
    val code = buildString {
        // At a return the locals are dead: v1 holds this, v0 the text.
        append("move-object/from16 v1, p0\n")
        fields.forEach { f: FieldReference ->
            append("iget-object v0, v1, $f\n")
            append("invoke-static { v0 }, $hybrid->alertText($CHAR_SEQUENCE)$CHAR_SEQUENCE\n")
            append("move-result-object v0\n")
            append("iput-object v0, v1, $f\n")
        }
    }
    returns.reversed().forEach { m.addInstructionsAtControlFlowLabel(it, code) }
    logger.info("Alert texts: ${classDef.type} (${fields.size} texts, this in v$self)")
}
