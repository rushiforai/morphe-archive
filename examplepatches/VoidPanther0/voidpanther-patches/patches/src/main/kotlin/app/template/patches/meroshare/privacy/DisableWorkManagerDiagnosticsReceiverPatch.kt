package app.template.patches.meroshare.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableWorkManagerDiagnosticsReceiverPatch = patch(
    name = "Disable WorkManager diagnostics receiver",
    description = "Disables the exported WorkManager diagnostics receiver used for debug dumps.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            application.elementByAttribute("android:name", "androidx.work.impl.diagnostics.DiagnosticsReceiver")
                .setAttribute("android:enabled", "false")
        }
    }
}
