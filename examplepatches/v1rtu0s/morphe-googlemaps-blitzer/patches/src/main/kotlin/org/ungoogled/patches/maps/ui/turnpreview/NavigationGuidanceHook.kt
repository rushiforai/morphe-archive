package org.ungoogled.patches.maps.ui.turnpreview

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.ungoogled.patches.maps.ui.sharedExtensionPatch

/**
 * Shared guidance hook: Maps' guidance publisher already produces the live guided route
 * (null when stopped) before notifying its own listeners. Forwarding to GuidanceBus lets
 * Android Auto and Navigation turn preview share one hook without calling each other.
 */
internal val navigationGuidanceHookPatch = bytecodePatch(
    description = "Forwards Maps' live guided route updates to GuidanceBus.",
) {
    dependsOn(sharedExtensionPatch)

    execute {
        val publish = mutableClassDefBy("Lblrr;").methods.singleOrNull {
            it.name == "b" && it.parameterTypes.map(CharSequence::toString) == listOf("Lblqy;") && it.returnType == "V"
        } ?: throw PatchException("Maps' guidance state publisher was not found")
        val instructions = publish.implementation!!.instructions.toList()
        val lookup = instructions.indices.singleOrNull { index ->
            val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Lcagw;" && ref.name == "br" && ref.returnType == "Lbmgp;" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("Lblqy;")
        } ?: throw PatchException("Maps' guidance publisher no longer reads the guided route")
        val result = instructions.getOrNull(lookup + 1)
        if (result?.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Maps' guided route result was not found")
        }
        val route = (result as OneRegisterInstruction).registerA
        publish.addInstructions(
            lookup + 2,
            "invoke-static/range {v$route .. v$route}, Lorg/ungoogled/ui/GuidanceBus;->publish(Ljava/lang/Object;)V",
        )
    }
}
