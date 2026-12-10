package app.morphe.patches.reddit.customclients.sync.syncforreddit.mirrored

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.getReference
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.PLAYS_IT_PLAINLY
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.THE_VIEWER
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.mediaAddressFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.viewerDispatchFingerprint
import app.morphe.patches.util.requireExtensionMethods
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val VIEWS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/mirrored/MirroredViews;"

private const val READS_AS_REDDIT_VIDEO_METHOD =
    "readsAsRedditVideo(Ljava/lang/String;)Z"

private const val PLAYS_DIRECTLY_METHOD = "playsDirectly(Ljava/lang/String;)Z"

/** The host Sync reads a Reddit video by, which a mirrored one borrows to be drawn at all. */
private const val A_REDDIT_VIDEO = "v.redd.it"

/**
 * Plays a mirrored video instead of looking for one on Reddit.
 *
 * <p>**A mirrored video borrows `v.redd.it`** so that Sync draws it as something to play: the
 * app decides what a post holds by host and never by what the file is, so without the borrowed
 * host a video is drawn as a link to a website, with the reader's own server written across the
 * bottom of it. The cost is that everything else which reads that host believes Reddit is where
 * the video lives.
 *
 * <p>**The address was rebuilt at parse time, so no player ever saw the instance.** Sync's media
 * parser turns an address carrying that host into `https://v.redd.it/<id>/HLSPlaylist.m3u8`, and
 * it is that which reached the viewer, the player and *Copy link* alike. Measured by logging
 * what the player was asked about:
 * `https://v.redd.it/91blVsSxcJsMhprJ.mp4%3Ftag=29/HLSPlaylist.m3u8` — a Reddit address built
 * out of a fragment of an X one, which resolves nowhere and was drawn as *COULD NOT LOAD VIDEO*.
 * The two hooks that were already here sat downstream of it and were being handed that same
 * rebuilt address, which is why answering them changed nothing.
 *
 * <p>**Shared, because a video is a video on either service.** These hooks were written for the
 * Instagram mirror and lived with it, so a build carrying only the X mirror had none of them.
 * They answer through the same `MirroredViews`, so one patch serves both; it has no name, and is
 * not offered on its own.
 */
internal val mirroredVideoPatch = bytecodePatch(
    description = "Plays a mirrored video rather than looking for one on Reddit.",
) {
    compatibleWith(*SyncForRedditCompatible)

    dependsOn(sharedExtensionPatch)

    execute {
        requireExtensionMethods(
            "$VIEWS_CLASS_DESCRIPTOR->$READS_AS_REDDIT_VIDEO_METHOD",
            "$VIEWS_CLASS_DESCRIPTOR->$PLAYS_DIRECTLY_METHOD",
        )

        // The rebuild itself, which is the one that matters: with it answered, a mirrored
        // video's address survives parsing and is still the instance's by the time anything
        // plays it. Replaced rather than guarded, so the question keeps its shape and every
        // branch around it stays exactly where it was.
        mediaAddressFingerprint.method.apply {
            val borrowed = indexOfFirstInstructionOrThrow {
                opcode == Opcode.CONST_STRING &&
                        getReference<StringReference>()?.string == A_REDDIT_VIDEO
            }
            val asks = indexOfFirstInstructionOrThrow(borrowed) {
                opcode == Opcode.INVOKE_VIRTUAL &&
                        getReference<MethodReference>()?.let {
                            it.definingClass == "Ljava/lang/String;" && it.name == "contains"
                        } == true
            }
            val address = (getInstruction(asks) as FiveRegisterInstruction).registerC
            replaceInstruction(
                asks,
                "invoke-static { v$address }, " +
                        "$VIEWS_CLASS_DESCRIPTOR->$READS_AS_REDDIT_VIDEO_METHOD",
            )
        }

        // And before the viewer dispatches by host at all. It knows Reddit, Twitter,
        // Streamable, Gfycat and Redgifs, and anything else falls through to being fetched as a
        // picture — which for a video is answered with `GLIDE FAILED TO GRAB THIS IMAGE`. A
        // mirrored video is a plain file on the reader's own instance, so it is sent straight
        // to the method the viewer already keeps for playing one.
        //
        // At index 0, where nothing can branch over it and the address is still the parameter.
        viewerDispatchFingerprint.method.apply {
            if (definingClass != THE_VIEWER) {
                throw PatchException("$THE_VIEWER is not the fragment that shows media")
            }
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p1 }, $VIEWS_CLASS_DESCRIPTOR->$PLAYS_DIRECTLY_METHOD
                    move-result v0
                    if-eqz v0, :sync_up_not_a_mirror
                    invoke-direct { p0, p1 }, $THE_VIEWER->$PLAYS_IT_PLAINLY(Ljava/lang/String;)V
                    return-void
                    :sync_up_not_a_mirror
                    nop
                """,
            )
        }
    }
}
