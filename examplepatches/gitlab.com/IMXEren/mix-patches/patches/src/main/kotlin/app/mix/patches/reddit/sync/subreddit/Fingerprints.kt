/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.subreddit

import app.morphe.patcher.Fingerprint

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

// Creates Sync's subreddit colour map.
internal object SubredditColorsFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("SubredditColorManager"),
    custom = { _, classDef -> classDef.sourceFile == "SubredditColorManager.java" },
)
