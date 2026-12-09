/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.misc.notification

import app.jellyfinsta.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PENDING_INTENT_CLASS = "Landroid/app/PendingIntent;"
private const val FLAG_IMMUTABLE = 0x04000000
private val GET_BROADCAST_PARAMETERS =
    listOf(
        "Landroid/content/Context;",
        "I",
        "Landroid/content/Intent;",
        "I",
    )

private object NotificationTokenRegistrationFingerprint : Fingerprint(
    returnType = "Landroid/os/Bundle;",
    strings =
        listOf(
            "com.google.iid.TOKEN_REQUEST",
            "com.google.example.invalidpackage",
        ),
    filters =
        listOf(
            methodCall(
                opcode = Opcode.INVOKE_STATIC,
                definingClass = PENDING_INTENT_CLASS,
                name = "getBroadcast",
                parameters = GET_BROADCAST_PARAMETERS,
                returnType = PENDING_INTENT_CLASS,
            ),
        ),
)

@Suppress("unused")
val fixNotificationRegistrationCrashPatch =
    patch(
        description =
            "Prevents Instagram from crashing on launch while setting up push notifications on Android 12 and later.",
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)

        execute {
            NotificationTokenRegistrationFingerprint.let {
                val match = it.instructionMatches.first()
                it.method.ensureImmutablePendingIntentFlags(match.index, match.methodReference)
            }
        }
    }

internal fun MutableMethod.ensureImmutablePendingIntentFlags(
    callIndex: Int,
    reference: MethodReference,
) {
    val registers = getInstruction(callIndex).registersUsed
    if (registers.size < 4) return

    // Skip if another bundle (e.g. Piko) already loaded FLAG_IMMUTABLE into the flags register.
    val flagsRegisterAlreadySet =
        (callIndex - 1 downTo 0)
            .asSequence()
            .map { getInstruction(it) }
            .takeWhile { instr ->
                instr.opcode == Opcode.CONST ||
                    instr.opcode == Opcode.CONST_HIGH16 ||
                    instr.opcode == Opcode.CONST_16 ||
                    instr.opcode == Opcode.CONST_4 ||
                    instr.opcode == Opcode.NOP
            }.any { instr ->
                instr is OneRegisterInstruction &&
                    instr.registerA == registers[3] &&
                    instr is WideLiteralInstruction &&
                    (instr.wideLiteral.toInt() and FLAG_IMMUTABLE) == FLAG_IMMUTABLE
            }
    if (flagsRegisterAlreadySet) return

    val flagsRegister =
        try {
            getFreeRegisterProvider(
                index = callIndex,
                numberOfFreeRegistersNeeded = 1,
                *registers.toIntArray(),
            ).getFreeRegister()
        } catch (_: IllegalArgumentException) {
            return
        }

    replaceInstruction(
        callIndex,
        "invoke-static {v${registers[0]}, v${registers[1]}, " +
            "v${registers[2]}, v$flagsRegister}, $reference",
    )
    addInstruction(callIndex, "const v$flagsRegister, $FLAG_IMMUTABLE")
}
