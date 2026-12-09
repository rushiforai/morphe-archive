package app.mapsvoice.patches.nowplaying

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.addSettingsRow
import app.mapsvoice.patches.music.COMPATIBILITY_YOUTUBE_MUSIC
import app.mapsvoice.patches.music.MediaBrowserAllowlistFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

// "Now playing card": Google Maps Automotive shows a card with the song YouTube Music is playing: its picture, title
// and artist, previous / play-pause / next, a seek bar, and the song's lyrics, scrolling with it.
// Select it for both apps.
// - Maps: a starter (NowPlaying, a content provider Android creates when Maps starts) puts the card on Maps' main
//   screen and, while Maps is on screen, connects to YouTube Music's player (its MediaBrowserService, as Android Auto
//   does). The lyrics show the lyrics and the sung line YouTube Music sends in its media session's extras.
// - YouTube Music: its player allowlist (AllowlistManager.isAllowlistedForMediaBrowser) also accepts Maps. Google's
//   Maps is on the list by Google's signature, which a patched Maps no longer has. Once Maps connects, the line being
//   sung is copied from Morphe's "Third-party lyrics" patch (its LyricsManager) into the session's extras.

private const val EXTENSION = "app.mapsvoice.extension.nowplaying"
private const val NOW_PLAYING_CLASS = "Lapp/mapsvoice/extension/nowplaying/NowPlaying;"
private const val SETTINGS_CLASS = "Lapp/mapsvoice/extension/nowplaying/NowPlayingSettings;"
private const val ACCESS_CLASS = "Lapp/mapsvoice/extension/nowplaying/NowPlayingAccess;"
private const val BROWSER_SERVICE_ACTION = "android.media.browse.MediaBrowserService"
private val PACKAGE_NAME = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")
private val POSITIONS = listOf("top-right", "top-left", "bottom-right", "bottom-left")

private val lyricsOption = booleanOption(
    key = "lyrics",
    default = true,
    title = "Lyrics",
    description = "Show the song's lyrics on the card, scrolling with the song (Maps). The card's lyrics button " +
        "can still hide them." +
        " The lyrics come from Morphe's " +
        "\"Third-party lyrics\" patch in YouTube Music, which must be applied there too.",
)

private val positionOption = stringOption(
    key = "position",
    default = "top-right",
    // The card is always at the right; "-left" values from older versions still work (as right).
    values = mapOf(
        "Top" to "top-right",
        "Bottom" to "bottom-right",
    ),
    title = "Card position",
    description = "Where the card starts at the right of Maps' screen: top or bottom (Maps). Drag it up or down to move it.",
    required = true,
) { it != null && it.trim() in POSITIONS }

private val musicAppOption = stringOption(
    key = "musicApp",
    default = "",
    title = "Music app",
    description = "Empty: YouTube Music (a renamed, patched one first). Or the package name of another music app " +
        "whose player accepts Maps (Maps).",
    required = false,
) { it.isNullOrBlank() || PACKAGE_NAME.matches(it.trim()) }

@Suppress("unused")
val nowPlayingCardPatch = patch(
    name = "Now playing card",
    description = "Google Maps Automotive shows a card with the song YouTube Music is playing: previous, " +
        "play/pause, next, a seek bar and the song's lyrics, scrolling as it plays (from Morphe's Third-party " +
        "lyrics). In YouTube Music " +
        "it only lets Maps connect, so it does nothing on its own: use it with Google Maps Automotive patched with " +
        "this same patch from darkfakinaway69's patches. Select it for both apps.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE, COMPATIBILITY_YOUTUBE_MUSIC)
    extendWith("extensions/extension.mpe")
    lyricsOption()
    positionOption()
    musicAppOption()

    execute {
        val packageName = resourceXml("AndroidManifest.xml").use { manifest ->
            val packageName = manifest.root.attribute("package") ?: ""
            if ("android.apps.maps" in packageName) {
                val application = manifest.elements("application").first()
                application.appendChild("provider") {
                    setAttribute("android:name", "$EXTENSION.NowPlaying")
                    setAttribute("android:authorities", "$packageName.mapsvoice.nowplaying")
                    setAttribute("android:exported", "false")
                }
                // Android 11+ shows an app only the packages it declares: Maps must see music players.
                val queries = manifest.elements("queries").firstOrNull() ?: manifest.root.appendChild("queries")
                val declared = queries.elements("action").any { it.attribute("android:name") == BROWSER_SERVICE_ACTION }
                if (!declared) {
                    queries.appendChild("intent") {
                        appendChild("action") { setAttribute("android:name", BROWSER_SERVICE_ACTION) }
                    }
                }
            }
            packageName
        }

        when {
            "android.apps.maps" in packageName -> {
                applyOptions()
                // Settings → Now playing card: which card styles a tap on the card goes through.
                addSettingsRow(SETTINGS_CLASS, "Now playing card")
            }
            "youtube.music" in packageName -> allowMaps()
            else -> throw PatchException("Now playing card: unknown app $packageName.")
        }
    }
}

/** Maps: the options become the bodies of NowPlaying's option methods. */
private fun applyOptions() {
    val methods = mutableClassDefBy(NOW_PLAYING_CLASS).methods
    fun method(name: String) = methods.single {
        it.name == name && it.parameterTypes.isEmpty() && AccessFlags.STATIC.isSet(it.accessFlags)
    }

    if (lyricsOption.value == false) {
        method("lyricsEnabled").addInstructions(0, "const/4 v0, 0x0\nreturn v0")
    }
    // Both are validated above: only letters, digits, '_', '.' and '-', so the literals need no escaping.
    val position = positionOption.value!!.trim()
    method("position").addInstructions(0, "const-string v0, \"$position\"\nreturn-object v0")
    val app = musicAppOption.value?.trim().orEmpty()
    if (app.isNotEmpty()) {
        method("musicApp").addInstructions(0, "const-string v0, \"$app\"\nreturn-object v0")
    }
}

/** YouTube Music: its player allowlist also accepts Maps. p1 = the calling app. */
private fun allowMaps() {
    MediaBrowserAllowlistFingerprint.method.apply {
        addInstructionsAtControlFlowLabel(
            0,
            """
                invoke-static/range { p1 .. p1 }, $ACCESS_CLASS->allowCaller(Ljava/lang/Object;)Z
                move-result t0
                if-eqz t0, :check
                return t0
            """,
            ExternalLabel("check", getInstruction(0)),
        )
    }
}
