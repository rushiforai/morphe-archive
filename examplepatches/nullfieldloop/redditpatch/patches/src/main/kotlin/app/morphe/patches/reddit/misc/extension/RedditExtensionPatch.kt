/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.misc.extension

import app.morphe.patcher.patch.patch

/**
 * Bundles the `extensions/reddit.mpe` runtime helper extension into the patched APK.
 */
internal val redditExtensionPatch = patch(default = false) {
    extendWith("extensions/reddit.mpe")
}
