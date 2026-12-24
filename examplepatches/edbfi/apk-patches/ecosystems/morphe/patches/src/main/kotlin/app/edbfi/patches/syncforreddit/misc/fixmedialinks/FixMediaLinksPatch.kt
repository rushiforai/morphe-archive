// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.misc.fixmedialinks

import app.edbfi.patches.shared.insert
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.edbfi.patches.syncforreddit.misc.extension.extensionPatch
import app.edbfi.patches.syncforreddit.misc.fixslinks.LinkRouterFingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle

/**
 * Unwraps the link at the start of the app's link router (see Fix /s/ links), before the app classifies it. The app
 * opens a video player link (`reddit.com/link/<id>/video/<media ID>/player`) in a browser tab, where Reddit redirects
 * it to a post that doesn't exist, and back into the app.
 */
@Suppress("unused")
val fixMediaLinksPatch =
    patch(
        name = "Fix media links",
        description = "Opens reddit.com/media links and Reddit's video player links as the image or video they show.",
        default = true,
    ) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch)

        execute {
            // The URL is p3, which may be above v15. Its order beside Fix /s/ links' hook doesn't matter: a share
            // link's path is never one this unwraps.
            LinkRouterFingerprint.matchSingle().method.insert(
                0,
                """
                    invoke-static/range { p3 .. p3 }, $EXTENSION/MediaLinks;->unwrap(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    move-object/from16 p3, v0
                """,
                locals = 1,
            ).apply()
        }
    }
