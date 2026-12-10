package app.morphe.patches.reddit.customclients.sync.syncforreddit.mirrored

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods

private const val ROWS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/mirrored/MirroredRows;"

/**
 * The circle at the head of a row, which Sync draws a subreddit's picture in.
 *
 * <p>Found by the line it writes to the log, which it is the only thing in the app to write.
 * Its own name is the minifier's, and so is every method on it.
 */
private val feedPictureFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/core/SubView;",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
    strings = listOf("XXX SETTING SUBREDDIT: "),
)

/**
 * The same circle, settled from an account's name rather than from a feed's.
 *
 * <p><b>Both are needed, and which one a row uses is not guessable.</b> The view holds two
 * methods of the same shape — one writes the field it calls a subreddit and the other the field
 * it calls a username — and a row under a profile goes through the second. Hooking only the
 * first left every row on a mirrored timeline drawing the letter, with nothing logged, because
 * the call never arrived.
 */
private val userPictureFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/core/SubView;",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
    strings = listOf("XXX SETTING USERNAME: "),
)

/** The view's own type, which the extension declares its parameter as. */
private const val THE_CIRCLE =
    "Lcom/laurencedawson/reddit_sync/ui/views/images/CustomImageView;"

private const val SETTLE_PICTURE_METHOD =
    "settlePicture(${THE_CIRCLE}Ljava/lang/String;)Z"

/**
 * Draws a mirrored account's own picture where Sync would draw a subreddit's.
 *
 * <p>**That circle is filled from the subreddits the reader is subscribed to**, and an account
 * on another service is in none of them — so every row on a mirrored timeline drew a grey
 * circle with an `r` in it, while the heading a few pixels above drew the account's own
 * picture. Answering `/r/@handle/about` does not reach it: measured on a device, the app never
 * asks for one.
 *
 * <p>**Drawing a bitmap into the view does not work either**, which was measured before this
 * was written: the view is Sync's own `CustomImageView`, driven by the app's Glide pipeline and
 * by an event the app raises whenever its subreddit icons change, so a drawable set by hand is
 * replaced the moment either of those speaks. The picture was fetched, drawn, and gone, with
 * nothing logged.
 *
 * <p>So the app is asked to fetch it, through the loader it uses for every other picture. That
 * means the instance's password and client certificate are offered, the picture is cached on
 * disk, and the request is cancelled with the row.
 *
 * <p>**At index 0, and returning rather than correcting afterwards.** The method's two branches
 * both end at its single return, and the one that draws the letter sets a background colour, an
 * image resource and a colour filter — so anything appended runs after the letter has been
 * drawn and has to undo three things rather than one. The method has one spare register, which
 * is what makes an answer readable there at all.
 *
 * <p>Shared, because a feed row is a feed row on either service; it has no name, and is not
 * offered on its own.
 */
internal val mirroredPicturePatch = bytecodePatch(
    description = "Draws a mirrored account's own picture on the rows of its feed.",
) {
    compatibleWith(*SyncForRedditCompatible)

    dependsOn(sharedExtensionPatch)

    execute {
        requireExtensionMethods("$ROWS_CLASS_DESCRIPTOR->$SETTLE_PICTURE_METHOD")

        for (each in listOf(feedPictureFingerprint, userPictureFingerprint)) {
            each.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, $ROWS_CLASS_DESCRIPTOR->$SETTLE_PICTURE_METHOD
                    move-result v0
                    if-eqz v0, :sync_up_syncs_own
                    return-void
                    :sync_up_syncs_own
                    nop
                """,
            )
        }
    }
}
