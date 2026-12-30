package app.template.patches.eyecon.notifications

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val CALLER_ID_SERVICES = setOf(
    "Lcom/eyecon/global/Call/CallService;",
    "Lcom/eyecon/global/Others/Tasks/ForegroundLauncherService;",
)

/** Service.STOP_FOREGROUND_REMOVE */
private const val STOP_FOREGROUND_REMOVE = 1

// 2026-12-15 (#206): "Caller Id is active" (CallService d(), channel caller_id_v2), the caller id
// status notification (CallService b()/g(), caller_id_status) and "Starting caller id"
// (ForegroundLauncherService a(), eyecon_services_starter) are foreground-service notifications, all
// started through one wrapper. Users cannot switch these channels off while Eyecon is the default
// dialer, and a channel created switched off does not help: Android raises a foreground-service
// notification's NONE/MIN channel to LOW (emulator run, 2026-12-15). The wrapper now leaves the
// foreground state right after entering it, removing the notification; the services keep running as
// ordinary started services (Android may stop them sooner in the background). Entering the foreground
// first still satisfies startForegroundService's deadline.
@Suppress("unused")
val hideCallerIdNotificationsPatch = bytecodePatch(
    name = "Hide caller ID notifications",
    description = "Hides the 'Caller ID is active' and 'Starting caller ID' notifications. Android may then stop caller ID sooner in the background.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        val wrapper = StartForegroundFingerprint.method
        val wrapperRef = "${wrapper.definingClass}->${wrapper.name}"

        // Only the caller ID services may use the wrapper, or other notifications would vanish too.
        val callers = mutableSetOf<String>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val calls = method.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.definingClass == wrapper.definingClass && ref.name == wrapper.name &&
                        ref.parameterTypes.map(CharSequence::toString) == wrapper.parameterTypes.map(CharSequence::toString)
                } == true
                if (calls) callers += classDef.type
            }
        }
        if (callers.isEmpty() || !CALLER_ID_SERVICES.containsAll(callers)) {
            throw PatchException("Hide caller ID notifications: $wrapperRef is called from $callers, expected only $CALLER_ID_SERVICES")
        }

        val insns = wrapper.instructions.toList()
        val start = insns.withIndex().singleOrNull { (_, insn) ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            insn.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == "Landroid/app/Service;" && ref.name == "startForeground"
        } ?: throw PatchException("Hide caller ID notifications: $wrapperRef has no single startForeground call")
        val call = start.value as FiveRegisterInstruction
        if (insns.getOrNull(start.index + 1)?.opcode != Opcode.RETURN_VOID) {
            throw PatchException("Hide caller ID notifications: $wrapperRef does more after startForeground")
        }
        // startForeground {service, id, notification}: the id register is dead after the call.
        val service = call.registerC
        val id = call.registerD
        if (service > 15 || id > 15) throw PatchException("Hide caller ID notifications: registers v$service/v$id are too high")
        wrapper.requireNoBranchTargetAt(start.index + 1, "return after startForeground")
        wrapper.addInstructionsChecked(
            start.index + 1,
            """
                const/4 v$id, $STOP_FOREGROUND_REMOVE
                invoke-virtual { v$service, v$id }, Landroid/app/Service;->stopForeground(I)V
            """,
        )
    }
}
