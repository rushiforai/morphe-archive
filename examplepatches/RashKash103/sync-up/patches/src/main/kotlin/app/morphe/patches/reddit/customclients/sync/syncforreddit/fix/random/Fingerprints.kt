package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.random

import app.morphe.patcher.Fingerprint

/**
 * Where the sheet that fetches a random subreddit makes its request. Every way in — the chip
 * above a feed, the entry under More actions, a random link — opens this sheet, so this is the
 * one place the dead endpoint is asked for.
 */
internal val randomRequestFingerprint = Fingerprint(
    definingClass = "Lt9/m1;",
    name = "v4",
    returnType = "V",
)
