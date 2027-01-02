/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/HideDeliveryReceiptsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / KazeXor ACK policy binder for delivery receipts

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
        val msgTypeField = ZaloAckPacketAnchor.resolveAckMsgTypeFieldName()
        val originalStart = sender.implementation!!.instructions.first()
        sender.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZALO_MAIN_APP_CLASS->getAppContext()Landroid/content/Context;
                move-result-object v0
                invoke-static {v0, p1, p3, p4}, $ZALO_ACK_PACKET_POLICY->filterDeliveryAckList(Landroid/content/Context;Ljava/util/List;II)Ljava/util/List;
                move-result-object v0
                if-eqz v0, :zaxor_drop_delivery
                move-object/from16 p1, v0
                goto :zaxor_original_delivery
                :zaxor_drop_delivery
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_original_delivery", originalStart),
        )

        bakeStringStub(ZALO_ACK_PACKET_POLICY, "bakedMsgTypeField", msgTypeField)
        registerHooks(PatchId.HIDE_DELIVERY_RECEIPTS, sender)
        attachZaxorSettings("attachDeliveryReceipts")
    }
}
