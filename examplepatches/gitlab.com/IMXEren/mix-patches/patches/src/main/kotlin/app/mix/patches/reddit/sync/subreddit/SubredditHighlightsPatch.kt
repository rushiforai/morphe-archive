/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.subreddit

import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor
import app.mix.patches.reddit.sync.shared.themePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ROW = "Lapp/mix/extension/syncforreddit/subreddit/HighlightsRow;"
private const val VERTICAL_POSTS_FRAGMENT =
    "Lcom/laurencedawson/reddit_sync/ui/fragments/posts/VerticalPostsFragment;"
private const val HIGHLIGHT = "Lapp/mix/extension/syncforreddit/subreddit/Highlight;"
private const val POST_KIND = 3
private const val RECYCLER = "Landroidx/recyclerview/widget/RecyclerView;"

@Suppress("unused")
val subredditHighlightsPatch = patch(
    name = "Show subreddit highlights",
    description = "Shows a subreddit's community highlights in a row above its posts, as on the website.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(subredditPagePatch, postsFramePatch, themePatch)

    execute {
        installOkHttpInterceptor("Lapp/mix/extension/syncforreddit/subreddit/HighlightsInterceptor;")

        // Sync titles its small toolbar with the feed's name while filling the list.
        val feedName = classDefBy { it.type == VERTICAL_POSTS_FRAGMENT }.methods
            .single { it.parameterTypes == listOf("Landroid/database/Cursor;") }
            .implementation!!.instructions.firstNotNullOf { instruction ->
                instruction.getReference<MethodReference>()?.takeIf {
                    it.definingClass == POSTS_FRAGMENT && it.returnType == "Ljava/lang/String;"
                }
            }
        // A screen loads another feed in place, whose highlights replace the last one's straight away. A
        // rebuilt screen only fills its list.
        for (opened in listOf(PostsLoadingFingerprint, PostsFilledFingerprint)) opened.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, $feedName
                move-result-object t1
                iget-object t0, p0, $REFRESH_LAYOUT
                invoke-static { t0, t1 }, $ROW->opened(Landroid/view/View;Ljava/lang/String;)V
            """,
        )

        val position = classDefBy { it.type == RECYCLER }.methods.single { method ->
            method.parameterTypes == listOf("Landroid/view/View;") && method.returnType == "I" &&
                method.implementation?.instructions?.any {
                    it.getReference<MethodReference>()?.name == "getAbsoluteAdapterPosition"
                } == true
        }
        mutableClassDefBy(ROW).define(
            "position", listOf("Landroid/view/ViewGroup;", "Landroid/view/View;"), "I",
            """
                check-cast p0, $RECYCLER
                invoke-virtual {p0, p1}, $position
                move-result v0
                return v0
            """.trimIndent(),
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        )

        // Sync applies its filters while reading a post, so highlights go through the same method.
        val readPost = classDefBy { it.sourceFile == "PostParserHelper.java" }.methods.single {
            it.parameterTypes.size == 6
        }
        mutableClassDefBy(HIGHLIGHT).define(
            "read",
            listOf("Landroid/content/Context;", "Lorg/json/JSONObject;", "Ljava/util/ArrayList;", "Ljava/lang/String;"),
            "V",
            """
                move-object v0, p0
                const/4 v1, $POST_KIND
                move-object v2, p1
                move-object v3, p2
                const/4 v4, 0x0
                move-object v5, p3
                invoke-static/range {v0 .. v5}, $readPost
                return-void
            """.trimIndent(),
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        )
    }
}
