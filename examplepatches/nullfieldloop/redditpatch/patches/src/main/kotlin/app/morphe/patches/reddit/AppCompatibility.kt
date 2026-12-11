/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object AppCompatibility {
    internal const val REDDIT_VERSION = "2026.49.0"

    /**
     * Reddit shipped 2026.49.0 as more than one build, and they are obfuscated differently. The patches look up
     * classes and methods of build 2649050 (APKMirror's "3arch, 6dpi" bundle), so Morphe Manager is told that exact
     * build: it then refuses other 2026.49.0 builds (such as the arm64-only 2649001) instead of failing mid-patch.
     */
    internal const val REDDIT_VERSION_CODE = 2649050

    internal val Reddit = Compatibility(
        name = "Reddit",
        packageName = "com.reddit.frontpage",
        targets = listOf(
            AppTarget(
                version = REDDIT_VERSION,
                versionCodes = SupportedAbi.entries.associateWith { REDDIT_VERSION_CODE },
                minSdk = 32,
                description = "Needs build 2649050: the APKMirror \"3arch, 6dpi\" bundle. Other 2026.49.0 builds, " +
                    "such as 2649001, won't patch.",
            ),
        ),
    )
}
