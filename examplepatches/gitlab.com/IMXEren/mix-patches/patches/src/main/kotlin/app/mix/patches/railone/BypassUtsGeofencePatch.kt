/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.railone

import app.mix.patches.railone.shared.Constants.COMPATIBILITY_RAILONE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.MethodUtil

// 0.0015 degrees as IEEE-754 double bits.
private const val COORDINATE_OFFSET = "0x3f589374bc6a7efaL"

@Suppress("unused")
val bypassUtsGeofencePatch = patch(
    name = "Spoof UTS geofence location",
    description = "Shifts the location sent to UTS about 150–170 metres north and east and reports it as a normal GPS fix to avoid station and track booking restrictions.",
) {
    compatibleWith(COMPATIBILITY_RAILONE)

    execute {
        val method = GeolocatorLocationMapFingerprint.method
        val results = listOf("getLatitude", "getLongitude")
            .map { name ->
                val call = method.indexOfFirstInstructionOrThrow {
                    opcode == Opcode.INVOKE_VIRTUAL &&
                        isLocationCoordinateGetter(getReference<MethodReference>(), name)
                }
                val result = call + 1
                require(method.instructions.getOrNull(result)?.opcode == Opcode.MOVE_RESULT_WIDE) {
                    "Location.$name call has no wide result"
                }
                result
            }
        val targets = results.map { (method.instructions[it] as OneRegisterInstruction).registerA }
        val temp = findFreeCoordinatePair(method, results, targets)
        val edits = results.map { index ->
            val target = (method.instructions[index] as OneRegisterInstruction).registerA
            index + 1 to """
                const-wide v$temp, $COORDINATE_OFFSET
                add-double v$target, v$target, v$temp
            """
        } + findMockedFlagEdit(method)
        for ((index, instructions) in edits.sortedByDescending { it.first }) {
            method.addInstructions(index, instructions)
        }
    }
}

private fun findMockedFlagEdit(method: MutableMethod): Pair<Int, String> {
    val mockedKey = method.indexOfFirstInstructionOrThrow {
        opcode == Opcode.CONST_STRING && getReference<StringReference>()?.string == "is_mocked"
    }
    val valueOfIndex = (mockedKey - 1 downTo 0).firstOrNull { index ->
        val instruction = method.instructions[index]
        instruction.opcode == Opcode.INVOKE_STATIC &&
            instruction.getReference<MethodReference>()?.toString() ==
                "Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;"
    } ?: error("Missing is_mocked Boolean.valueOf call")
    val register = (method.instructions[valueOfIndex] as FiveRegisterInstruction).registerC
    return valueOfIndex to "const/4 v$register, 0x0"
}

private fun findFreeCoordinatePair(method: MutableMethod, results: List<Int>, targets: List<Int>): Int {
    targets.forEach { require(it in 0..254) { "Coordinate result pair cannot be encoded in add-double" } }
    val localCount = (method.implementation?.registerCount
        ?: error("Missing implementation while offsetting coordinates")) - MethodUtil.getParameterRegisterCount(method)
    val excluded = targets.flatMap { listOf(it, it + 1) }.toSet()
    // Ask Morphe's liveness-aware provider about each half at both insertion points.
    return (0 until minOf(localCount - 1, 255)).firstOrNull { candidate ->
        val pair = setOf(candidate, candidate + 1)
        if (pair.any { it in excluded }) return@firstOrNull false
        val otherRegisters = (0 until method.implementation!!.registerCount).filter { it !in pair }
        results.all { result ->
            val provider = try {
                method.getFreeRegisterProvider(result + 1, 2, otherRegisters)
            } catch (_: IllegalArgumentException) {
                return@all false // Morphe reports no free registers for this candidate.
            }
            provider.availableCount() >= 2 &&
                setOf(provider.getFreeRegister(), provider.getFreeRegister()) == pair
        }
    }
        ?: error("No free local register pair while offsetting coordinates")
}
