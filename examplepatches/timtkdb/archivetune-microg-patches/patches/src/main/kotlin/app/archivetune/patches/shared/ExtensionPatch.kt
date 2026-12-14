package app.archivetune.patches.shared

import app.morphe.patcher.patch.patch

/**
 * Merges this bundle's extension (the compiled helper classes) into the app. Unnamed, so users never see it.
 * Every patch that calls into the extension depends on this one, so the classes are merged exactly once.
 */
internal val archiveTuneExtensionPatch = patch {
    extendWith("extensions/extension.mpe")

    execute {
        // Nothing else to do: this patch only merges the extension.
    }
}
