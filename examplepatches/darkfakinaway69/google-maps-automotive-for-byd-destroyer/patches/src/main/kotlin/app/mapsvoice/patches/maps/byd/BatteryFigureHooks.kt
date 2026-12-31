package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.maps.fieldRef
import app.mapsvoice.patches.maps.isPartOfMaps
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.stringRef
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

// What Maps makes of its battery figure for a route (owner, 2026-12-28). Its value BatteryOnArrival (named in its toString)
// holds the battery level (BatteryLevel, whose last whole number is the percentage) and a state worked out from it: charging
// stop required, low, high.
// - It shows no text below -99%, so a hybrid's far trip had no battery and no fuel: its one question for that (compares with
//   -99) passes through HybridBattery.figureHidden.
// - The state makes "Charging required" and "Out of battery range": at the end of the constructor it becomes "high" where
//   HybridBattery.noCharging says so.
// And the map's "End of battery range" marker (its class loads that text): it isn't shown where HybridBattery.hideRangeEnd says so.

private const val ARRIVAL = "BatteryOnArrival(batteryLevel="
private const val LEVEL = "BatteryLevel(batteryLevelWh="
private const val PERCENTAGE = ", displayBatteryPercentage="
private const val HIGH = "HIGH_BATTERY_ON_ARRIVAL"
private const val READER = "Invalid number for destinationIndex: %d, needs to be [0, %d)."
private const val RANGE_END = "EV_END_OF_BATTERY_RANGE_CALLOUT_TEXT"
private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.BatteryFigureHooks")

internal fun Method.code(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()

/** The one class of Maps with a method naming [text]. */
internal fun mapsClassNaming(text: String): ClassDef {
    val found = mutableListOf<ClassDef>()
    classDefForEach { c -> if (isPartOfMaps(c.type) && c.methods.any { m -> m.code().any { it.stringRef() == text } }) found += c }
    return found.singleOrNull() ?: throw PatchException("Expected one class naming '$text', found ${found.map { it.type }}")
}

/** The fields of a value, by the words its toString puts before each. */
internal fun ClassDef.fieldsByLabel(): Map<String, FieldReference> {
    val fields = mutableMapOf<String, FieldReference>()
    var words: String? = null
    methods.first { it.name == "toString" && it.parameterTypes.isEmpty() }.code().forEach { instruction ->
        words = instruction.stringRef() ?: words
        val field = instruction.fieldRef() ?: return@forEach
        words?.takeIf { field.definingClass == type }?.let { fields.putIfAbsent(it, field) }
    }
    return fields
}

/** The one of them after [label]. */
internal fun ClassDef.labelled(label: String): FieldReference =
    fieldsByLabel()[label] ?: throw PatchException("$type names no '$label'")

/** Where the percentage of a route is: how Maps' reader is asked for it, and the two fields to it. */
internal class RouteFigure(val ask: MethodReference, val level: FieldReference, val percent: FieldReference)

internal fun passBatteryFigures(hybrid: String): RouteFigure {
    val arrival = mapsClassNaming(ARRIVAL)
    val level = mapsClassNaming(LEVEL)
    val percent = level.labelled(PERCENTAGE)
    val levelField = arrival.fields.filter { it.type == level.type }.singleOrNull()
        ?: throw PatchException("Expected one ${level.type} in ${arrival.type}")

    // Its text is left out below -99%.
    val hidden = arrival.methods.filter { m ->
        m.returnType == "Z" && m.parameterTypes.isEmpty() && m.code().any { (it as? NarrowLiteralInstruction)?.narrowLiteral == -99 }
    }.singleOrNull() ?: throw PatchException("Expected one question about -99 in ${arrival.type}")
    val question = mutable(arrival, hidden)
    hidden.code().withIndex().filter { it.value.opcode == Opcode.RETURN }.reversed().forEach { (at, i) ->
        val v = (i as OneRegisterInstruction).registerA
        question.addInstructionsAtControlFlowLabel(at, "invoke-static/range { v$v .. v$v }, $hybrid->figureHidden(Z)Z\nmove-result v$v")
    }

    // The state: an enum of four, each made with its name and stored right after.
    val state = mapsClassNaming(HIGH)
    val clinit = state.methods.single { it.name == "<clinit>" }.code()
    val high = clinit.drop(clinit.indexOfFirst { it.stringRef() == HIGH }).firstOrNull { it.opcode == Opcode.SPUT_OBJECT && it.fieldRef()?.type == state.type }
        ?.fieldRef() ?: throw PatchException("No $HIGH in ${state.type}")
    val stateField = arrival.fields.filter { it.type == state.type }.singleOrNull()
        ?: throw PatchException("Expected one ${state.type} in ${arrival.type}")
    val ctor = arrival.methods.filter { it.name == "<init>" }.singleOrNull() ?: throw PatchException("Expected one constructor in ${arrival.type}")
    val end = ctor.code().withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }.singleOrNull()
        ?: throw PatchException("Expected one return in ${arrival.type}'s constructor")
    // Its parameters are used up by then: p1 is free.
    if (ctor.implementation!!.registerCount > 16) throw PatchException("${arrival.type}'s constructor uses too many registers")
    mutable(arrival, ctor).addInstructionsWithLabels(
        end,
        """
            iget-object p1, p0, $levelField
            iget p1, p1, $percent
            invoke-static { p1 }, $hybrid->noCharging(I)Z
            move-result p1
            if-eqz p1, :as_is
            sget-object p1, $high
            iput-object p1, p0, $stateField
            :as_is
            nop
        """,
    )

    // Maps' reader of a route's figure, kept for the alert check (BatteryAlertHooks.kt).
    val reader = mapsClassNaming(READER)
    val ask = reader.methods.filter { m -> m.code().any { it.stringRef() == READER } }.singleOrNull()
        ?.takeIf { it.returnType == arrival.type && it.parameterTypes.map(CharSequence::toString).drop(1) == listOf("I", "Ljava/lang/Integer;") }
        ?: throw PatchException("${reader.type} has no reader (route, place, lowest) of ${arrival.type}")
    val made = reader.methods.filter { it.name == "<init>" }.singleOrNull() ?: throw PatchException("Expected one constructor in ${reader.type}")
    mutable(reader, made).apply {
        made.code().withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.reversed().forEach { (at, _) ->
            addInstructionsAtControlFlowLabel(at, "invoke-static/range { p0 .. p0 }, $hybrid->keepFigures(Ljava/lang/Object;)V")
        }
    }
    logger.info("Battery figures: ${arrival.type}->${hidden.name}, state ${high.name}, reader ${reader.type}->${ask.name}")
    return RouteFigure(ask, levelField, percent)
}

/** The "End of battery range" marker: the method that shows it (public, without parameters) builds it with its own method taking the slope. */
internal fun passRangeEnd(hybrid: String) {
    val id = resourceId(ResourceType.STRING, RANGE_END).toInt()
    val found = mutableListOf<ClassDef>()
    classDefForEach { c ->
        if (isPartOfMaps(c.type) && c.methods.any { m -> m.code().any { (it as? NarrowLiteralInstruction)?.narrowLiteral == id } }) found += c
    }
    val marker = found.singleOrNull() ?: throw PatchException("Expected one class loading $RANGE_END, found ${found.map { it.type }}")
    val build = marker.methods.single { m -> m.code().any { (it as? NarrowLiteralInstruction)?.narrowLiteral == id } }
    val show = marker.methods.filter { m ->
        m.parameterTypes.isEmpty() && m.returnType == "V" && m.code().any { i -> i.methodRef()?.let { it.definingClass == marker.type && it.name == build.name && it.parameterTypes.size == build.parameterTypes.size } == true }
    }.singleOrNull() ?: throw PatchException("Expected one method showing ${marker.type}'s marker")
    if (show.implementation!!.registerCount < 2) throw PatchException("$show has no free register")
    mutable(marker, show).addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $hybrid->hideRangeEnd()Z
            move-result v0
            if-eqz v0, :shown
            return-void
            :shown
            nop
        """,
    )
    logger.info("End of battery range: ${marker.type}->${show.name}")
}
