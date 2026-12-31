package io.github.jibrilfr.truequeue.patches.shared

import app.morphe.patcher.patch.patch

/** The package of the code that is added to the app. */
internal const val EXTENSION = "Lio/github/jibrilfr/truequeue/extension"

/** Adds the code of the extension to the app. */
internal val extensionPatch = patch {
    extendWith("extensions/extension.mpe")
}
