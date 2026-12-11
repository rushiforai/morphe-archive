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
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

private object FeedVideoEnableFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(string("feedVideoEnable")),
)

internal val hideFeedVideoSectionPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.HIDE_VIDEO_SECTION_IN_TIMELINE)
        check(FeedVideoEnableFingerprint.matchAll(1..1).size == 1)
        val method = FeedVideoEnableFingerprint.method
        val impl = method.implementation!!
        check(impl.registerCount >= 1)
        val first = impl.instructions.first()
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isFeedVideoSectionHidden()Z
                move-result v0
                if-eqz v0, :zaxor_allow_feed_video
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_allow_feed_video", first),
        )
        registerHooks(PatchId.HIDE_VIDEO_SECTION_IN_TIMELINE, method)
        attachZaxorSettings("attachFeedVideoSection")
    }
}
