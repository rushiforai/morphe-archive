package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

// Keeps the traffic lines on the map when you zoom in close, part of the core patch (TrafficLines has the why). In
// 26.11.300005.E:
// - Maps' ZoomTableManager (vei) holds the lists of zoom levels that Google's server sends, one per kind of tile (aicn) and
//   some for a region only. Its one lookup, a(viewport, kind), returns the list (veh: a sorted byte[], made from an int[]).
//   A layer asks it for the tiles to draw (ums.a) and for their parents and children (umx.e).
// - At the lookup's return the list goes through a new method of that class: for the traffic lines it returns one without
//   the closest levels, made with Maps' own constructor and kept by TrafficLines.
// The class is found by its trace name, the kind by the name of the traffic lines' constant. Every count must match.

private const val TRAFFIC_LINES = "Lapp/morphe/extension/mapsautomotive/patches/TrafficLines;"
private const val ZOOM_TABLES_TRACE = "ZoomTableManager.onParametersChanged"
private const val TRAFFIC_TILES = "GMM_TRAFFIC_CAR"
private const val SHORTER_LIST = "morpheTrafficZooms"
private const val ANY = "Ljava/lang/Object;"
private val trafficLinesLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.TrafficLinesHooks")

private fun noTrafficLines(message: String): Nothing = throw PatchException("Traffic lines: $message")
private fun Method.trafficCode() = implementation?.instructions?.toList() ?: emptyList()
private fun Method.trafficTypes() = parameterTypes.map { it.toString() }
private fun Method.holds(text: String) = trafficCode().any { stringReferenceOf(it)?.string == text }

internal fun BytecodePatchContext.keepTrafficLines() {
    requireExtensionMethod(TRAFFIC_LINES, "list", listOf(ANY, ANY, "[B"), ANY)
    requireExtensionMethod(TRAFFIC_LINES, "levels", listOf("[B"), "[I")
    requireExtensionMethod(TRAFFIC_LINES, "keep", listOf(ANY, ANY), "V")
    val managers = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith("Lapp/morphe/extension/") && classDef.methods.any { it.holds(ZOOM_TABLES_TRACE) }) managers += classDef
    }
    val manager = managers.singleOrNull() ?: noTrafficLines("expected one class with \"$ZOOM_TABLES_TRACE\", found ${managers.joinToString { it.type }}")

    // The lookup (viewport, kind of tile): list.
    val lookups = manager.methods.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.size == 2 && it.returnType.startsWith("L") }
    val lookup = lookups.singleOrNull() ?: noTrafficLines("expected one lookup in ${manager.type}, found ${lookups.joinToString()}")
    val kind = lookup.trafficTypes()[1]
    if (classDefByOrNull(kind)?.methods?.any { it.name == "<clinit>" && it.holds(TRAFFIC_TILES) } != true) noTrafficLines("$kind has no $TRAFFIC_TILES")
    val levels = zoomLevels(lookup.returnType)

    val code = lookup.trafficCode()
    val index = code.indices.singleOrNull { code[it].opcode == Opcode.RETURN_OBJECT } ?: noTrafficLines("expected one return in $lookup")
    if (index in jumpTargets(lookup, code)) noTrafficLines("a jump leads to the return in $lookup")
    // The kind is the last parameter, so the last register; the code must leave it there.
    val kindRegister = lookup.implementation!!.registerCount - 1
    if (code.any { writes(it, kindRegister) }) noTrafficLines("$lookup reuses the register of its last parameter")
    val listRegister = (code[index] as OneRegisterInstruction).registerA
    if (kindRegister > 15 || listRegister > 15) noTrafficLines("$lookup has the registers $listRegister and $kindRegister")

    mutableMethodOf(lookup).addInstructions(
        index,
        """
            invoke-static { v$listRegister, v$kindRegister }, ${manager.type}->$SHORTER_LIST(${lookup.returnType}$kind)${lookup.returnType}
            move-result-object v$listRegister
        """.trimIndent(),
    )
    mutableClassDefBy(manager).methods.add(shorterList(manager.type, lookup.returnType, kind, levels))
    trafficLinesLogger.info("Traffic lines: $lookup, levels ${levels.definingClass}->${levels.name}")
}

/** Whether [instruction] writes [register], including as the high half of a wide value. */
private fun writes(instruction: Instruction, register: Int): Boolean {
    if (!instruction.opcode.setsRegister()) return false
    val first = (instruction as? OneRegisterInstruction)?.registerA ?: return false
    return first == register || instruction.opcode.setsWideRegister() && first + 1 == register
}

/** The list's levels: its one byte[], filled by its constructor from an int[]. */
private fun BytecodePatchContext.zoomLevels(list: String): Field {
    val type = classDefByOrNull(list) ?: noTrafficLines("no $list")
    val fields = type.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
    val constructors = type.methods.filter { it.name == "<init>" }
    if (fields.map { it.type } != listOf("[B") || !AccessFlags.PUBLIC.isSet(fields[0].accessFlags) ||
        constructors.map { it.trafficTypes() } != listOf(listOf("[I")) || !AccessFlags.PUBLIC.isSet(constructors[0].accessFlags)
    ) {
        noTrafficLines("unexpected list $list: fields ${fields.joinToString { it.type }}, constructors ${constructors.joinToString()}")
    }
    return fields[0]
}

private fun shorterList(manager: String, list: String, kind: String, levels: Field) = ImmutableMethod(
    manager, SHORTER_LIST, listOf(list, kind).map { ImmutableMethodParameter(it, null, null) }, list,
    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(4),
).toMutable().apply {
    addInstructionsWithLabels(
        0,
        """
            iget-object v0, p0, $list->${levels.name}:[B
            invoke-static { p0, p1, v0 }, $TRAFFIC_LINES->list($ANY$ANY[B)$ANY
            move-result-object v1
            if-nez v1, :known
            invoke-static { v0 }, $TRAFFIC_LINES->levels([B)[I
            move-result-object v0
            new-instance v1, $list
            invoke-direct { v1, v0 }, $list-><init>([I)V
            invoke-static { p0, v1 }, $TRAFFIC_LINES->keep($ANY$ANY)V
            :known
            check-cast v1, $list
            return-object v1
        """.trimIndent(),
    )
}
