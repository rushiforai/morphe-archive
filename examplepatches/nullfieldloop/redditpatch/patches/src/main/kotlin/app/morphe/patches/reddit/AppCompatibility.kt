/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object AppCompatibility {
    internal const val REDDIT_VERSION = "2026.49.0"

    /*
     * Reddit shipped 2026.49.0 as more than one build, obfuscated differently: 2649050 (APKMirror's "3arch, 6dpi"
     * bundle) and 2649001 (arm64 only, the one Morphe Manager's "Help me find it" leads to). The patches find their
     * targets by shape, so both work and no build code is pinned: pinning one would also stop "Help me find it"
     * from finding a download, because Morphe's download lookup does not know these build codes.
     * 2649050 is recommended: on 2649001 the For You and Popular feeds don't load in Incognito, even with only
     * Morphe's basic clone/signature patches applied.
     */
    internal val Reddit = Compatibility(
        name = "Reddit",
        packageName = "com.reddit.frontpage",
        targets = listOf(
            AppTarget(
                version = REDDIT_VERSION,
                minSdk = 32,
                description = "Use build 2649050. On build 2649001 the For You and Popular feeds don't load in Anonymous browsing.",
            ),
        ),
    )
}
