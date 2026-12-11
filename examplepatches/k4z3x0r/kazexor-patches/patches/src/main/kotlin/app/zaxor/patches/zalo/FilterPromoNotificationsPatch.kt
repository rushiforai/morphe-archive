/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/FilterPromoNotificationsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor ZaloPolicyKernel promo notification filter

package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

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

internal val filterPromoNotificationsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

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

        arms.sortedByDescending { it.first }.forEachIndexed { armIdx, (gotoIndex, scratchReg) ->
            ZaloPolicyKernel.bindVoidEarlyReturnAt(
                method = method,
                insertionIndex = gotoIndex,
                scratchReg = scratchReg,
                helperClass = ZAXOR_EXTRAS,
                predicateMethod = "isPromoNotificationsFiltered",
                labelName = "zaxor_allow_promo_$armIdx",
            )
        }

        registerHooks(PatchId.FILTER_PROMO_NOTIFICATIONS, method)
        attachZaxorSettings("attachFilterPromoNotifications")
    }
}
