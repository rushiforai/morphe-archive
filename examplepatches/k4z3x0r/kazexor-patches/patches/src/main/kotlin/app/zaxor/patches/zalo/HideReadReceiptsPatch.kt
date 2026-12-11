/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/HideReadReceiptsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor ACK policy binder for read receipts

package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private object ChatDrawerButtonFingerprint : Fingerprint(
    definingClass = ZALO_CHAT_VIEW,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "zds_ic_list_1_line_24"),
        methodCall(definingClass = "Landroid/view/View;", name = "bringToFront"),
    ),
)

internal val hideReadReceiptsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.HIDE_READ_RECEIPTS)

        val binding = ZaloAckPacketAnchor.resolveAckSender()
        val seenAck = binding.method
        val ackStart = seenAck.implementation!!.instructions.first()
        seenAck.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZALO_MAIN_APP_CLASS->getAppContext()Landroid/content/Context;
                move-result-object v0
                invoke-static {v0, p2, p3}, $ZALO_ACK_PACKET_POLICY->evaluateReadReceipt(Landroid/content/Context;ZI)I
                move-result v0
                if-eqz v0, :zaxor_original_ack
                const/4 v1, 0x2
                if-ne v0, v1, :zaxor_downgrade_delivery
                if-eqz p5, :zaxor_seen_done
                invoke-static {}, $ZALO_ACK_PACKET_POLICY->emptyAckPayload()Lorg/json/JSONObject;
                move-result-object v0
                invoke-virtual {p5, v0}, ${binding.callbackType}->${binding.callbackMethodName}(Ljava/lang/Object;)V
                :zaxor_seen_done
                return-void
                :zaxor_downgrade_delivery
                const/16 p2, 0x0
            """.trimIndent(),
            ExternalLabel("zaxor_original_ack", ackStart),
        )

        attachZaxorSettings("attachReadReceipts")

        check(ChatDrawerButtonFingerprint.matchAll(1..1).size == 1)
        val drawerRefresh = ChatDrawerButtonFingerprint.method
        check(drawerRefresh.implementation!!.registerCount >= 1)
        drawerRefresh.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $MARK_AS_READ->rememberAttachTarget(Ljava/lang/Object;)V",
        )
        val hookedDrawer = app.zaxor.patches.shared.insertSafeReturnVoidHook(
            drawerRefresh,
            "invoke-static {}, $MARK_AS_READ->attachPending()V",
            "Zalo/ChatDrawerButton",
        )
        check(hookedDrawer > 0)
        registerHooks(PatchId.HIDE_READ_RECEIPTS, seenAck, drawerRefresh)
    }
}
