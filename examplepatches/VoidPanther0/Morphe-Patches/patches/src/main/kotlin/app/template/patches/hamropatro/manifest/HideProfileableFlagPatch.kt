package app.template.patches.hamropatro.manifest

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_PATRO

@Suppress("unused")
val hideProfileableFlagPatch = patch(
    name = "Hide profileable flag",
    description = "Removes the profileable flag, so shell tools cannot profile the app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_PATRO)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single()
                .children("profileable")
                .singleOrNull()
                ?.remove()
        }
    }
}
