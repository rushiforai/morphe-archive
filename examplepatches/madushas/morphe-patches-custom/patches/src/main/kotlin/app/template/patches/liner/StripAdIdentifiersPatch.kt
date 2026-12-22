package app.template.patches.liner

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.LINER_COMPATIBILITY
import app.template.patches.shared.applyStripAdIdentifiers

/** Removes Liner's advertising-id, AdServices and install-referrer manifest surfaces. */
@Suppress("unused")
val linerStripAdIdentifiersPatch = patch(
    name = "Strip ad identifiers",
    description = "Removes the advertising-ID, AdServices attribution and install-referrer " +
        "permissions and their receivers from Liner. This is a static change: repatching is " +
        "required to restore it.",
    default = true,
) {
    compatibleWith(LINER_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use(::applyStripAdIdentifiers)
    }
}
