package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.mediaAddressFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.viewerDispatchFingerprint
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** What Sync builds a Reddit video's address with, and what it is built with instead. */
private const val THE_HLS_PLAYLIST = "/HLSPlaylist.m3u8"

private const val THE_DASH_MANIFEST = "/DASHPlaylist.mpd"

/** The preview a long press puts over the feed, which builds the same address a third time. */
private val peekFingerprint = Fingerprint(
    name = "onGlobalLayout",
    parameters = emptyList(),
    returnType = "V",
    strings = listOf(THE_HLS_PLAYLIST),
    custom = { _, classDef -> classDef.sourceFile == "ImagePeekDialogFragment.java" },
)

/**
 * Plays a Reddit video from the manifest that is always there.
 *
 * <p><b>Some videos have no HLS playlist, and those are the ones that will not play.</b> Sync
 * builds every Reddit video's address the same way — `https://v.redd.it/<id>/HLSPlaylist.m3u8` —
 * and for a small share of videos that object is simply not on Reddit's storage: the request is
 * answered `403` with S3's own `<Error><Code>AccessDenied</Code>` body, while
 * `/DASHPlaylist.mpd` beside it answers `200` and lists the files. Measured across 97 videos
 * taken an hour old from two subreddits: 75 served both; 21 served neither, which are posts whose
 * media has been pulled and which answer Reddit's own 13-byte `Access denied` rather than S3's;
 * and <b>one served DASH and refused HLS</b>. Not one served HLS and refused DASH.
 *
 * <p>That is issue #68, and it accounts for every part of it. The viewer draws <i>COULD NOT LOAD
 * VIDEO</i>, which is ExoPlayer having given up with the cause unrecognised and says nothing
 * about what went wrong. The same video <i>downloads</i> perfectly, because the download job
 * reads the DASH manifest and fetches the files it names rather than touching the playlist. And
 * it plays once it has been downloaded, because what is played then is the file on the device.
 *
 * <p><b>Nothing new is asked for.</b> `xc.a` already builds a DASH source where the address holds
 * `v.redd.it` and ends `.mpd`, which is the path Sync takes for a video whose manifest it has
 * read itself — so this changes which of two addresses Sync's own player is handed and nothing
 * else. Sync's own id reader strips both endings, so everything downstream that works back to the
 * video from its address goes on working.
 *
 * <p><b>The string is replaced where an address is built and nowhere else.</b> Three methods
 * build one — the media parser, the viewer's dispatcher, and the peek preview — and a fourth,
 * `Ly7/a;->k`, holds the same string in order to <i>strip</i> it. Replacing that one would leave
 * the app unable to read an id out of an HLS address at all, which is the shape Reddit's own
 * `hls_url` arrives in. The two are told apart by the instruction that follows: a build appends
 * to a `StringBuilder`, a strip hands the string to `String.replace`.
 */
@Suppress("unused")
val playDashVideoPatch = bytecodePatch(
    name = "Play Reddit videos that have no HLS playlist",
    description = "Plays a Reddit video from its DASH manifest rather than its HLS playlist. " +
        "Some videos have no playlist at all and answer COULD NOT LOAD VIDEO while downloading " +
        "perfectly; those play with this on.",
    default = true,
) {
    category("2. Media")

    // Brings the Sync Up credits with it, as every patch does.
    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        listOf(
            mediaAddressFingerprint,
            viewerDispatchFingerprint,
            peekFingerprint,
        ).forEach { fingerprint ->
            fingerprint.method.apply {
                val at = indexOfFirstInstructionOrThrow {
                    opcode == Opcode.CONST_STRING &&
                        getReference<StringReference>()?.string == THE_HLS_PLAYLIST
                }

                val appended = (getInstruction(at + 1) as? ReferenceInstruction)
                    ?.reference as? MethodReference
                if (appended?.definingClass != "Ljava/lang/StringBuilder;" ||
                    appended.name != "append"
                ) {
                    throw PatchException(
                        "$definingClass->$name does not build an address with the " +
                            "playlist; it would be wrong to replace it",
                    )
                }

                val register = (getInstruction(at) as OneRegisterInstruction).registerA
                replaceInstruction(at, "const-string v$register, \"$THE_DASH_MANIFEST\"")
            }
        }
    }
}
