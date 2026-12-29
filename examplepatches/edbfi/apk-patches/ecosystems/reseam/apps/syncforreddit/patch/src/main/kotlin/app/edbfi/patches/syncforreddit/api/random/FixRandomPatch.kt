// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.api.random

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.extension.syncforreddit.bindings.RandomFeed
import app.edbfi.patches.shared.target
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.answerRequests
import app.edbfi.patches.syncforreddit.syncForReddit
import app.edbfi.patches.syncforreddit.volley
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.dex.Opcode
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.redirectTo

val fixRandom = patch(SyncPatchStrings.random) {
    description(SyncPatchStrings.randomDescription)
    compatibleWith(syncForReddit)
    dependsOn(volley)

    execute {
        // Reddit retired the endpoint.
        answerRequests(RandomFeed.answer)
        openRandomLinks()
        removeRandomNsfw()
    }
}

/** Links to r/random open a pick as any subreddit link opens. The Random button has its own way to Sync's sheet. */
private fun openRandomLinks() {
    RandomFeed.isSubreddit.implement { returnValue(call(SyncMembers.IS_SUBREDDIT.target(), param(0))) }
    RandomFeed.subredditName.implement { returnValue(call(SyncMembers.SUBREDDIT_NAME.target(), param(0))) }
    RandomFeed.openPicked.implement {
        call(SyncMembers.OPEN_LINK.target(), param(0), param(1))
        returnVoid()
    }
    // newInstance below calls it by name.
    val request = SyncMembers.RANDOM_REQUEST.target().method
    RandomFeed.requestRandom.implement {
        call(SyncMembers.SEND_REQUEST.target(), param(0), newInstance(request.owner, request.proto, param(0), bool(false), param(1), param(2)))
        returnVoid()
    }
    RandomFeed.filteredSubreddits.implement {
        returnValue(call(SyncMembers.FILTERS.target()).call(SyncMembers.FILTER_LIST.target(), int(SyncMembers.SUBREDDIT_FILTER)))
    }
    SyncMembers.OPEN_SUBREDDIT.target().before { whenTrue(RandomFeed.open(param(0), param(1))) { returnVoid() } }
    // The link that starts Sync doesn't get there.
    SyncMembers.START.target().points("Check for a subreddit link") { calls(SyncMembers.IS_SUBREDDIT.target()) }
        .single().redirectTo(RandomFeed.isFeed)
}

/** Hides the Random NSFW action and its toggle as Sync does while "Hide NSFW posts" is on: Reddit retired the feed. */
private fun removeRandomNsfw() = SyncMembers.RANDOM_NSFW_ACTION.forEach { method ->
    method.target().points("Read Hide NSFW posts") {
        opcode(Opcode.IGET_BOOLEAN)
        field { owner(SyncMembers.HIDES_NSFW.owner); name(SyncMembers.HIDES_NSFW.name); type(SyncMembers.HIDES_NSFW.type) }
    }.single().captureAs("hidden", Type.Boolean).after { capture("hidden").assign(bool(true)) }
}
