package app.kidsfilter.patches.shared

import app.morphe.patcher.patch.patch

/** Adds the extension classes once, for every patch that calls them. */
internal val extensionPatch = patch(
    description = "Adds the extension classes used by the other patches.",
) {
    extendWith("extensions/extension.mpe")
}
