package app.template.patches.sider

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.SIDER_COMPATIBILITY
import app.template.patches.shared.applyStripAdIdentifiers

/** Removes Sider's advertising-id, AdServices and install-referrer manifest surfaces. */
@Suppress("unused")
val siderStripAdIdentifiersPatch = patch(
    name = "Strip ad identifiers",
    description = "Removes the advertising-ID, AdServices attribution and install-referrer " +
        "permissions and their receivers from Sider. This is a static change: repatching is " +
        "required to restore it.",
    default = true,
) {
    compatibleWith(SIDER_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use(::applyStripAdIdentifiers)
    }
}
