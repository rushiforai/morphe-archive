package app.gwp.patches.google.chat

import app.gwp.patches.shared.Constants.COMPATIBILITY_GOOGLE
import app.gwp.patches.shared.Constants.GOOGLE_17_86_SA
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val INTERVAL_LOG = "pollingIntervalSeconds: %d"
private const val JOB_LOG = "Polling is already running"
private const val DURATION = "Lj\$/time/Duration;"

private fun Instruction.referenceValue() = (this as? ReferenceInstruction)?.reference

private fun stateType(anchor: String) =
    classDefByStrings(anchor, StringComparisonType.EQUALS).singleOrNull()
        ?: throw PatchException("Missing or ambiguous Gemini state: $anchor")

@Suppress("unused")
val refreshPendingChatsPatch = patch(
    name = "Refresh stalled chats",
    description = "Uses Gemini's existing 15-second refresh timer for pending replies with no polling schedule. " +
        "Reloads the last turn in the open chat without resending the prompt.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = requireNotNull(COMPATIBILITY_GOOGLE.name),
        packageName = requireNotNull(COMPATIBILITY_GOOGLE.packageName),
        apkFileType = COMPATIBILITY_GOOGLE.apkFileType,
        appIconColor = COMPATIBILITY_GOOGLE.appIconColor,
        targets = listOf(COMPATIBILITY_GOOGLE.targets.single { it.version == GOOGLE_17_86_SA }),
    ))

    execute {
        val observer = stateType(INTERVAL_LOG)
        val method = mutableClassDefBy(observer).methods.singleOrNull { method ->
            method.name == "invokeSuspend" && method.implementation?.instructions?.any {
                (it.referenceValue() as? StringReference)?.string == JOB_LOG
            } == true
        } ?: throw PatchException("Missing or ambiguous Gemini polling job guard")
        val body = method.implementation!!.instructions.toList()
        val idle = stateType("Idle(hasError=false)")
        val waiting = stateType("AwaitResponse")
        val pending = stateType("InProgress(type=")
        val streaming = stateType("ResponseStreaming(isMessageTreeCompleted=")
        val completed = streaming.fields.singleOrNull { it.type == "Z" }
            ?: throw PatchException("Cannot identify the stream completion bit")
        val state = body.firstOrNull { it.opcode == Opcode.IGET_OBJECT && (it as TwoRegisterInstruction).registerA == 2 }
            ?.referenceValue() as? FieldReference ?: throw PatchException("Missing current chat state")
        val progress = classDefByOrNull(state.definingClass) ?: throw PatchException("Missing chat progress type")

        // The null schedule is the fall-through just before the shared single-job guard.
        // All non-null schedules jump over it. v2 is overwritten at the join, v9 holds null.
        val index = body.indices.singleOrNull { i ->
            val move = body[i] as? TwoRegisterInstruction
            move?.opcode == Opcode.MOVE_OBJECT && move.registerA == 7 && move.registerB == 9 &&
                body.getOrNull(i - 1)?.opcode == Opcode.GOTO && body.getOrNull(i + 1)?.opcode == Opcode.CONST_4
        } ?: throw PatchException("Could not identify the missing polling schedule")
        val interval = body[index - 2].referenceValue() as? FieldReference
            ?: throw PatchException("Missing native chat refresh interval")
        val manager = classDefByOrNull(interval.definingClass) ?: throw PatchException("Missing polling manager")
        val init = manager.methods.single { it.name == "<clinit>" }.implementation!!.instructions.toList()
        val slow = init.indexOfFirst { it.opcode == Opcode.SPUT_OBJECT && it.referenceValue() == interval }
        val current = body.first { it.referenceValue() == state } as TwoRegisterInstruction
        val history = progress.fields.singleOrNull { it.type == "Z" } ?: throw PatchException("Missing history state")
        val active = body.indexOfFirst { it.opcode == Opcode.INSTANCE_OF }
        val timeout = body.indices.singleOrNull { i ->
            val load = body[i]
            load.opcode == Opcode.CONST_WIDE_16 && (load as WideLiteralInstruction).wideLiteral == 300L &&
                (load as OneRegisterInstruction).registerA == 11 &&
                body[i + 1].referenceValue().toString() == "$DURATION->ofSeconds(J)$DURATION"
        } ?: throw PatchException("Missing native polling deadline")

        // This layout is specific to the tested ARM64 build. Reject a changed register
        // assignment rather than injecting a reload into a different coroutine.
        if (current.registerB != 1 ||
            progress.fields.filter { it.type == state.type }.map { it.name } != listOf("a", state.name) ||
            body.getOrNull(active)?.referenceValue().toString() != pending.type ||
            body.getOrNull(index - 13)?.referenceValue().toString() != idle.type ||
            (body[index - 11].referenceValue() as? MethodReference)?.returnType != "Z" ||
            body[index - 9].opcode != Opcode.IF_EQZ || body[index - 4].opcode != Opcode.IGET_BOOLEAN ||
            (body[index - 4] as TwoRegisterInstruction).registerA != 2 ||
            body[index - 3].opcode != Opcode.IF_EQZ || (body[index - 3] as OneRegisterInstruction).registerA != 2 ||
            (body[index - 3] as OffsetInstruction).codeOffset != body.subList(index - 3, index).sumOf { it.codeUnits } ||
            state.type !in waiting.interfaces || state.type !in idle.interfaces ||
            streaming.interfaces != pending.interfaces ||
            pending.interfaces.singleOrNull()?.let { classDefByOrNull(it)?.interfaces?.contains(state.type) } != true ||
            body[index - 2].opcode != Opcode.SGET_OBJECT || interval.type != DURATION ||
            (body[index - 2] as OneRegisterInstruction).registerA != 7 ||
            init.getOrNull(slow - 3)?.referenceValue().toString() != "$DURATION->ofSeconds(J)$DURATION" ||
            (init.getOrNull(slow - 4) as? WideLiteralInstruction)?.wideLiteral != 15L ||
            active !in 1 until index || timeout <= index ||
            body.subList(active, index).any { it is OneRegisterInstruction && it.registerA == 14 }) {
            throw PatchException("Unexpected Gemini chat polling layout")
        }

        // v14 is free on the start-job path. Only the unscheduled fallback gets a
        // 30-minute window for long research. Native schedules keep their five minutes.
        method.addInstructionsWithLabels(
            timeout + 1,
            """
                if-eqz v14, :nativeTimeout
                const-wide/16 v11, 1800
            """,
            ExternalLabel("nativeTimeout", method.getInstruction(timeout + 1)),
        )

        // The existing job waits before reloading, serializes requests and is canceled
        // when the visible chat stops. Skip live-stream recovery during history loads and after completion.
        method.addInstructionsWithLabels(
            index + 1,
            """
                iget-boolean v8, v1, $history
                if-nez v8, :native
                iget-object v2, v1, $state
                instance-of v8, v2, ${waiting.type}
                if-nez v8, :fallback
                instance-of v8, v2, ${pending.type}
                if-nez v8, :fallback
                instance-of v8, v2, ${streaming.type}
                if-eqz v8, :native
                check-cast v2, ${streaming.type}
                iget-boolean v8, v2, $completed
                if-nez v8, :native
                :fallback
                const/4 v14, 0x1
                sget-object v7, $interval
            """,
            ExternalLabel("native", method.getInstruction(index + 1)),
        )
        // An async turn (including research) may outlive its stream. The native pending-turn
        // predicate has already excluded empty chats, failed turns and finished responses.
        // If both idle timers are off, fall through to the same slow timer with the fallback deadline.
        method.replaceInstruction(index - 3, "xor-int/lit8 v14, v2, 0x1")
        method.addInstructions(active, "const/4 v14, 0x0")
    }
}
