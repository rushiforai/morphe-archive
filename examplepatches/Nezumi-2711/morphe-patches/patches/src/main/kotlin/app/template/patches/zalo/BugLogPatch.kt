package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

@Suppress("unused")
val bugLogPatch = patch(
    name = "Bug log",
    description = "Adds a local log of errors, crashes and ANRs, named by patch, that can be exported and shared with the developer.",
    default = true,
) {
    category("App & system")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.BUG_LOG, selfReportedHook = true)
        // A dependency, so always applied with this patch; it only edits the native library, so it does not register itself.
        registerApplied(PatchId.NATIVE_SIGNATURE_FIX)

        // Install as early as possible in every process, right after the base context is attached,
        // so crashes during Application.onCreate are captured too. The bundle version in the log
        // header comes from NezumiBuildInfo, baked by the shared settings code.
        val attach = mainApplicationAttachBaseContext()
        val superIndex = attachBaseContextSuperIndex(attach)
        attach.addInstructions(superIndex + 1, "invoke-static {p0}, $NEZUMI_LOG->install(Landroid/content/Context;)V")
        // install() logs this patch's breadcrumb itself; a crash in this method is still attributed.
        registerTouched(PatchId.BUG_LOG, attach)

        attachNezumiSettings("attachBugLog")
    }

    // Runs after every patch's execute block: bake which patches were applied, which Zalo methods
    // they modified, and their hook breadcrumbs.
    finalize {
        bakeBugLogRegistry()
    }
}
