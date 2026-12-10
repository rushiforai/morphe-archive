package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.sort

import app.morphe.patcher.Fingerprint

/** Where the address for a thread is built, including the sort its comments are asked for in. */
internal val commentsAddressFingerprint = Fingerprint(
    strings = listOf("suggested", "&sort=", "comments/"),
    custom = { _, classDef -> classDef.sourceFile == "OAuthCommentsRequest.java" },
)
