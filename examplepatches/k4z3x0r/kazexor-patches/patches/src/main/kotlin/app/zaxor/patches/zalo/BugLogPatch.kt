/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly

private const val DEFAULT_FEEDBACK_ENDPOINT = "https://zaxor-feedback.k4z3x0r.workers.dev/v1/report"

@Suppress("unused")
val bugLogPatch = patch(
    name = "Bug log",
    description = "Adds a Debugging section to Zaxor Settings with a local log, 1-tap feedback/bug reporting, " +
        "and 1-tap log sharing. Errors, crashes and ANRs are always recorded and named by patch.",
    default = true,
) {
    val feedbackEndpoint by stringOption(
        key = "feedbackEndpoint",
        default = DEFAULT_FEEDBACK_ENDPOINT,
        title = "Feedback gateway URL",
        description = "Cloudflare Worker endpoint for 1-tap bug reports & feedback.",
    )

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
        registerApplied(PatchId.BUG_LOG, selfReportedHook = true)
        // A dependency, so always applied with this patch; it only edits the native library, so it does not register itself.
        registerApplied(PatchId.NATIVE_SIGNATURE_FIX)

        // Install as early as possible in every process, right after the base context is attached,
        // so crashes during Application.onCreate are captured too. The bundle version in the log
        // header comes from ZaxorBuildInfo, baked by the shared settings code.
        val attach = mainApplicationAttachBaseContext()
        val superIndex = attachBaseContextSuperIndex(attach)
        attach.addInstructions(superIndex + 1, "invoke-static {p0}, $ZAXOR_LOG->install(Landroid/content/Context;)V")
        // install() logs this patch's breadcrumb itself; a crash in this method is still attributed.
        registerTouched(PatchId.BUG_LOG, attach)

        attachZaxorSettings("attachBugLog")

        val customEndpoint = feedbackEndpoint?.trim().orEmpty()
        if (customEndpoint.isNotEmpty() && customEndpoint != DEFAULT_FEEDBACK_ENDPOINT) {
            mutableClassDefBy(FEEDBACK_REPORTER)
                .methods.single { it.name == "endpoint" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" }
                .returnEarly(customEndpoint)
        }
    }

    // Runs after every patch's execute block: bake which patches were applied, which Zalo methods
    // they modified, and their hook breadcrumbs.
    finalize {
        bakeBugLogRegistry()
    }
}
