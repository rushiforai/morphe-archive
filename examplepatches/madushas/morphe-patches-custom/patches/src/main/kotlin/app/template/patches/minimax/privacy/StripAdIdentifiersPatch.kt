package app.template.patches.minimax

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.MINIMAX_COMPATIBILITY
import app.template.patches.shared.applyStripAdIdentifiers

/** Removes MiniMax's advertising-id, adservices and install-referrer manifest surfaces. */
@Suppress("unused")
val miniMaxStripAdIdentifiersPatch = patch(
    name = "Strip ad identifiers",
    description = "Removes the AD_ID, AdServices and install-referrer permissions plus their " +
        "attribution receivers, so install attribution and advertising-id reads have no manifest " +
        "surface. Analytics suppression is separate (Disable trackers).",
    default = true,
) {
    compatibleWith(MINIMAX_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            applyStripAdIdentifiers(
                doc,
                extraPermissions = setOf(
                    "com.huawei.appmarket.service.commondata.permission.GET_COMMON_DATA",
                ),
            )
        }
    }
}
