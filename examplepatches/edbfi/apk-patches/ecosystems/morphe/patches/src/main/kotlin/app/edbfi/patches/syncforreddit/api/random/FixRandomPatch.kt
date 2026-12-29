// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.api.random

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.callOf
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.registers
import app.edbfi.patches.shared.replace
import app.edbfi.patches.shared.returnIf
import app.edbfi.patches.shared.smali
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.answerRequests
import app.edbfi.patches.syncforreddit.facade
import app.edbfi.patches.syncforreddit.volleyPatch
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

private val RANDOM = facade("RandomFeed")

@Suppress("unused")
val fixRandomPatch =
    catalogPatch(Catalog.RANDOM) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(volleyPatch)

        execute {
            answerRequests("RandomFeed")
            openRandomLinks()
            removeRandomNsfw()
        }
    }

/** Links to r/random open a pick as any subreddit link opens. The Random button has its own way to Sync's sheet. */
private fun openRandomLinks() {
    fillStandIn(RANDOM.method("isSubreddit"), SyncMembers.IS_SUBREDDIT)
    fillStandIn(RANDOM.method("subredditName"), SyncMembers.SUBREDDIT_NAME)
    fillStandIn(RANDOM.method("openPicked"), SyncMembers.OPEN_LINK)
    fillStandIn(
        RANDOM.method("requestRandom"),
        locals = 2,
        """
            new-instance v0, ${SyncMembers.RANDOM_REQUEST.owner}
            const/4 v1, 0x0
            invoke-direct { v0, p0, v1, p1, p2 }, ${SyncMembers.RANDOM_REQUEST.smali()}
            invoke-static { p0, v0 }, ${SyncMembers.SEND_REQUEST.smali()}
            return-void
        """,
    )
    fillStandIn(
        RANDOM.method("filteredSubreddits"),
        locals = 2,
        """
            invoke-static { }, ${SyncMembers.FILTERS.smali()}
            move-result-object v0
            const/4 v1, ${SyncMembers.SUBREDDIT_FILTER}
            invoke-virtual { v0, v1 }, ${SyncMembers.FILTER_LIST.smali()}
            move-result-object v0
            return-object v0
        """,
    )
    SyncMembers.OPEN_SUBREDDIT.mutable().returnIf(0, locals = 1, "invoke-static { p0, p1 }, ${RANDOM["open"]}")
    // The link that starts Sync doesn't get there.
    val start = SyncMembers.START.mutable()
    val check = start.only("check for a subreddit link", callOf(SyncMembers.IS_SUBREDDIT))
    start.replace(check, "invoke-static { v${start.registers(check).single()} }, ${RANDOM["isFeed"]}")
}

/** Hides the Random NSFW action and its toggle as Sync does while "Hide NSFW posts" is on: Reddit retired the feed. */
private fun removeRandomNsfw() = SyncMembers.RANDOM_NSFW_ACTION.forEach {
    val method = it.mutable()
    val read = method.only("read of Hide NSFW posts", fieldAccess(smali = SyncMembers.HIDES_NSFW.smali(), opcode = Opcode.IGET_BOOLEAN))
    method.replace(read, "const/4 v${method.registers(read).first()}, 0x1")
}
