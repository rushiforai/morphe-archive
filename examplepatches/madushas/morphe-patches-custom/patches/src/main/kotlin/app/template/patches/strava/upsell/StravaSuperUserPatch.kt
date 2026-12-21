package app.template.patches.strava.upsell


import app.template.patches.shared.patchLog
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.template.patches.strava.shared.*

/**
 * Debug-only unlock for Strava's own inspection console. The resource patch
 * decides whether the activity is exported; this removes its finish() gate.
 */
internal fun BytecodePatchContext.applyStravaSuperUserUnlock() {
    if (!morpheSuConsole) return

    val onCreate = mutableClassDefBy("Lcom/strava/view/superuser/SuperUserToolsActivity;")
        .methods
        .first { it.name == "onCreate" }
    val impl = checkNotNull(onCreate.implementation)

    var finishGateRemoved = false
    impl.instructions.forEachIndexed { index, instruction ->
        val isActivityFinish = !finishGateRemoved &&
            instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            (instruction.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Landroid/app/Activity;" && reference.name == "finish"
            } == true

        if (isActivityFinish) {
            impl.replaceInstruction(index, BuilderInstruction10x(Opcode.NOP))
            for (back in 1..6) {
                val previous = impl.instructions[index - back]
                if (previous.opcode == Opcode.IF_NEZ) {
                    impl.replaceInstruction(index - back, BuilderInstruction10x(Opcode.NOP))
                    break
                }
            }
            finishGateRemoved = true
        }
    }

    if (!finishGateRemoved) {
        throw PatchException("SuperUserTools finish() gate not found.")
    }

    patchLog("Morphe settings: SuperUserTools console unlocked")
}
