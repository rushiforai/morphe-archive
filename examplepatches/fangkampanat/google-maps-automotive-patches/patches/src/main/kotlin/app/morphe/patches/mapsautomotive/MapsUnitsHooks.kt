package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

// Miles or kilometres as Maps shows them, part of the BYD battery patch (its dialog and the speed on the map) and of HUD and
// instrument cluster (the distances the car shows); each works without the other. One class
// of Maps writes every distance text, and one of its methods picks the unit: the car's own setting (a car property these
// cars do not have), else the unit that came with the distance, else the language's. The hook gives the first two to
// MapsUnits as the method starts and changes nothing.
//   300005.E: qbi (its c(String) reads the language's "imperial" / "imperial_yards"), b(aisu) picks, h(sup) reads the
//   car's setting; aisu is the unit (KILOMETERS, MILES, MILES_YARDS, REGIONAL).
// Required: a missing anchor, an ambiguity or an unknown layout fails the patch.

private const val MAPS_UNITS_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/MapsUnits;"
private val LANGUAGE_UNITS = listOf("imperial", "imperial_yards")
private val UNIT_NAMES = listOf("KILOMETERS", "MILES", "MILES_YARDS")
private val mapsUnitsLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.MapsUnitsHooks")

private fun Method.strings() = implementation?.instructions?.mapNotNull {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
}?.toSet().orEmpty()

internal val mapsUnitsPatch = bytecodePatch {
    dependsOn(automotiveMicroGPatch)
    execute { followMapsUnits() }
}

private fun BytecodePatchContext.followMapsUnits() {
    requireExtensionMethod(MAPS_UNITS_CLASS, "picked", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "V")

    val writers = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
        if (classDef.methods.any { it.strings().containsAll(LANGUAGE_UNITS) }) writers += classDef.type
    }
    val writer = writers.singleOrNull()
        ?: throw PatchException("Expected one class that writes distances, found ${writers.joinToString()}")

    // The one method that takes a unit and returns one.
    val pick = classDefByOrNull(writer)!!.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.size == 1 &&
            method.parameterTypes.single().toString() == method.returnType &&
            classDefByOrNull(method.returnType)?.methods?.any {
                it.name == "<clinit>" && it.strings().containsAll(UNIT_NAMES)
            } == true
    }.let { it.singleOrNull() ?: throw PatchException("Expected one method picking the unit in $writer, found ${it.joinToString()}") }

    // "setting = read(...); if (setting == null) ...": the given unit is still in its parameter there.
    val code = pick.implementation!!.instructions.toList()
    val given = pick.implementation!!.registerCount - 1
    val read = code.indices.singleOrNull {
        code[it].opcode == Opcode.INVOKE_STATIC &&
            ((code[it] as ReferenceInstruction).reference as MethodReference).returnType == pick.returnType
    } ?: throw PatchException("$pick does not read the car's setting once")
    val setting = (code.getOrNull(read + 1) as? OneRegisterInstruction)?.registerA
    val check = code.getOrNull(read + 2)
    if (code[read + 1].opcode != Opcode.MOVE_RESULT_OBJECT || check?.opcode !in setOf(Opcode.IF_EQZ, Opcode.IF_NEZ) ||
        (check as OneRegisterInstruction).registerA != setting || setting == given || given > 15 ||
        // Nothing before it but the setting's reader from a field.
        code.take(read).any { it.opcode != Opcode.IGET_OBJECT || (it as OneRegisterInstruction).registerA == given } ||
        (code[read] as? Instruction35c)?.registerCount != 1
    ) {
        throw PatchException("Unexpected start of $pick")
    }
    mutableMethodOf(pick).addInstructions(
        read + 2,
        "invoke-static { v$setting, v$given }, $MAPS_UNITS_CLASS->picked(Ljava/lang/Object;Ljava/lang/Object;)V",
    )
    mapsUnitsLogger.info("Maps' units: $pick at ${read + 2}, setting v$setting, given v$given")
}
