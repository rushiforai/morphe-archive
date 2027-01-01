/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.subreddit

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor
import app.mix.patches.reddit.sync.web.webSessionFallbackPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

private const val EXTENSION = "Lapp/mix/extension/syncforreddit/subreddit"
private const val VIEW = "$EXTENSION/SubredditRestrictionView;"

@Suppress("unused")
val subredditRestrictionPatch = patch(
    name = "Show subreddit restrictions",
    description = "Explains why a banned or country-restricted subreddit has no posts, instead of showing an error code.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(sharedExtensionPatch, postsFramePatch, webSessionFallbackPatch)

    execute {
        installOkHttpInterceptor("$EXTENSION/SubredditRestrictionInterceptor;")

        val setLoading = PostsLoadingFingerprint.method
        setLoading.addInstructions(0, """
            if-eqz p2, :loaded
            iget-object t0, p0, $REFRESH_LAYOUT
            invoke-static { t0 }, $VIEW->hide(Landroid/view/View;)V
        """, ExternalLabel("loaded", setLoading.getInstruction(0)))

        // The reason replaces Sync's error bar, so only its loading state is left to clear.
        PostsErrorFingerprint.method.apply {
            addInstructions(0, """
                iget-object t0, p0, $REFRESH_LAYOUT
                invoke-static { t0, p1 }, $VIEW->show(Landroid/view/View;Lcom/android/volley/VolleyError;)Z
                move-result t0
                if-eqz t0, :error
                const/4 t0, 0x0
                invoke-virtual { p0, t0, t0 }, $POSTS_FRAGMENT->${setLoading.name}(ZZ)V
                return-void
            """, ExternalLabel("error", getInstruction(0)))
        }
    }
}
