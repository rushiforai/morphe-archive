package app.template.patches.meroshare.debugging

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val enableAppDebuggingPatch = patch(
    name = "Enable app debugging",
    description = "Sets android:debuggable so a debugger can attach to the app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single()
                .setAttribute("android:debuggable", "true")
        }
    }
}
