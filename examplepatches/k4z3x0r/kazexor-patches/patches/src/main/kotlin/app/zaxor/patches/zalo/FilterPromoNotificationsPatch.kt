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
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// 26.12.01: myu.k0()V maps push EXTRA_KEY_TYPE values to channel enum ryu.
// Both the ZALO_VIDEO and SOCIAL_STORY arms load the channel into v4 then jump to `move-object v5, v4`.
private object PromoNotificationDispatcherFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("EXTRA_KEY_TYPE"),
        string("zalo_video_reminder"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "ZALO_VIDEO"),
        string("like_comment"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "SOCIAL_STORY"),
    ),
)

@Suppress("unused")
val filterPromoNotificationsPatch = patch(
    name = "Filter promo notifications",
    description = "Filters Timeline, Stories, and Zalo Video push notifications while keeping message, call, " +
        "friend-request, and birthday notifications intact. Toggleable in Zaxor Settings.",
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
        registerApplied(PatchId.FILTER_PROMO_NOTIFICATIONS)
        check(PromoNotificationDispatcherFingerprint.matchAll(1..1).size == 1)

        val method = PromoNotificationDispatcherFingerprint.method
        val matches = PromoNotificationDispatcherFingerprint.instructionMatches
        val instructions = method.implementation!!.instructions.toList()

        val arms = listOf(matches[2].index, matches[4].index).map { sgetIndex ->
            val gotoIndex = sgetIndex + 1
            val gotoIns = instructions[gotoIndex]
            check(gotoIns.opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)) {
                "Expected goto right after promo channel sget at $sgetIndex, found ${gotoIns.opcode}"
            }
            val channelReg = (instructions[sgetIndex] as OneRegisterInstruction).registerA
            val target = (gotoIns as BuilderOffsetInstruction).target.location.instruction
            check(target != null && target.opcode == Opcode.MOVE_OBJECT) {
                "Expected promo goto target to be move-object, found ${target?.opcode}"
            }
            val moveTarget = target as TwoRegisterInstruction
            check(moveTarget.registerB == channelReg && moveTarget.registerA != channelReg && moveTarget.registerA < 16) {
                "Unexpected promo merge move registers: dst=v${moveTarget.registerA}, src=v${moveTarget.registerB}, channel=v$channelReg"
            }
            gotoIndex to moveTarget.registerA
        }

        // Insert from highest index downward so earlier insertions do not shift later indexes.
        arms.sortedByDescending { it.first }.forEach { (gotoIndex, scratchReg) ->
            method.addInstructionsWithLabels(gotoIndex, """
                invoke-static {}, $ZAXOR_EXTRAS->isPromoNotificationsFiltered()Z
                move-result v$scratchReg
                if-eqz v$scratchReg, :zaxor_allow_promo
                return-void
            """.trimIndent(), ExternalLabel("zaxor_allow_promo", method.getInstruction(gotoIndex)))
        }

        registerHooks(PatchId.FILTER_PROMO_NOTIFICATIONS, method)
        attachZaxorSettings("attachFilterPromoNotifications")
    }
}
