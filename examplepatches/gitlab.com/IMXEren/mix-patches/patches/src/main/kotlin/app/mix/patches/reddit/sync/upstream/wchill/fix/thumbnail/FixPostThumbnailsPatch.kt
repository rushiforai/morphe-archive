/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.wchill.fix.thumbnail

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC

@Suppress("unused")
val fixPostThumbnailsPatch = patch(
    name = "Fix post thumbnails",
    description = "Fixes loading post thumbnails by correcting their URLs.",
    default = true
) {

    compatibleWith(COMPATIBILITY_SYNC)

    // Image URLs contain escaped ampersands (&amp;), let's replace these with unescaped ones (&).
    execute {
        CustomImageViewLoadFingerprint.method.addInstructions(
            0,
            """
	            # url = url.replace("&amp;", "&");
	            const-string t0, "&amp;"
	            const-string t1, "&"
	            invoke-virtual { p1, t0, t1 }, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;
	            move-result-object p1
	        """
        )
    }
}
