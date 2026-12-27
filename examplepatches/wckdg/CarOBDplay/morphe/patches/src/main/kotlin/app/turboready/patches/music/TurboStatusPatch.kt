package app.turboready.patches.music

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import app.turboready.patches.music.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.turboready.patches.music.Constants.EXTENSION_CLASS
import app.turboready.patches.music.Constants.TURBOREADY_AUTHORITY
import app.turboready.patches.music.Constants.TURBOREADY_PERMISSION

/**
 * Shows the engine state from the TurboReady app in the artist line of the song, as Android Auto
 * and the media notification show it: "🟢 85 °C PUSH · Artist", during cooldown "🔵 TURBO 45 s · 93 °C · Artist".
 * The engine text comes first, so a long artist list is cut with "…" instead of the engine state.
 *
 * The song picture becomes an engine panel (ring, big temperature or countdown, oil, coolant, boost)
 * during warm-up and turbo cooldown, and a button in the media controls switches picture <-> panel.
 *
 * The patch does no OBD or Bluetooth work. It only reads TurboReady's broadcast/ContentProvider.
 * Without fresh data (TurboReady off, car off, data older than 10 s) the metadata stays original.
 */
@Suppress("unused")
val turboStatusPatch = patch(
    name = "TurboReady engine status",
    description = "Adds the engine state from the TurboReady app (oil temperature, EASY / ALMOST / PUSH, " +
        "turbo cooldown) to the artist line in Android Auto and the media notification, shows an engine " +
        "panel instead of the song picture during warm-up and cooldown, and adds a button to switch " +
        "picture and panel. Changes nothing when TurboReady has no fresh data.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    extendWith("extensions/extension.mpe")

    val testMode by booleanOption(
        key = "testMode",
        default = false,
        title = "Test mode",
        description = "Always adds the fixed text \"TurboReady TEST\" to the artist line, without TurboReady. " +
            "Use it once to check that the patch shows up in Android Auto, then patch again without it.",
        required = true
    )

    val engineAfterArtist by booleanOption(
        key = "engineAfterArtist",
        default = false,
        title = "Engine text after the artist",
        description = "Shows \"Artist · 🟢 85 °C PUSH\" instead of \"🟢 85 °C PUSH · Artist\". " +
            "Long artist names then hide the engine state, because the line is cut at the end.",
        required = true
    )

    val autoPanel by booleanOption(
        key = "autoPanel",
        default = true,
        title = "Engine panel automatically",
        description = "Shows the engine panel instead of the song picture while the engine warms up and during " +
            "the turbo cooldown. Off: only the button in the media controls switches to the panel.",
        required = true
    )

    execute {
        // 1. Manifest: hold TurboReady's permission (needed to receive its broadcast and read its
        //    provider) and declare the provider as visible (Android 11+ package visibility).
        var applicationClass: String? = null
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            (doc.getElementsByTagName("application").item(0) as? org.w3c.dom.Element)
                ?.getAttribute("android:name")?.takeIf { it.isNotEmpty() }
                ?.let { name ->
                    val full = if (name.startsWith(".")) manifest.getAttribute("package") + name else name
                    applicationClass = "L" + full.replace('.', '/') + ";"
                }

            manifest.insertBefore(
                doc.createElement("uses-permission").apply {
                    setAttribute("android:name", TURBOREADY_PERMISSION)
                },
                manifest.firstChild
            )

            val queries = doc.getElementsByTagName("queries").let { list ->
                if (list.length > 0) list.item(0) as org.w3c.dom.Element
                else doc.createElement("queries").also { manifest.insertBefore(it, manifest.firstChild) }
            }
            queries.appendChild(
                doc.createElement("provider").apply {
                    setAttribute("android:authorities", TURBOREADY_AUTHORITY)
                }
            )
        }

        // 2. Test mode: the extension asks isTestMode(), which returns false unless this option is on.
        if (testMode == true) TestModeFingerprint.method.returnEarly(true)
        if (engineAfterArtist == true) EngineAfterArtistFingerprint.method.returnEarly(true)
        if (autoPanel == false) AutoPanelFingerprint.method.returnEarly(false)

        // 3. Before every MediaSession.setMetadata(metadata) call of the app:
        //        TurboStatus.onSession(session)
        //        metadata = TurboStatus.decorate(metadata)
        //    The original call stays in place, so other patches hooking the same call still match.
        //    A range of one register works with any register number.
        SetMetadataCallFingerprint.matchAllMethodIndicesForEach { index ->
            val (sessionRegister, metadataRegister) = getInstruction(index).registersUsed

            addInstructions(
                index,
                """
                    invoke-static/range { v$sessionRegister .. v$sessionRegister }, $EXTENSION_CLASS->onSession(Landroid/media/session/MediaSession;)V
                    invoke-static/range { v$metadataRegister .. v$metadataRegister }, $EXTENSION_CLASS->decorate(Landroid/media/MediaMetadata;)Landroid/media/MediaMetadata;
                    move-result-object v$metadataRegister
                """
            )
        }

        // 4. Before every setPlaybackState(state): the state gets our button (custom action).
        SetPlaybackStateCallFingerprint.matchAllMethodIndicesForEach(requireMatches = false) { index ->
            val (sessionRegister, stateRegister) = getInstruction(index).registersUsed

            addInstructions(
                index,
                """
                    invoke-static/range { v$sessionRegister .. v$sessionRegister }, $EXTENSION_CLASS->onSession(Landroid/media/session/MediaSession;)V
                    invoke-static/range { v$stateRegister .. v$stateRegister }, $EXTENSION_CLASS->decoratePlayback(Landroid/media/session/PlaybackState;)Landroid/media/session/PlaybackState;
                    move-result-object v$stateRegister
                """
            )
        }

        // 5. Before every setCallback(callback[, handler]): wrapped, so the button press reaches us.
        //    Everything else goes on to the app's callback.
        listOf(SetCallbackCallFingerprint, SetCallbackHandlerCallFingerprint).forEach { fingerprint ->
            fingerprint.matchAllMethodIndicesForEach(requireMatches = false) { index ->
                val callbackRegister = getInstruction(index).registersUsed[1]

                addInstructions(
                    index,
                    """
                        invoke-static/range { v$callbackRegister .. v$callbackRegister }, $EXTENSION_CLASS->wrapCallback(Landroid/media/session/MediaSession${'$'}Callback;)Landroid/media/session/MediaSession${'$'}Callback;
                        move-result-object v$callbackRegister
                    """
                )
            }
        }

        // 6. In-app player (panel over the song picture, Song | Engine switch): the extension needs the
        //    activities, so it starts in Application.onCreate (the class named in the manifest, or the
        //    nearest superclass in the app that has onCreate).
        var type = applicationClass
        var hooked = false
        while (type != null && !hooked) {
            val cls = mutableClassDefByOrNull(type) ?: break
            val onCreate = cls.methods.firstOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.implementation != null }
            if (onCreate != null) {
                onCreate.addInstructions(
                    0,
                    "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onApplication(Landroid/app/Application;)V"
                )
                hooked = true
            } else {
                type = cls.superclass
            }
        }
        if (!hooked) println("TurboReady: no Application.onCreate found, the in-app player panel is not added")

        // 7. Button icons (white vectors, shown by Android Auto and the notification). Without them the
        //    extension falls back to system icons, so a failure here only changes the look.
        ICONS.forEach { (name, path) ->
            resourceFile("res/drawable/$name.xml", false).apply {
                parentFile.mkdirs()
                writeText(vector(path))
            }
        }
    }
}

/** Material icons "speed" and "music_note" (Apache 2.0). */
private val ICONS = mapOf(
    "turboready_ic_gauge" to "M20.38,8.57l-1.23,1.85a8,8 0,0 1,-0.22 7.58H5.07A8,8 0,0 1,15.58 6.85l1.85,-1.23A10,10 0,0 0,3.35 19a2,2 0,0 0,1.72 1h13.85a2,2 0,0 0,1.74 -1a10,10 0,0 0,-0.27 -10.44zM10.59,15.41a2,2 0,0 0,2.83 0l5.66,-8.49 -8.49,5.66a2,2 0,0 0,0 2.83z",
    "turboready_ic_music" to "M12,3v10.55c-0.59,-0.34 -1.27,-0.55 -2,-0.55c-2.21,0 -4,1.79 -4,4s1.79,4 4,4s4,-1.79 4,-4V7h4V3h-6z",
)

private fun vector(path: String) = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF" android:pathData="$path"/>
</vector>
"""
