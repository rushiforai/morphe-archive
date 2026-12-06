package dev.jason.gboardpatches.patches.gboard.features.crashreporter

import app.morphe.patcher.patch.bytecodePatch
import dev.jason.gboardpatches.patches.gboard.shared.applyPreferenceValuesFingerprint
import dev.jason.gboardpatches.patches.gboard.shared.callAtAppStart
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardCrashReporterPatch = bytecodePatch(
    name = "Crash reporter (debug)",
    description = "For debugging. After a keyboard crash, the error is saved and copied to your " +
        "clipboard the next time the keyboard starts, so it can be pasted into a bug report. This " +
        "replaces whatever was on the clipboard. Off by default.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        applyPreferenceValuesFingerprint().method.callAtAppStart(
            "Ldev/jason/gboardpatches/extension/diagnostic/CrashRecorder;->install(Landroid/content/Context;)V"
        )
    }
}

