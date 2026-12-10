/*
 * Copyright (C) 2026 HushTelegram contributors
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ghost-mode request gate adapted from HushTelegram's SendRequestGate:
 * https://github.com/SysAdminDoc/HushTelegram
 *
 * Every Telegram request funnels through ConnectionsManager.sendRequestInternal,
 * which serializes the TL object and calls native_sendRequest. A four-instruction
 * gate at its start asks GhostMode whether the request should stay on the phone.
 */
package app.morphe.patches.telegraph
import app.morphe.patches.telegraph.signature.spoofSignaturePatch

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CONNECTIONS_MANAGER = "Lorg/telegram/tgnet/ConnectionsManager;"
private const val GHOST_MODE = "Lapp/morphe/extension/telegraph/ghost/GhostMode;"
private const val GHOST_MODE_DROP = "$GHOST_MODE->drop(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z"

@Suppress("unused")
val ghostModePatch = bytecodePatch(
    name = "Ghost mode",
    description = "Hides your online status and keeps messages unread until you reply in the chat.",
    default = true
) {
    compatibleWith(TelegraphCompatibility.TELEGRAPH)
    dependsOn(spoofSignaturePatch)
    extendWith("extensions/extension.mpe")

    val sendRequestInternalFingerprint = Fingerprint(
        definingClass = CONNECTIONS_MANAGER,
        name = "sendRequestInternal",
        returnType = "V",
        parameters = listOf(
            "Lorg/telegram/tgnet/TLObject;",
            "Lorg/telegram/tgnet/RequestDelegate;",
            "Lorg/telegram/tgnet/RequestDelegateTimestamp;",
            "Lorg/telegram/tgnet/QuickAckDelegate;",
            "Lorg/telegram/tgnet/WriteToSocketDelegate;",
            "I",
            "I",
            "I",
            "Z",
            "I",
        ),
        filters = listOf(
            methodCall(
                definingClass = "Lorg/telegram/tgnet/TLObject;",
                name = "serializeToStream",
            ),
            methodCall(
                definingClass = CONNECTIONS_MANAGER,
                name = "native_sendRequest",
            ),
        ),
    )

    execute {
        // Fail early if the extension was not merged.
        mutableClassDefBy(GHOST_MODE)

        val method = sendRequestInternalFingerprint.method
        if (AccessFlags.STATIC.isSet(method.accessFlags)) {
            throw PatchException("ConnectionsManager.sendRequestInternal must be an instance method")
        }
        val implementation = method.implementation
            ?: throw PatchException("ConnectionsManager.sendRequestInternal has no implementation")

        // The gate writes v0 and passes p0..p2. Require a real local register so v0
        // cannot alias the manager/request/callback parameter registers.
        val parameterRegisters = 1 + method.parameterTypes.sumOf { parameter ->
            if (parameter.toString() == "J" || parameter.toString() == "D") 2 else 1
        }
        if (implementation.registerCount - parameterRegisters < 1) {
            throw PatchException("ConnectionsManager.sendRequestInternal has no local register for the gate")
        }

        // Idempotency: a second application must not stack gates, because the first
        // gate consumes the one-pass bypass and the second would drop the held read.
        val alreadyGated = implementation.instructions.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == GHOST_MODE && reference.name == "drop"
        }
        if (alreadyGated) return@execute

        val before = implementation.instructions.size
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p2}, $GHOST_MODE_DROP
                move-result v0
                if-eqz v0, :ghost_send
                return-void
            """,
            ExternalLabel("ghost_send", method.getInstruction(0)),
        )

        // Smali can silently drop an instruction it cannot build; require the whole gate.
        if (implementation.instructions.size - before != 4) {
            throw PatchException("Ghost mode request gate did not compile whole")
        }
    }
}
