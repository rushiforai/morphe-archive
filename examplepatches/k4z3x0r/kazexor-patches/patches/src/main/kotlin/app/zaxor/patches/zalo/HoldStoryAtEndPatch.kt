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
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

private object StoryAutoAdvanceFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("49153092"),
        methodCall(
            definingClass = "Lcom/zing/zalo/social/features/story/main/ui/StoryDetailsView;",
            parameters = listOf("Z"),
            returnType = "Z",
        ),
    ),
)

@Suppress("unused")
val holdStoryAtEndPatch = patch(
    name = "Hold stories at end",
    description = "Opt-in toggle in Zaxor Settings that stops Stories from automatically advancing to the next story when the timer completes, while keeping manual tap and swipe navigation untouched.",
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
        registerApplied(PatchId.HOLD_STORIES_AT_END)
        check(StoryAutoAdvanceFingerprint.matchAll(1..1).size == 1)
        val method = StoryAutoAdvanceFingerprint.method
        val impl = method.implementation!!
        check(impl.registerCount - 1 >= 1) { "Story auto-advance callback has no free local register" }
        val first = impl.instructions.first()
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isHoldStoriesAtEndEnabled()Z
                move-result v0
                if-eqz v0, :zaxor_hold_story_orig
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_hold_story_orig", first),
        )
        registerHooks(PatchId.HOLD_STORIES_AT_END, method)
        attachZaxorSettings("attachHoldStoriesAtEnd")
    }
}
