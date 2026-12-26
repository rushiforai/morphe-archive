package app.ayham.patches.music.features

import app.ayham.patches.music.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val OFFLINE_SAVE = "Lapp/ayham/extension/music/features/OfflineSave;"
private const val DOWNLOAD_CHOICE = "Lapp/ayham/extension/music/features/DownloadChoice;"
private const val MORPHE_LYRICS = "Lapp/ayham/extension/music/features/MorpheLyrics;"
private const val OFFLINE_INDEX = "Lapp/ayham/extension/music/features/OfflineIndex;"
private const val MORPHE_IN_APP_DOWNLOADS = "Lapp/morphe/extension/shared/patches/BaseInAppDownloadsPatch;"
private const val MORPHE_DOWNLOADS = "Lapp/morphe/extension/music/patches/DownloadsPatch;"
private const val MORPHE_SPOOF = "Lapp/morphe/extension/shared/spoof/SpoofVideoStreamsPatch;"
private const val AUDIO_STREAM = "Lapp/ayham/extension/music/features/AudioStream;"
private const val MORPHE_LYRICS_SYNC = "Lapp/morphe/extension/music/patches/lyrics/DownloadLyricsSync;"
private const val MORPHE_SPONSORBLOCK = "Lapp/morphe/extension/music/sponsorblock/MusicSponsorBlockConfig;"

/** YT's command resolver (Morphe's ResolveCommandFingerprint): resolves a command with its first mapping. */
internal object ResolveCommandFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "Ljava/util/Map;"),
    filters = listOf(
        anyInstruction(
            string("Unknown command not resolved"),
            string("Unknown command not resolved %s"),
        )
    )
)

/**
 * Morphe's "Downloads" patch saves songs into YT Music's own Downloads. This adds our download popup
 * in front of it (Lossless from the addons or YouTube, the quality, and the lyrics, animated art and
 * canvas switches), saves those along with each song for offline play, and deletes them with the song.
 */
@Suppress("unused")
val offlineExtrasPatch = patch(
    name = "Offline lyrics and art",
    description = "Asks how to download (lossless from your addons or YouTube's) and saves lyrics, animated art and canvas with each downloaded song for offline play.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)
    extendWith("extensions/extension.mpe")

    val log = Logger.getLogger("OfflineExtras")

    // finalize, not execute: every hook here needs Morphe's extension classes or its resolver rewrite,
    // which exist only once Morphe's patches have executed (order between bundles is not known)
    finalize {
        mutableClassDefByOrNull(MORPHE_IN_APP_DOWNLOADS)?.methods?.firstOrNull {
            // (Object) up to Morphe 2.3.0, (Object, boolean saveStoryboards) from 2.4.0: p0 is the response in both
            it.name == "replaceDeclinedOfflinePlayerResponse" &&
                it.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/Object;"
        }?.let { method ->
            method.addInstruction(0, "invoke-static/range { p0 .. p0 }, $OFFLINE_SAVE->onOfflinePlayerResponse(Ljava/lang/Object;)V")
            log.info("OfflineExtras: hooked Morphe replaceDeclinedOfflinePlayerResponse")
        } ?: log.warning("OfflineExtras: Morphe's Downloads patch is not applied, offline lyrics and art are off")

        // The popup: in the resolver, right after Morphe's rewrite (its block ends at a nop, where the
        // command is the save command Morphe made, or the app's own). Our hook returns true to wait.
        // OrNull: a resolver that no longer matches skips the popup instead of failing the build. v0 is
        // free after the nop (Morphe's block used v0-v2 too), but only when it is not one of p0-p2.
        ResolveCommandFingerprint.methodOrNull?.takeIf { (it.implementation?.registerCount ?: 0) > 3 }?.apply {
            val call = instructions.indexOfFirst {
                // Morphe 2.6.0 writes a plain invoke-static, up to 2.5.0 a /range one
                (it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    ((it as ReferenceInstruction).reference as MethodReference).let { r ->
                        r.definingClass == MORPHE_DOWNLOADS && r.name == "replaceDownloadCommand"
                    }
            }
            val nop = if (call < 0) -1 else (call until instructions.size).firstOrNull { instructions[it].opcode == Opcode.NOP } ?: -1
            if (nop < 0) {
                log.warning("OfflineExtras: Morphe's download rewrite not found in the resolver, no download popup")
            } else {
                addInstructionsWithLabels(
                    nop + 1,
                    """
                        invoke-static/range { p0 .. p2 }, $DOWNLOAD_CHOICE->onCommand(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/Map;)Z
                        move-result v0
                        if-eqz v0, :ayham_resolve
                        return-void
                        :ayham_resolve
                        nop
                    """
                )
                log.info("OfflineExtras: download popup hooked in the resolver")
            }
        } ?: log.warning("OfflineExtras: the command resolver was not found, no download popup")

        // Morphe (2.7.0) saves the lyrics of every download itself: not when the popup was answered
        // without them, and deletes them with the song: only once it has left every downloaded playlist.
        // v0 is free at the start, as long as it is not the parameter.
        mapOf(
            "onVideoDownloaded" to "$DOWNLOAD_CHOICE->lyricsFor",
            "onPlaylistDownloaded" to "$DOWNLOAD_CHOICE->lyricsFor",
            "onVideoRemoved" to "$MORPHE_LYRICS->removes",
        ).forEach { (name, ask) ->
            mutableClassDefByOrNull(MORPHE_LYRICS_SYNC)?.methods?.firstOrNull {
                it.name == name && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                    (it.implementation?.registerCount ?: 0) > 1
            }?.let { method ->
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $ask(Ljava/lang/String;)Z
                        move-result v0
                        if-nez v0, :ayham_lyrics
                        return-void
                        :ayham_lyrics
                        nop
                    """
                )
                log.info("OfflineExtras: hooked Morphe's lyrics $name")
            } ?: log.warning("OfflineExtras: Morphe's lyrics $name not found; it saves or deletes them unasked")
        }

        // Morphe (2.8.0) looks for the missing lyrics of downloads again later: not for the songs saved
        // without them on purpose. /range: the parameter can sit past v15.
        mutableClassDefByOrNull(MORPHE_LYRICS_SYNC)?.methods?.firstOrNull {
            it.name == "enqueuePlaylistBatch" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;")
        }?.let { method ->
            val register = method.implementation!!.registerCount - 1
            method.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $DOWNLOAD_CHOICE->lyricsWanted(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$register
                """
            )
            log.info("OfflineExtras: hooked Morphe's search for missing lyrics")
        } ?: log.warning("OfflineExtras: Morphe's enqueuePlaylistBatch not found; it can add lyrics saved without")

        // With "Spoof video streams" off (MicroG's tokens, 2.8.0's default) Morphe no longer keeps the app's
        // request headers, and its download clients would ask signed out.
        mutableClassDefByOrNull(MORPHE_SPOOF)?.methods?.firstOrNull {
            it.name == "fetchStreams" && it.parameterTypes.map(CharSequence::toString).take(2) == listOf("Ljava/lang/String;", "Ljava/util/Map;")
        }?.let { method ->
            method.addInstruction(0, "invoke-static/range { p0 .. p1 }, $AUDIO_STREAM->onAppRequest(Ljava/lang/String;Ljava/util/Map;)V")
            log.info("OfflineExtras: hooked Morphe's request headers")
        } ?: log.warning("OfflineExtras: Morphe's fetchStreams not found; its download clients can ask signed out")

        // A song removed from YT's downloads (Morphe's SponsorBlock hook of the removal): its things go too.
        mutableClassDefByOrNull(MORPHE_SPONSORBLOCK)?.methods?.firstOrNull {
            it.name == "offlineVideoRemoved" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
        }?.let { method ->
            method.addInstruction(0, "invoke-static/range { p0 .. p0 }, $OFFLINE_INDEX->removed(Ljava/lang/String;)V")
            log.info("OfflineExtras: hooked Morphe offlineVideoRemoved")
        } ?: log.warning("OfflineExtras: Morphe's offlineVideoRemoved not found; deletes are found at start only")
    }
}
