package app.morphe.patches.reddit.customclients.sync.syncforreddit.mirrored

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.openLinkFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.postLinkFingerprint
import app.morphe.patches.util.requireExtensionMethods

private const val LINKS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/mirrored/MirroredLinks;"

private const val INSTEAD_OF_POST_METHOD =
    "insteadOfPost(Ljava/lang/Object;)Ljava/lang/String;"

private const val LEAVES_THE_APP_METHOD =
    "leavesTheApp(Ljava/lang/Object;Ljava/lang/String;)Z"

/**
 * Opens a Reddit post that links to a mirrored service as a mirror.
 *
 * <p>**A link tapped in some words and a link post go through different doors.** Words reach
 * `LinkHelper.b`, which both mirror patches already hook. A post reaches `LinkHelper.d`, which
 * takes the post itself, works the address out of it and hands that straight to `c` — so a
 * Reddit post linking to X opened in the in-app browser while the identical address written in
 * a comment opened as a mirrored thread. Reported from a search for `url:x.com`, where every
 * result did it.
 *
 * <p>Neither `c` nor `d` can carry an injected call, since both take a `[Lr0/d;`. What `d` does
 * do is ask `LinkHelper.a` for the address first, and that one takes a post and answers a
 * string — so the address is changed there instead.
 *
 * <p>**At the start of that method rather than in front of a return.** It holds three returns
 * and the branches between them are offsets, so an insertion in front of one can be jumped
 * over; nothing can branch to the first instruction. Where the post is one of a mirrored
 * service, our own thread's address is answered and Sync never works one out; otherwise nothing
 * is answered and Sync carries on exactly as before.
 *
 * <p>Shared, because it is the same hook for every service and one injection answers for all of
 * them. It has no name, so it is not offered on its own.
 */
internal val mirroredLinksPatch = bytecodePatch(
    description = "Opens a Reddit post that links to a mirrored service as a mirror.",
) {
    compatibleWith(*SyncForRedditCompatible)

    dependsOn(sharedExtensionPatch)

    execute {
        requireExtensionMethods(
            "$LINKS_CLASS_DESCRIPTOR->$INSTEAD_OF_POST_METHOD",
            "$LINKS_CLASS_DESCRIPTOR->$LEAVES_THE_APP_METHOD",
        )

        // **The one link meant to leave.** Where a post cannot be shown this bundle offers
        // *The post itself is on X* as the way out, and that address is on X — so the mirror's
        // own rewriting caught it and opened it straight back in Sync. Each rewrite now refuses
        // a marked address, and this takes it out of the app rather than leaving Sync to open
        // it in its own browser. The answer is discarded by every caller, so consuming the tap
        // is a matter of returning before Sync's dispatcher runs.
        openLinkFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1 }, $LINKS_CLASS_DESCRIPTOR->$LEAVES_THE_APP_METHOD
                move-result v0
                if-eqz v0, :sync_up_stays_in
                return v0
                :sync_up_stays_in
                nop
            """,
        )

        postLinkFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0 }, $LINKS_CLASS_DESCRIPTOR->$INSTEAD_OF_POST_METHOD
                move-result-object v0
                if-eqz v0, :sync_up_not_ours
                return-object v0
                :sync_up_not_ours
                nop
            """,
        )
    }
}
