package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

// Part of the Send to car patch: a sent trip opens on the display Maps is on. Maps' Send to car push handler
// opens a sent trip at once through its sent-trip helper (gnw in 26.11.300005.E), whose start is
// startActivity(Intent, ActivityOptions.makeBasic().setLaunchDisplayId(0).toBundle()) with a new-task intent:
// the trip always lands on the main display. With Maps in a
// launcher's frame (a virtual display) that pulled Maps out of the frame, full screen. The setLaunchDisplayId
// call is replaced 1:1 by SendToCarDisplay.launchDisplay, which keeps 0 unless the last MapsActivity is on
// another display. The helper is the one the Send to car patch found. Required: one helper start with exactly
// one setLaunchDisplayId, or the patch fails.

private const val SEND_TO_CAR_DISPLAY_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/SendToCarDisplay;"
private const val ACTIVITY_OPTIONS = "Landroid/app/ActivityOptions;"
private const val INTENT_TYPE = "Landroid/content/Intent;"
private const val BUNDLE = "Landroid/os/Bundle;"
private val sendToCarDisplayLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.SendToCarDisplayPatch")

internal fun BytecodePatchContext.keepTripOnMapsDisplay(helper: String) {
    requireExtensionMethod(SEND_TO_CAR_DISPLAY_CLASS, "launchDisplay", listOf(ACTIVITY_OPTIONS, "I"), ACTIVITY_OPTIONS)
    val starts = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type != helper) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions ?: return@forEach
            if (code.any { it.calls(null, "startActivity", listOf(INTENT_TYPE, BUNDLE)) } &&
                code.any { it.setsLaunchDisplay() }
            ) starts += method
        }
    }
    val start = starts.singleOrNull()
        ?: throw PatchException("Expected one start on a launch display in $helper, found ${starts.map { it.name }}")
    val mutable = mutableMethodOf(start)
    val code = mutable.implementation!!.instructions
    val sites = code.indices.filter { code[it].setsLaunchDisplay() }
    val index = sites.singleOrNull()
        ?: throw PatchException("Expected one setLaunchDisplayId in $helper->${start.name}, found ${sites.size}")
    val call = code[index] as FiveRegisterInstruction
    if (call.registerCount != 2) {
        throw PatchException("Unexpected setLaunchDisplayId call in $helper->${start.name}")
    }
    mutable.replaceInstruction(
        index,
        "invoke-static { v${call.registerC}, v${call.registerD} }, " +
            "$SEND_TO_CAR_DISPLAY_CLASS->launchDisplay(${ACTIVITY_OPTIONS}I)$ACTIVITY_OPTIONS",
    )
    sendToCarDisplayLogger.info("Send to car display: $helper->${start.name} setLaunchDisplayId at $index replaced")
}

private fun Instruction.setsLaunchDisplay(): Boolean = calls(ACTIVITY_OPTIONS, "setLaunchDisplayId", listOf("I"))

private fun Instruction.calls(definingClass: String?, name: String, parameters: List<String>): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL) return false
    val reference = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return (definingClass == null || reference.definingClass == definingClass) && reference.name == name &&
        reference.parameterTypes.map { it.toString() } == parameters
}
