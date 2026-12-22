package app.template.patches.kimi

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.KIMI_COMPATIBILITY
import app.template.patches.shared.applyStripAdIdentifiers

/** Removes Kimi's advertising-id, adservices and install-referrer manifest surfaces. */
@Suppress("unused")
val kimiStripAdIdentifiersPatch = patch(
    name = "Strip ad identifiers",
    description = "Removes the AD_ID, AdServices and install-referrer permissions plus their " +
        "attribution receivers, so install attribution and advertising-id reads have no manifest " +
        "surface. Analytics suppression is separate (Disable trackers).",
    default = true,
) {
    compatibleWith(KIMI_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            applyStripAdIdentifiers(
                doc,
                extraPermissions = setOf(
                    "com.samsung.android.mapsagent.permission.READ_APP_INFO",
                ),
            )
        }
    }
}
