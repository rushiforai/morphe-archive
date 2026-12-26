package app.template.patches.ncellapp.manifest

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NCELL_APP

@Suppress("unused")
val enforceDebuggableDisabledPatch = patch(
    name = "Disable Ncell debuggable flag",
    description = "Forces android:debuggable to false on the application manifest.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NCELL_APP)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single()
                .setAttribute("android:debuggable", "false")
        }
    }
}
