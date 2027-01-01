/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.subreddit

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Draws a subreddit header's counts: members, then online users.
internal object HeaderCountsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "I"),
    strings = listOf("subscribers", "online"),
    custom = { _, classDef -> classDef.type.endsWith("/LargeToolbarDescription;") },
)

// Shows the wiki sheet's load failure.
internal object WikiErrorFingerprint : Fingerprint(
    name = "onErrorResponse",
    returnType = "V",
    parameters = listOf("Lcom/android/volley/VolleyError;"),
    strings = listOf("Error loading wiki"),
)

// Loads the About sheet, reusing the open subreddit's info when it is the same subreddit.
internal object AboutLoadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("LOADING: "),
    custom = { _, classDef -> classDef.sourceFile == "AboutFragment.java" },
)

internal const val ABOUT_FRAGMENT = "Lcom/laurencedawson/reddit_sync/ui/fragments/sidebar/AboutFragment;"

// Reads a subreddit's or a user's about response.
internal object SubredditInfoParseFingerprint : Fingerprint(
    name = "parseNetworkResponse",
    strings = listOf("public_description", "accounts_active"),
    custom = { _, classDef -> classDef.sourceFile == "OAuthSubredditInfoRequest.java" },
)

// Starts loading a feed, with the subreddit's about response first.
internal object LoadPostsFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Z"),
    strings = listOf("Requesting live posts: "),
    custom = { _, classDef -> classDef.sourceFile == "PostsPresenterImpl.java" },
)

// Creates Sync's subreddit colour map.
internal object SubredditColorsFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("SubredditColorManager"),
    custom = { _, classDef -> classDef.sourceFile == "SubredditColorManager.java" },
)

internal const val POSTS_FRAGMENT = "Lcom/laurencedawson/reddit_sync/ui/fragments/posts/BasePostsFragment;"
internal const val REFRESH_LAYOUT =
    "$POSTS_FRAGMENT->mSwipeRefreshLayout:Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;"

internal object PostsViewFingerprint : Fingerprint(
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    custom = { _, classDef -> classDef.type == POSTS_FRAGMENT },
)

// Shows or clears a post list's loading state; the second flag says whether a load is running.
internal object PostsLoadingFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z", "Z"),
    custom = { _, classDef -> classDef.type == POSTS_FRAGMENT },
)

// Fills a post screen's list, from Reddit or again when the screen is rebuilt.
internal object PostsFilledFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/database/Cursor;"),
    custom = { method, classDef ->
        classDef.type == POSTS_FRAGMENT && method.implementation?.instructions?.any {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                it.getReference<MethodReference>()?.parameterTypes == listOf("Landroid/database/Cursor;")
        } == true
    },
)

internal object PostsErrorFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/android/volley/VolleyError;"),
    custom = { _, classDef -> classDef.type == POSTS_FRAGMENT },
)
