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
import app.morphe.patcher.literal
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

// 26.12.01: o3c.v(int, String) sends story-view socket command 1343 (single view);
// o3c.w(int, int, String) sends command 1356 (batch/story view).
private object StoryViewReportSingleFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;"),
    filters = listOf(literal(1343)),
)

private object StoryViewReportBatchFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "I", "Ljava/lang/String;"),
    filters = listOf(literal(1356)),
)

@Suppress("unused")
val hideStoryViewsPatch = patch(
    name = "Hide story views",
    description = "Watch others' Zalo Stories anonymously without sending seen/view reports, toggleable in Zaxor Settings.",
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
        registerApplied(PatchId.HIDE_STORY_VIEWS)
        check(StoryViewReportSingleFingerprint.matchAll(1..1).size == 1)
        check(StoryViewReportBatchFingerprint.matchAll(1..1).size == 1)

        val single = StoryViewReportSingleFingerprint.method
        val batch = StoryViewReportBatchFingerprint.method
        check(single.definingClass == batch.definingClass) {
            "Expected story view handlers in one class, found ${single.definingClass} and ${batch.definingClass}"
        }

        listOf(single, batch).forEach { method ->
            val impl = method.implementation!!
            check(impl.registerCount - method.parameterTypes.size - 1 >= 1) {
                "Story view handler ${method.name} has no free local register"
            }
            val first = impl.instructions.first()
            method.addInstructionsWithLabels(0, """
                invoke-static {}, $ZAXOR_EXTRAS->isStoryViewsHidden()Z
                move-result v0
                if-eqz v0, :zaxor_send_story_view
                return-void
            """.trimIndent(), ExternalLabel("zaxor_send_story_view", first))
        }

        registerHooks(PatchId.HIDE_STORY_VIEWS, single, batch)
        attachZaxorSettings("attachStoryViews")
    }
}
