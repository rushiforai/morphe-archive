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

private const val TIMELINE_VIEW = "Lcom/zing/zalo/social/presentation/timeline/view/TimelineView;"

internal val hideFeedAdsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.HIDE_FEED_ADS)
        val matches = ZaloPolicyKernel.findFeedTimelineListUpdateSites(TIMELINE_VIEW)
        check(matches.size == 1) { "Expected one feed list update, found ${matches.size}" }
        val match = matches.single()
        ZaloPolicyKernel.bindSingleObjectFilter(
            method = match.method,
            insertionIndex = match.insertionIndex,
            reg = match.listRegister,
            helperClass = FEED_ADS,
            helperMethod = "filterFeedAds",
            typeDescriptor = "Ljava/util/List;",
        )

        registerHooks(PatchId.HIDE_FEED_ADS, match.method)
        attachZaxorSettings("attachFeedAds")
    }
}
