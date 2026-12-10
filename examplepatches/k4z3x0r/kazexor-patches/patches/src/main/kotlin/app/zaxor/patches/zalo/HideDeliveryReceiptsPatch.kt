/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val DELIVERY_REQUEST_PACKET = "Lcom/zing/zalocore/connection/socket/RequestPacket;"

private object DeliveryAckFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("seen"),
        string("data"),
        fieldAccess(opcode = Opcode.IPUT_SHORT, definingClass = DELIVERY_REQUEST_PACKET, name = "g"),
        fieldAccess(opcode = Opcode.IPUT_BYTE, definingClass = DELIVERY_REQUEST_PACKET, name = "h"),
    ),
)

@Suppress("unused")
val hideDeliveryReceiptsPatch = patch(
    name = "Hide delivery receipts",
    description = "Suppress outgoing message delivery ACKs when enabled in Zaxor Settings.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.HIDE_DELIVERY_RECEIPTS)
        check(DeliveryAckFingerprint.matchAll(1..1).size == 1)
        val sender = DeliveryAckFingerprint.method
        check(sender.parameters.map { it.type }.take(4) == listOf("Ljava/util/List;", "Z", "I", "I"))
        check(sender.parameters.size == 5)
        check(sender.implementation!!.registerCount >= 8)
        val originalStart = sender.implementation!!.instructions.first()
        sender.addInstructionsWithLabels(0, """
            const/16 v0, 0x66
            if-eq p3, v0, :zaxor_individual_delivery
            const/16 v0, 0xca
            if-eq p3, v0, :zaxor_individual_delivery
            const/16 v0, 0x2781
            if-eq p3, v0, :zaxor_group_delivery
            const/16 v0, 0x27e5
            if-ne p3, v0, :zaxor_original_delivery
            :zaxor_group_delivery
            if-nez p4, :zaxor_original_delivery
            goto :zaxor_check_delivery_setting
            :zaxor_individual_delivery
            const/4 v0, 0x3
            if-ne p4, v0, :zaxor_original_delivery
            :zaxor_check_delivery_setting
            invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
            move-result-object v0
            invoke-static {v0}, $CHAT_OPTIONS->isDeliveryReceiptsHidden(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :zaxor_original_delivery
            return-void
        """.trimIndent(), ExternalLabel("zaxor_original_delivery", originalStart))

        registerHooks(PatchId.HIDE_DELIVERY_RECEIPTS, sender)
        attachZaxorSettings("attachDeliveryReceipts")
    }
}