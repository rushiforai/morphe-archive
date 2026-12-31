package app.ayham.patches.music.features

import app.ayham.patches.music.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

private const val FEATURES = "Lapp/ayham/extension/music/features/Features;"
private const val AUTOMIX = "app.ayham.extension.music.automix"
private const val SEEK_ACCESS = "Lapp/ayham/extension/music/features/SeekAccess;"

private const val LYRICS_GUARD = "Lapp/ayham/extension/music/features/LyricsGuard;"
private const val MORPHE_LYRICS_MATCH = "Lapp/morphe/extension/music/patches/lyrics/LyricsMatch;"
private const val MORPHE_LYRICS_CACHE = "Lapp/morphe/extension/music/patches/lyrics/storage/LyricsCache;"
private const val MORPHE_LYRICS_MODEL = "Lapp/morphe/extension/music/patches/lyrics/model/Lyrics;"
private const val MORPHE_LYRICS_MANAGER = "Lapp/morphe/extension/music/patches/lyrics/LyricsManager;"
private const val LYRIC_TIMING = "Lapp/ayham/extension/music/features/LyricTiming;"
private const val MORPHE_CROSSFADE = "Lapp/morphe/extension/music/patches/CrossfadePatch;"
private const val MORPHE_QUEUE_LIKES = "Lapp/morphe/extension/music/patches/QueueLikeFilterPatch;"
private const val MORPHE_JAM_BRIDGE = "Lapp/morphe/extension/music/patches/jam/YouTubeMusicBridge;"
private const val BACKUP = "Lapp/ayham/extension/music/features/SettingsBackup;"
private const val MORPHE_SETTING = "Lapp/morphe/extension/shared/settings/Setting;"
private const val MORPHE_SETTINGS_SCREEN = "Lapp/morphe/extension/shared/settings/preference/AbstractPreferenceFragment;"
private const val MORPHE_EXO_ACCESS = "Lapp/morphe/extension/music/patches/CrossfadePatch\$ExoPlayerAccess;"

internal object MusicActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/music/activities/MusicActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * The player and everything around it: the Apple Music style screen (fullscreen and animated covers, canvas,
 * artist pages, lyric line, best part, stats), automix with its transition editor and mix
 * files, lossless addons (with Dolby Atmos), the equalizer, and the "Fork settings" screen in Morphe's settings.
 * Everything that touches Morphe's own classes runs in finalize, which comes after every
 * patch's execute, so Morphe's extension classes and its ExoPlayer bridge are already there.
 * Each hook is optional: if its target is missing it logs and skips, the build never fails.
 */
val playerFeaturesPatch = patch(
    name = "Apple Music style player and Automix v2",
    description = "An Apple Music style now-playing screen (fullscreen and animated covers, canvas, lyric line, best part, stats), Automix v2 with a transition editor and mix files, lossless addons with Dolby Atmos, and an equalizer. Settings: Morphe settings > Fork settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)
    extendWith("extensions/extension.mpe")

    val log = Logger.getLogger("PlayerFeatures")

    execute {
        MusicActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $FEATURES->onActivityCreate(Landroid/app/Activity;)V",
        )

        // YT's landscape player hides the status and navigation bars through the old
        // View.setSystemUiVisibility flags, re-applied on each layout pass. Every such call goes
        // through PlayerScreen.systemUi, which leaves the hiding bits out while our sideways layout
        // has the bars shown (videos and portrait: as YT asked).
        val sysUi = "Landroid/view/View;->setSystemUiVisibility(I)V"
        val padRef = Regex("""^Landroid/[^;]+;->setPadding\(IIII\)V$""")
        // One pass over the app finds the classes of all three rewrites below. The method's name is
        // compared first: building the whole reference's text for every call is slow.
        val owners = mutableSetOf<String>()
        val padOwners = mutableSetOf<String>()
        val sessionCallbacks = mutableSetOf<String>()
        classDefForEach { c ->
            if (c.type.startsWith("Lapp/")) return@classDefForEach
            if (c.superclass == "Landroid/media/session/MediaSession\$Callback;") sessionCallbacks += c.type
            c.methods.forEach { m ->
                m.implementation?.instructions?.forEach { i ->
                    if (i.opcode.isVirtualCall()) {
                        val ref = (i as ReferenceInstruction).reference as? MethodReference
                        when (ref?.name) {
                            "setSystemUiVisibility" -> if (ref.toString() == sysUi) owners += c.type
                            "setPadding" -> if (padRef.matches(ref.toString())) padOwners += c.type
                        }
                    }
                }
            }
        }
        var routed = 0
        owners.forEach { type ->
            mutableClassDefBy(type).methods.forEach { m ->
                val impl = m.implementation ?: return@forEach
                impl.instructions.forEachIndexed { idx, i ->
                    if (i.opcode.isVirtualCall() && (i as ReferenceInstruction).reference.toString() == sysUi) {
                        m.replaceInstruction(idx, staticCallOf(i) +
                                "Lapp/ayham/extension/music/features/SystemBars;->systemUi(Landroid/view/View;I)V")
                        routed++
                    }
                }
            }
        }
        log.info("PlayerScreen: $routed setSystemUiVisibility calls routed")

        // YT drops the navigation bar's padding on its main layout while the player is up; each setPadding
        // call goes through SystemBars.padding, which keeps that one at least the bar's width.
        var padded = 0
        padOwners.forEach { type ->
            mutableClassDefBy(type).methods.forEach { m ->
                val impl = m.implementation ?: return@forEach
                impl.instructions.forEachIndexed { idx, i ->
                    if (i.opcode.isVirtualCall() && padRef.matches((i as ReferenceInstruction).reference.toString())) {
                        m.replaceInstruction(idx, staticCallOf(i) +
                                "Lapp/ayham/extension/music/features/SystemBars;->padding(Landroid/view/View;IIII)V")
                        padded++
                    }
                }
            }
        }
        log.info("PlayerScreen: $padded setPadding calls routed")

        // Automix: a pause from the notification, a headset or the car, as the system hands it to YT's session.
        // While a song loads YT shows it nowhere else.
        var pauses = 0
        sessionCallbacks.forEach { type ->
            mutableClassDefBy(type).methods.forEach { m ->
                val hook = when {
                    m.implementation == null -> null
                    m.name == "onPause" || m.name == "onStop" ->
                        "invoke-static {}, Lapp/ayham/extension/music/automix/Automix;->onSessionPause()V"
                    m.name == "onMediaButtonEvent" ->
                        "invoke-static/range { p1 .. p1 }, Lapp/ayham/extension/music/automix/Automix;->onSessionKey(Landroid/content/Intent;)V"
                    else -> null
                }
                if (hook != null) {
                    m.addInstruction(0, hook)
                    pauses++
                }
            }
        }
        if (pauses > 0) log.info("Features: hooked YT's session pause ($pauses methods)")
        else log.warning("Features: YT's session callback not found")
    }

    finalize {
        // The queue: Morphe 2.6.0 keeps YT's queue access only while its Jam setting is on (capture() returns
        // early otherwise); automix, Best Mix and the native check need it either way: told to us first.
        mutableClassDefByOrNull(MORPHE_JAM_BRIDGE)?.methods?.firstOrNull {
            it.name == "capture" && AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.size == 1
        }?.let { method ->
            method.addInstruction(0, "invoke-static/range { p0 .. p0 }, Lapp/ayham/extension/music/automix/MorpheQueue;->capture(Ljava/lang/Object;)V")
            log.info("Features: hooked Morphe's queue capture")
        } ?: log.warning("Features: Morphe's queue capture not found: automix reads Morphe's own queue field")

        // Best Mix (best-mix.md rule 9.1): the playlist the playing song was started from. Morphe's Queue likes
        // filter is told it with each player response (before its own setting is read): told to us first.
        mutableClassDefByOrNull(MORPHE_QUEUE_LIKES)?.methods?.firstOrNull {
            it.name == "onPlaylistChanged" && AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;", "Ljava/lang/String;", "I")
        }?.let { method ->
            method.addInstruction(
                0,
                "invoke-static/range { p0 .. p2 }, Lapp/ayham/extension/music/automix/QueueOrder;->onPlaylist(Ljava/lang/String;Ljava/lang/String;I)V",
            )
            log.info("Features: hooked onPlaylistChanged (Best Mix's playlist)")
        } ?: log.warning("Features: onPlaylistChanged not found: Best Mix keeps to the queue")

        // Item 2a: Morphe's crossfade reads its length here; the trigger point is length + buffer.
        mutableClassDefByOrNull(MORPHE_CROSSFADE)?.let { crossfade ->
            crossfade.methods.firstOrNull {
                it.name == "getCrossfadeDurationMs" && it.returnType == "I" && it.parameterTypes.isEmpty() &&
                        AccessFlags.STATIC.isSet(it.accessFlags)
            }
                ?.let { method ->
                    val returns = method.instructions.withIndex()
                        .filter { it.value.opcode == Opcode.RETURN }
                        .map { it.index to (it.value as OneRegisterInstruction).registerA }
                    // at the label, so a branch that jumps straight to the return runs the hook too
                    returns.reversed().forEach { (index, register) ->
                        method.addInstructionsAtControlFlowLabel(
                            index,
                            """
                                invoke-static/range { v$register .. v$register }, $FEATURES->overrideCrossfadeDurationMs(I)I
                                move-result v$register
                            """,
                        )
                    }
                    log.info("Features: hooked getCrossfadeDurationMs (${returns.size} returns)")
                } ?: log.warning("Features: getCrossfadeDurationMs not found")

            // Automix: a pause (or the first step of a skip) stops a running mix.
            crossfade.methods.firstOrNull {
                it.name == "onPauseVideo" && it.parameterTypes.isEmpty() && AccessFlags.STATIC.isSet(it.accessFlags)
            }?.let { method ->
                method.addInstruction(0, "invoke-static {}, Lapp/ayham/extension/music/automix/Automix;->onPauseVideo()V")
                log.info("Features: hooked onPauseVideo")
            } ?: log.warning("Features: onPauseVideo not found")

            // Item 2b: the incoming player, right when Morphe starts fading it in. From Morphe 2.5.0 a
            // seek's crossfade comes here too (its shadow player): told apart, so no mix takes it.
            val seekShadow = crossfade.methods.firstOrNull {
                it.name == "isSeekShadow" && it.returnType == "Z" && AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.parameterTypes.map(CharSequence::toString) == listOf(MORPHE_EXO_ACCESS)
            }
            crossfade.methods.firstOrNull {
                it.name == "onPendingPlayerReady" && AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.parameterTypes.map(CharSequence::toString) == listOf(MORPHE_EXO_ACCESS)
            }?.let { method ->
                if (seekShadow != null && (method.implementation?.registerCount ?: 0) > 1) {
                    method.addInstructions(
                        0,
                        """
                            invoke-static/range { p0 .. p0 }, $MORPHE_CROSSFADE->isSeekShadow($MORPHE_EXO_ACCESS)Z
                            move-result v0
                            invoke-static { v0 }, $FEATURES->noteSeekShadow(Z)V
                            invoke-static/range { p0 .. p0 }, $FEATURES->onIncomingPlayerReady(Ljava/lang/Object;)V
                        """,
                    )
                } else {
                    method.addInstruction(
                        0,
                        "invoke-static/range { p0 .. p0 }, $FEATURES->onIncomingPlayerReady(Ljava/lang/Object;)V",
                    )
                }
                log.info("Features: hooked onPendingPlayerReady (seek shadow told apart: ${seekShadow != null})")
            } ?: log.warning("Features: onPendingPlayerReady not found")

            // Morphe 2.5.0's "Fade on pause and resume": none while a mix runs, so the listener's pause
            // stops it at once (playback.md, the queue during a mix, rule 5).
            crossfade.methods.firstOrNull {
                it.name == "holdPauseForFade" && it.returnType == "Z" && AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;", "I")
            }?.takeIf { (it.implementation?.registerCount ?: 0) > 2 }?.let { method ->
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, Lapp/ayham/extension/music/automix/Automix;->mixRunning()Z
                        move-result v0
                        if-eqz v0, :fade
                        const/4 v0, 0x0
                        return v0
                        :fade
                        nop
                    """,
                )
                log.info("Features: no pause fade during a mix")
            } ?: log.info("Features: Morphe has no pause fade (before 2.5.0)")

            // Morphe 2.5.0's "Crossfade on seek": none while a mix runs; its decks follow YT's player.
            crossfade.methods.firstOrNull {
                it.name == "seekCrossfadeBlocker" && it.returnType == "Ljava/lang/String;" &&
                        AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty()
            }?.takeIf { (it.implementation?.registerCount ?: 0) > 0 }?.let { method ->
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, Lapp/ayham/extension/music/automix/Automix;->seekCrossfadeBlocker()Ljava/lang/String;
                        move-result-object v0
                        if-eqz v0, :check
                        return-object v0
                        :check
                        nop
                    """,
                )
                log.info("Features: no seek crossfade during a mix")
            } ?: log.info("Features: Morphe has no seek crossfade (before 2.5.0)")
        } ?: log.warning("Features: Morphe crossfade class not in app, crossfade hooks skipped")

        // Morphe's SponsorBlock: no skip during a mix, nor in the part a mix brought the song in at.
        mutableClassDefByOrNull("Lapp/morphe/extension/shared/sponsorblock/SegmentPlaybackController;")?.methods?.firstOrNull {
            it.name == "skipSegment" && it.returnType == "V" && AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.size == 2 &&
                (it.implementation?.registerCount ?: 0) > 2
        }?.let { method ->
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, Lapp/ayham/extension/music/automix/Automix;->holdSkip(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :skip
                    return-void
                    :skip
                    nop
                """,
            )
            log.info("Features: no SponsorBlock skip during a mix")
        } ?: log.warning("Features: Morphe's SponsorBlock skip not found; it may skip during a mix")

        // Item 3: seek on YT's ExoPlayer. Morphe already adds speed (patch_setPlaybackParameters).
        var exoImplType: String? = null
        classDefForEach { classDef ->
            if (MORPHE_EXO_ACCESS in classDef.interfaces) exoImplType = classDef.type
        }
        // Settings: our own rows in Morphe's settings screen (both the icon and plain variants).
        listOf("morphe_prefs.xml", "morphe_prefs_icons.xml", "morphe_prefs_icons_bold.xml").forEach { name ->
            resourceXmlOrNull("res/xml/$name")?.use { xml ->
                val root = xml.elements("PreferenceScreen").first()
                // All our settings in a screen of their own (Morphe opens nested screens itself); the
                // keys stay the same, so nothing set before is lost.
                root.insertChild(0, "PreferenceScreen") {
                setAttribute("android:key", "ayham_screen")
                setAttribute("android:title", "Fork settings")
                setAttribute("android:summary", "Player screen, artwork and canvas, lyrics, playback, downloads, Automix v2 and addons")
                // One switch per feature, stored by Morphe's settings screen in its own prefs file, in
                // groups (the keys are the same as before the groups, so nothing set is lost).
                listOf(
                    Triple("ayham_features", "Player screen", listOf(
                        Triple("ayham_ui", "Apple Music style player", "The now-playing screen in the style of Apple Music: info lines, title, lyric line, seek bar, big controls and output. YT's own buttons and menus stay underneath, so Morphe's settings still apply to them."),
                        Triple("ayham_fullArt", "Fullscreen cover art", "On the Apple Music style player in portrait, the cover fills the top of the screen and fades into the colours below while a song plays (or its animated cover shows); paused, it goes back to a card. Also in the player's … menu."),
                        Triple("ayham_stats", "Stats lines", "The audio format (codec, bitrate, channels, itag) and Automix v2's status for this and the next song."),
                        Triple("ayham_bestPartButton", "Best part button", "A button under the seek bar jumps to the song's best part (the part people replay most, or the one you set by holding it) early in the song. Off: only the mark on the bar and the menu's Play from the best part stay."),
                    )),
                    Triple("ayham_cat_art", "Artwork and canvas", listOf(
                        Triple("ayham_canvas", "Animated covers", "The album's motion art from Apple Music plays muted over YT's art, where the album has one. Off: Apple is never asked. Also in the player's … menu."),
                        Triple("ayham_canvasSpotify", "Canvas", "A full-screen video behind the player where the song has one (its Spotify canvas, or a loop of its music video). Off: neither is looked up. Also in the player's … menu."),
                    )),
                    Triple("ayham_cat_playback", "Playback", listOf(
                        Triple("ayham_eq", "Equalizer", "A preset on YT's audio output and on Automix v2's mixes. A change applies at once."),
                    )),
                    Triple("ayham_cat_downloads", "Downloads", listOf(
                        Triple("ayham_native", "Download popup", "Every download asks: the lossless file from your addons or YouTube's, and whether its lyrics, animated art and canvas are saved for offline. Off: YouTube's download only. Smart downloads are always YouTube's alone."),
                    )),
                ).forEach { (catKey, catTitle, switches) ->
                appendChild("PreferenceCategory") {
                    setAttribute("android:key", catKey)
                    setAttribute("android:title", catTitle)
                    switches.forEach { (key, title, summary) ->
                        appendChild("SwitchPreference") {
                            setAttribute("android:key", key)
                            setAttribute("android:title", title)
                            setAttribute("android:summary", summary)
                            setAttribute("android:defaultValue", if (key == "ayham_eq") "false" else "true")
                        }
                        // canvas.md §13: the sources in the order tried, mobile data, the qualities and the mode
                        if (key == "ayham_canvasSpotify") {
                            appendChild("app.ayham.extension.music.features.CanvasSourcesPreference") {
                                setAttribute("android:key", "ayham_canvas_sources")
                            }
                            // canvas.md §13 rule 9: the listener's own Spotify sign-in, asked first (§4 rule 0)
                            appendChild("app.ayham.extension.music.features.SpotifySignInPreference") {
                                setAttribute("android:key", "ayham_spotify_signin")
                                setAttribute("android:dependency", "ayham_canvasSpotify")
                            }
                            appendChild("SwitchPreference") {
                                setAttribute("android:key", "ayham_canvas_mobile")
                                setAttribute("android:title", "Off on mobile data")
                                setAttribute("android:summary", "On mobile data no canvas or animated cover is looked up or played.")
                                setAttribute("android:defaultValue", "false")
                            }
                            listOf(
                                Triple("ayham_canvas_apple_quality", "Animated cover quality", "720"),
                                Triple("ayham_canvas_yt_quality", "Music video canvas quality", "480"),
                                Triple("ayham_canvas_yt_mode", "Music video canvas mode", "clips"),
                            ).forEach { (k, t, d) ->
                                appendChild("$AUTOMIX.AutomixVersionPreference") {
                                    setAttribute("android:key", k)
                                    setAttribute("android:title", t)
                                    setAttribute("android:summary", "%s")
                                    setAttribute("android:defaultValue", d)
                                    setAttribute("android:dependency", if (k == "ayham_canvas_apple_quality") "ayham_canvas" else "ayham_canvasSpotify")
                                }
                            }
                        }
                        // canvas.md §13 rule 8: Apple's artist image and video on YT's artist pages, off by default
                        if (key == "ayham_canvasSpotify") {
                            appendChild("SwitchPreference") {
                                setAttribute("android:key", "ayham_artist_images")
                                setAttribute("android:title", "Artist images")
                                setAttribute("android:summary", "An artist's page shows their Apple Music picture at the top, where Apple has the artist under that exact name.")
                                setAttribute("android:defaultValue", "false")
                            }
                            listOf(
                                Triple("ayham_artist_videos", "Artist videos", "follow"),
                                Triple("ayham_artist_video_quality", "Artist video quality", "720"),
                            ).forEach { (k, t, d) ->
                                appendChild("$AUTOMIX.AutomixVersionPreference") {
                                    setAttribute("android:key", k)
                                    setAttribute("android:title", t)
                                    setAttribute("android:summary", "%s")
                                    setAttribute("android:defaultValue", d)
                                }
                            }
                        }
                        if (key == "ayham_canvas") appendChild("app.ayham.extension.music.features.ClearCanvasCachePreference") {
                            setAttribute("android:key", "ayham_clear_canvas_cache")
                        }
                        // the download popup saves these with each downloaded song; a row empties one kind
                        if (key == "ayham_native") listOf("art", "canvas").forEach { kind ->
                            appendChild("app.ayham.extension.music.features.ClearOfflinePreference") {
                                setAttribute("android:key", "ayham_clear_dl_$kind")
                            }
                        }
                        if (key == "ayham_native") appendChild("app.ayham.extension.music.features.ExportDownloadsPreference") {
                            setAttribute("android:key", "ayham_export_downloads")
                        }
                        if (key == "ayham_eq") appendChild("$AUTOMIX.AutomixVersionPreference") {
                            setAttribute("android:key", "ayham_eq_preset")
                            setAttribute("android:title", "Equalizer preset")
                            setAttribute("android:summary", "%s")
                            setAttribute("android:defaultValue", "bass")
                            setAttribute("android:dependency", "ayham_eq")
                        }
                    }
                }
                }
                // Automix, as in the YT Music Extension's popup.
                appendChild("PreferenceCategory") {
                    setAttribute("android:key", "ayham_automix")
                    setAttribute("android:title", "Automix v2")
                    appendChild("SwitchPreference") {
                        setAttribute("android:key", "ayham_automix_enabled")
                        setAttribute("android:title", "Automix v2")
                        setAttribute("android:summary", "The playing and the next song are analysed on your device (tempo, downbeats, intro, outro, where it is sung). When a song ends on its own it loops an instrumental bar into the next song, or blends on a phrase with the tempos matched (songs up to 12% apart). A pair further apart, or with clashing keys or bass, gets a beatless bridge, a filter mix, an echo out or a plain hand-over.")
                        setAttribute("android:defaultValue", "true")
                    }
                    appendChild("SwitchPreference") {
                        setAttribute("android:key", "ayham_automix_apple_analysis")
                        setAttribute("android:title", "Use Apple Music's analysis")
                        setAttribute("android:summary", "Apple Music has already worked out each song's beats, bars, key and where it is sung. With this on, a song Apple has is analysed in a fraction of the time, once its beats are checked against YouTube's copy. A song Apple doesn't have, or whose copy doesn't line up, is analysed the usual way. Songs already analysed keep their analysis.")
                        setAttribute("android:defaultValue", "true")
                        setAttribute("android:dependency", "ayham_automix_enabled")
                    }
                    appendChild("$AUTOMIX.AutomixVersionPreference") {
                        setAttribute("android:key", "ayham_automix_bars")
                        setAttribute("android:title", "Blend length")
                        setAttribute("android:summary", "%s")
                        setAttribute("android:defaultValue", "auto")
                        setAttribute("android:dependency", "ayham_automix_enabled")
                    }
                    appendChild("$AUTOMIX.AnalysedSongsPreference") {
                        setAttribute("android:key", "ayham_automix_saved")
                    }
                    appendChild("$AUTOMIX.MixFilesPreference") {
                        setAttribute("android:key", "ayham_automix_mix_files")
                    }
                }
                // Addons: songs played from the user's own addons, fitted to YouTube's audio.
                appendChild("PreferenceCategory") {
                    setAttribute("android:key", "ayham_addons_category")
                    setAttribute("android:title", "Addons")
                    appendChild("SwitchPreference") {
                        setAttribute("android:key", "ayham_addons")
                        setAttribute("android:title", "Play from addons")
                        setAttribute("android:summary", "Songs play from your addons when one has them (lossless where it can): the file is fetched ahead, lined up with YouTube's audio and matched to its loudness. YouTube plays the song until the addon's audio is ready and takes over again if the file fails.")
                        setAttribute("android:defaultValue", "false")
                    }
                    appendChild("app.ayham.extension.music.addons.AddonLinksPreference") {
                        setAttribute("android:key", "ayham_addon_links_ui")
                        setAttribute("android:dependency", "ayham_addons")
                    }
                    appendChild("SwitchPreference") {
                        setAttribute("android:key", "ayham_addon_mobile")
                        setAttribute("android:title", "Off on mobile data")
                        setAttribute("android:summary", "On mobile data songs play YouTube's audio: no addon is asked or streamed, and addon downloads wait for Wi-Fi.")
                        setAttribute("android:defaultValue", "false")
                        setAttribute("android:dependency", "ayham_addons")
                    }
                    appendChild("$AUTOMIX.AutomixVersionPreference") {
                        setAttribute("android:key", "ayham_addon_slack")
                        setAttribute("android:title", "Length match")
                        setAttribute("android:summary", "%s. How far an addon's file may be from YouTube's length.")
                        setAttribute("android:defaultValue", "5")
                        setAttribute("android:dependency", "ayham_addons")
                    }
                    appendChild("SwitchPreference") {
                        setAttribute("android:key", "ayham_addon_atmos")
                        setAttribute("android:title", "Dolby Atmos")
                        setAttribute("android:summary", "Where an addon has a song in Dolby Atmos, that version plays (on phones with a Dolby decoder), lined up with YouTube's audio like the others. Atmos is its own mix, so it can sound different from YouTube's. Also an Atmos choice in the download popup. Off: stereo only (songs downloaded in Atmos still play in Atmos).")
                        setAttribute("android:defaultValue", "false")
                        setAttribute("android:dependency", "ayham_addons")
                    }
                }
                }
                log.info("Features: settings row added to $name")
            } ?: log.warning("Features: $name not found")
        }

        // Stats for nerds: capture every player instance at the end of its constructors.
        exoImplType?.let { implType ->
            mutableClassDefBy(implType).methods.filter { it.name == "<init>" }.forEach { ctor ->
                val returns = ctor.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
                returns.reversed().forEach { index ->
                    ctor.addInstructionsAtControlFlowLabel(
                        index,
                        "invoke-static/range { p0 .. p0 }, Lapp/ayham/extension/music/features/PlayerTap;->capturePlayer(Ljava/lang/Object;)V",
                    )
                }
                log.info("Features: stats capture in $implType <init> (${returns.size} returns)")
            }
        }

        exoImplType?.let { implType ->
            // BasePlayer.seekTo(long): this.getCurrentMediaItemIndex(); seekTo(index, position, false).
            var seekRef: String? = null
            var type: String? = implType
            while (type != null && seekRef == null) {
                val classDef = classDefByOrNull(type) ?: break
                classDef.methods.firstOrNull { method ->
                    val insns = method.implementation?.instructions?.toList() ?: return@firstOrNull false
                    method.returnType == "V" &&
                            method.parameterTypes.map(CharSequence::toString) == listOf("J") &&
                            AccessFlags.FINAL.isSet(method.accessFlags) &&
                            insns.size == 5 &&
                            insns[0].opcode == Opcode.INVOKE_VIRTUAL &&
                            ((insns[0] as ReferenceInstruction).reference as MethodReference).let {
                                it.returnType == "I" && it.parameterTypes.isEmpty()
                            } &&
                            insns[3].opcode == Opcode.INVOKE_VIRTUAL &&
                            ((insns[3] as ReferenceInstruction).reference as MethodReference).let {
                                it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("I", "J", "Z")
                            }
                }?.let { seekRef = "${classDef.type}->${it.name}(J)V" }
                type = classDef.superclass
            }

            if (seekRef == null) {
                log.warning("Features: seekTo(long) not found in the hierarchy of $implType")
            } else {
                mutableClassDefBy(implType).apply {
                    interfaces.add(SEEK_ACCESS)
                    methods.add(
                        ImmutableMethod(
                            this.type,
                            "ayham_seekTo",
                            listOf(ImmutableMethodParameter("J", null, null)),
                            "V",
                            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                            null,
                            null,
                            MutableMethodImplementation(3),
                        ).toMutable().apply {
                            addInstructions(
                                0,
                                """
                                    invoke-virtual { p0, p1, p2 }, $seekRef
                                    return-void
                                """,
                            )
                        },
                    )
                }
                log.info("Features: added ayham_seekTo to $implType -> $seekRef")
            }

            // Automix: a gate at the start of ExoPlayer.setVolume(float), found as the
            // method Morphe's patch_setVolume bridge calls, so our mix can hold YT's players silent.
            val bridge = classDefByOrNull(implType)?.methods?.firstOrNull {
                it.name == "patch_setVolume" && it.parameterTypes.map(CharSequence::toString) == listOf("F")
            }
            val volumeRef = bridge?.implementation?.instructions?.firstNotNullOfOrNull { insn ->
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)
                    ?.takeIf { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("F") }
            }
            var gated = false
            var owner: String? = volumeRef?.definingClass
            while (volumeRef != null && owner != null && !gated) {
                val classDef = mutableClassDefByOrNull(owner) ?: break
                classDef.methods.firstOrNull { m ->
                    m.name == volumeRef.name && m.returnType == "V" &&
                            m.parameterTypes.map(CharSequence::toString) == listOf("F") && m.implementation != null
                }?.let { method ->
                    method.addInstructions(
                        0,
                        """
                            invoke-static/range { p0 .. p1 }, Lapp/ayham/extension/music/automix/Automix;->gate(Ljava/lang/Object;F)F
                            move-result p1
                        """,
                    )
                    gated = true
                    log.info("Features: volume gate in ${classDef.type}->${method.name}(F)V")
                }
                owner = classDef.superclass
            }
            if (!gated) log.warning("Features: setVolume not found (bridge=$bridge, ref=$volumeRef), no volume gate")
        } ?: log.warning("Features: no class implements Morphe's ExoPlayerAccess, seek skipped")

        // Lyrics: refuse wrong-language matches, and let a missed song be looked up once more.
        mutableClassDefByOrNull(MORPHE_LYRICS_MATCH)?.methods?.firstOrNull {
            it.name == "isValidLyrics" && it.parameterTypes.size == 2 && it.returnType == "Z" &&
                AccessFlags.STATIC.isSet(it.accessFlags)
        }?.takeIf { (it.implementation?.registerCount ?: 0) > 2 }?.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p1 }, $LYRICS_GUARD->refuses(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :check
                const/4 v0, 0x0
                return v0
                :check
                nop
            """,
        )?.also { log.info("Features: hooked Morphe isValidLyrics") }
            ?: log.warning("Features: Morphe isValidLyrics not found")

        mutableClassDefByOrNull(MORPHE_LYRICS_CACHE)?.methods?.firstOrNull {
            it.name == "get" && it.parameterTypes.size == 3 && it.returnType == MORPHE_LYRICS_MODEL &&
                AccessFlags.STATIC.isSet(it.accessFlags)
        }?.takeIf { (it.implementation?.registerCount ?: 0) > 3 }?.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p2 }, $LYRICS_GUARD->aroundCacheGet(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)[Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :original
                # p1 (the source) is free here: the original code is skipped (const/16: p1 may be past v15)
                const/16 p1, 0x0
                aget-object v0, v0, p1
                check-cast v0, $MORPHE_LYRICS_MODEL
                return-object v0
                :original
                nop
            """,
        )?.also { log.info("Features: hooked Morphe LyricsCache.get") }
            ?: log.warning("Features: Morphe LyricsCache.get not found")

        // The lyrics clock (its live strip, full view and mini lines): during an automix mix our deck's
        // time stands in for YT's held player. -1 from ours leaves Morphe's own.
        mutableClassDefByOrNull(MORPHE_LYRICS_MANAGER)?.methods?.firstOrNull {
            it.name == "computeExpectedPositionMs" && it.returnType == "J" && it.parameterTypes.isEmpty() &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        }?.takeIf { (it.implementation?.registerCount ?: 0) >= 5 }?.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $LYRIC_TIMING->deckPositionMs(Ljava/lang/Object;)J
                move-result-wide v0
                const-wide/16 v2, -0x1
                cmp-long v2, v0, v2
                if-eqz v2, :own
                return-wide v0
                :own
                nop
            """,
        )?.also { log.info("Features: hooked Morphe LyricsManager.computeExpectedPositionMs") }
            ?: log.warning("Features: Morphe LyricsManager.computeExpectedPositionMs not found, the lyrics follow YT's player during mixes")

        // Morphe's Import / Export (and its automatic export, the same text) carries our settings too.
        mutableClassDefByOrNull(MORPHE_SETTING)?.methods?.let { methods ->
            fun static(name: String, vararg parameters: String) = methods.firstOrNull {
                it.name == name && AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.map(CharSequence::toString) == parameters.toList()
            }
            val export = static("exportToJson", "Landroid/app/Activity;")
            val importing = static("importFromJSON", "Landroid/app/Activity;", "Ljava/lang/String;")?.takeIf { (it.implementation?.registerCount ?: 0) > 2 }
            if (export == null || importing == null) {
                log.warning("Features: Morphe's settings export or import not found, ours are not in it")
                return@let
            }
            fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.onReturns(opcode: Opcode, hook: (Int) -> String) = instructions.withIndex()
                .filter { it.value.opcode == opcode }
                .map { it.index to (it.value as OneRegisterInstruction).registerA }
                .reversed()
                .forEach { (index, register) -> addInstructionsAtControlFlowLabel(index, hook(register)) }
            export.onReturns(Opcode.RETURN_OBJECT) {
                """
                    invoke-static/range { v$it .. v$it }, $BACKUP->exported(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$it
                """
            }
            importing.onReturns(Opcode.RETURN) {
                """
                    invoke-static/range { v$it .. v$it }, $BACKUP->imported(Z)Z
                    move-result v$it
                """
            }
            importing.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $BACKUP->refuses(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :import
                    const/4 v0, 0x0
                    return v0
                    :import
                    nop
                """,
            )
            static("exportIncludesSensitiveSettings")?.takeIf { (it.implementation?.registerCount ?: 0) > 0 }?.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $BACKUP->holdsPrivateData()Z
                    move-result v0
                    if-eqz v0, :own
                    return v0
                    :own
                    nop
                """,
            ) ?: log.warning("Features: Morphe exportIncludesSensitiveSettings not found, no warning about add-on links")
            log.info("Features: hooked Morphe's settings export and import")
        } ?: log.warning("Features: Morphe Setting not found, our settings are not in its export")

        mutableClassDefByOrNull(MORPHE_SETTINGS_SCREEN)?.methods?.firstOrNull {
            it.name == "showImportExportTextDialog" && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
        }?.addInstruction(0, "invoke-static/range { p0 .. p0 }, $BACKUP->onExportDialog(Ljava/lang/Object;)V")
            ?: log.warning("Features: Morphe's export screen not found, no note on it")
    }
}

/** invoke-virtual and its /range form (a call with registers past v15 is compiled as the range one: audit B1-6). */
private fun Opcode.isVirtualCall() = this == Opcode.INVOKE_VIRTUAL || this == Opcode.INVOKE_VIRTUAL_RANGE

/** The same registers as [i], as a static call's head ("invoke-static {..}, " or its /range form). */
private fun staticCallOf(i: com.android.tools.smali.dexlib2.iface.instruction.Instruction): String = when (i) {
    is com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc ->
        "invoke-static/range { v${i.startRegister} .. v${i.startRegister + i.registerCount - 1} }, "
    is com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c ->
        "invoke-static { " + listOf(i.registerC, i.registerD, i.registerE, i.registerF, i.registerG).take(i.registerCount).joinToString { "v$it" } + " }, "
    else -> error("not an invoke: ${i.opcode}")
}
