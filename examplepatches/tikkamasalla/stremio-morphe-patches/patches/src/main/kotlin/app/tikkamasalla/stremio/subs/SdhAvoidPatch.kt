package app.tikkamasalla.stremio.subs

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.tikkamasalla.stremio.inactive
import app.tikkamasalla.stremio.introskip.Constants
import app.tikkamasalla.stremio.introskip.PlayerViewSetPlayerFingerprint
import app.tikkamasalla.stremio.introskip.PreferencesFragmentOnCreatePreferencesFingerprint
import app.tikkamasalla.stremio.introskip.StartStreamPlaybackFingerprint
import app.tikkamasalla.stremio.introskip.hookReturnVoidWithThis
import app.tikkamasalla.stremio.introskip.playerAssignedIndex
import app.tikkamasalla.stremio.introskip.resolvePlayerInterface
import app.tikkamasalla.stremio.tryHook
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION_CLASS = "Lapp/tikkamasalla/stremio/subs/SdhAvoid;"
private const val EXTENSION_SETTINGS = "Lapp/tikkamasalla/stremio/subs/SdhSettings;"
private const val SIDELOAD_OVERLAP = "Lapp/tikkamasalla/stremio/subs/SideloadOverlap;"
private const val SDH_VERSION = "1.0.0"
private const val SDH_REPO = "https://github.com/tikkamasalla/stremio-morphe-patches"

/** Prefers full dialogue subtitles over SDH/CC tracks and cleans leftovers. Default ON. */
val avoidSdhPatch = bytecodePatch(
    name = "Avoid SDH subtitles",
    description = "Prefers full dialogue subtitles over SDH/CC tracks and strips sound notes when none remain.\n\nAvoid SDH v$SDH_VERSION\nRepository: $SDH_REPO",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Track ranking and content sampling on the same player the skip uses.
        tryHook("Media3 PlayerView.setPlayer") {
            PlayerViewSetPlayerFingerprint.method.addInstructions(
                0,
                "invoke-static {p0, p1}, $EXTENSION_CLASS->onPlayerSet(Landroid/view/View;Landroidx/media3/common/Player;)V",
            )
        }

        // TV playback entry point (Stremio 1.6.12 flow, engine-agnostic):
        // runs right after startStreamPlayback assigns this.player (index 5).
        val startStream = tryHook("PlayerFragment.startStreamPlayback of 1.6.12") {
            StartStreamPlaybackFingerprint.method
        }
        // Matched: a moved hook point must fail the patch visibly, so nothing below is caught.
        startStream?.addInstructions(
            playerAssignedIndex(startStream),
            """
                iget-object v0, p0, Lcom/stremio/tv/views/player/PlayerFragment;->player:Lcom/stremio/common/players/StremioPlayer;
                invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
                move-result-object v1
                invoke-static {v1, v0}, $EXTENSION_CLASS->onPlayerSet(Landroid/view/View;Landroidx/media3/common/Player;)V
            """.trimIndent(),
        )

        // Cue cleaner: every subtitle shown passes through setCues. Same p1 register in, move-result back,
        // no new registers. Media3 named (1.6.12, 1.10.x): the typed cleaner. Renamed (1.12.0, 2.5.0): SdhPort
        // finds the cue fields by type, so no Media3 name is needed.
        tryHook("SubtitleView.setCues") {
            val cleaner = if (classDefByOrNull("Landroidx/media3/common/text/Cue;") != null) {
                "$EXTENSION_CLASS->cleanCues(Ljava/util/List;)Ljava/util/List;"
            } else {
                "$SDH_PORT->cleanCues(Ljava/util/List;)Ljava/util/List;"
            }
            SubtitleViewSetCuesFingerprint.method.addInstructions(
                0,
                """
                    invoke-static {p1}, $cleaner
                    move-result-object p1
                """.trimIndent(),
            )
        } ?: inactive("Avoid SDH subtitles: removing sound notes from the text")

        // Sideloaded SRT overlap (named Media3 builds: 1.6.12, 1.10.x): the legacy decoder path builds
        // CuesWithTimingSubtitle, whose constructor keeps only the later of two overlapping cues.
        // The argument list is split into overlap-free slices first, so both lines reach setCues and
        // the merge above stacks them. Same list back when nothing overlaps. Builds whose player is
        // mpv never touch this constructor, so the hook is inert there; renamed Media3 builds fail
        // the fingerprint and keep stock behaviour.
        tryHook("CuesWithTimingSubtitle") {
            CuesWithTimingSubtitleFingerprint.method.addInstructions(
                0,
                """
                    invoke-static/range {p1 .. p1}, $SIDELOAD_OVERLAP->expandLegacyCues(Ljava/util/List;)Ljava/util/List;
                    move-result-object p1
                """.trimIndent(),
            )
        } ?: inactive("Overlapping lines in addon subtitles")

        // Compose builds (1.10.x+; the resolver finds the MPV engine there, never in 1.6.12): rank the app's own
        // default subtitle choice for every engine, watch setTrack, and switch mpv's SDH filter on.
        val ranking = tryHook("track model of the newer players") {
            val iface = resolvePlayerInterface()
            val model = iface?.let { resolveTrackModel(it) }
            iface != null && model != null && hookTrackSelection(iface, model)
        }
        if (startStream == null && ranking != true) inactive("Avoid SDH subtitles")
        tryHook("mpv engine") {
            MpvLibInitFingerprint.method.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, $SDH_PORT->onMpvInit(Ljava/lang/Object;)V",
            )
        }

        // Settings rows in Stremio Settings > Playback (fail soft).
        tryHook("rows in the 1.6.12 settings screens") {
            hookReturnVoidWithThis(PreferencesFragmentOnCreatePreferencesFingerprint.method, "$EXTENSION_SETTINGS->add(Landroidx/preference/PreferenceFragmentCompat;)V")
        }
    }
}
