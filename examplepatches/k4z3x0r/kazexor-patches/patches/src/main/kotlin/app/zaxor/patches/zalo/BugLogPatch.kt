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
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly

private const val DEFAULT_FEEDBACK_ENDPOINT = "https://zaxor-feedback.k4z3x0r.workers.dev/v1/report"

@Suppress("unused")
val bugLogPatch = patch(
    name = "Zalo Core & Aurora Hub",
    description = "[11 Features] • ARM64 ELF64 Native Signature Fix • Aurora v5.1 Spatial Glass Hub (222+ langs, Dual When ON/OFF cards) • 1-Tap Smart Scenarios & Undo • 1-Tap Safe Mode • Live Hook Health & Crash Flight Recorder • Opt-In Aurora Update Radar • Portable .kxprof Backup • Safe Category-Scoped Cache Sweeper • Chat Media Cache Breakdown • Optional Dev Tools Menu",
    default = true,
) {
    val feedbackEndpoint by stringOption(
        key = "feedbackEndpoint",
        default = DEFAULT_FEEDBACK_ENDPOINT,
        title = "Feedback gateway URL",
        description = "Cloudflare Worker endpoint for 1-tap bug reports & feedback.",
    )

    compatibleWith(ZALO_COMPATIBILITY)
    category("08 · Backup & System")

    dependsOn(nativeSignaturePatch, restoreDevToolsMenuPatch, chatMediaCacheBreakdownPatch)
    extendWith(ZALO_EXTENSION_FILE)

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
