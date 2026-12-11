/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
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
