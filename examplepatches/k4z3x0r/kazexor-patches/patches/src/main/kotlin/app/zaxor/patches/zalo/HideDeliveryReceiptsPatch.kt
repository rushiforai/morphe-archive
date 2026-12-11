/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/HideDeliveryReceiptsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor ACK policy binder for delivery receipts

package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

internal val hideDeliveryReceiptsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.HIDE_DELIVERY_RECEIPTS)

        val sender = ZaloAckPacketAnchor.resolveAckSender().method
        val originalStart = sender.implementation!!.instructions.first()
        sender.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZALO_MAIN_APP_CLASS->getAppContext()Landroid/content/Context;
                move-result-object v0
                invoke-static {v0, p3, p4}, $ZALO_ACK_PACKET_POLICY->shouldDropDeliveryAck(Landroid/content/Context;II)Z
                move-result v0
                if-eqz v0, :zaxor_original_delivery
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_original_delivery", originalStart),
        )

        registerHooks(PatchId.HIDE_DELIVERY_RECEIPTS, sender)
        attachZaxorSettings("attachDeliveryReceipts")
    }
}
