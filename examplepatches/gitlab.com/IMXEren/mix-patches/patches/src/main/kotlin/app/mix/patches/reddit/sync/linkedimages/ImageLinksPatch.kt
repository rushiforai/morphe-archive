/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.linkedimages

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val MEDIA_LINKS = "Lapp/mix/extension/syncforreddit/media/MediaLinks;"

@Suppress("unused")
val imageLinksPatch = patch(
    name = "Fix image link detection",
    description = "Opens WebP images and image links with a query string in the image viewer instead of the browser.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(sharedExtensionPatch)

    execute {
        // The check only reads its argument, so the link it is given stays the one Sync opens.
        ImageLinkFingerprint.method.addInstructions(0, """
            invoke-static {p0}, $MEDIA_LINKS->forImageCheck(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p0
        """.trimIndent())
    }
}
