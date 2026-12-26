package app.template.patches.esewa.debugging

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_ESEWA

@Suppress("unused")
val enableAppDebuggingPatch = patch(
    name = "Enable app debugging",
    description = "Adds android:debuggable to the application so a debugger can attach. " +
        "The app may refuse to run on secure builds, and this is detectable server-side.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ESEWA)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single()
                .setAttribute("android:debuggable", "true")
        }
    }
}
