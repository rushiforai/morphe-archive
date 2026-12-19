/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

internal val hideMessageAdsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.HIDE_ADS_IN_MESSAGES)
        val matches = ZaloPolicyKernel.findAdRowInsertionSites("zinstant_ads")
        check(matches.size == 1) { "Expected one Messages ad row builder, found ${matches.size}" }
        val match = matches.single()
        val instructions = match.method.implementation!!.instructions.toList()
        ZaloPolicyKernel.bindContextBooleanSkipGate(
            method = match.method,
            insertionIndex = match.insertionIndex,
            continueTarget = instructions[match.insertionIndex],
            skipTarget = instructions[match.skipTargetIndex],
            scratchReg = match.scratchRegister,
            helperClass = MESSAGES_TAB,
            predicateMethod = "isMessageAdsHidden",
            labelPrefix = "zaxor_msg_ad",
        )

        registerHooks(PatchId.HIDE_ADS_IN_MESSAGES, match.method)
        attachZaxorSettings("attachMessageAds")
    }
}
