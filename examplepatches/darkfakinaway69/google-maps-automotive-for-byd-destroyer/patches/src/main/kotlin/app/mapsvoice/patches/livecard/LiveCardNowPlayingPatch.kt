package app.mapsvoice.patches.livecard

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.settings.addToBydSettings
import app.mapsvoice.patches.music.COMPATIBILITY_YOUTUBE_MUSIC
import app.mapsvoice.patches.music.MediaBrowserAllowlistFingerprint
import app.mapsvoice.patches.music.COMPATIBILITY_SPOTIFY_PHONE
import app.mapsvoice.patches.music.spotifyOnGetRoot
import app.mapsvoice.patches.music.allowSpotifyCaller
import app.mapsvoice.patches.music.spotifySees
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import java.util.logging.Logger

// "Live card: Now playing" (Google Maps Automotive) shows a card with the song YouTube Music is playing: its picture,
// title and artist, previous / play-pause / next, a seek bar, and the song's lyrics, scrolling with it.
// "Live card: Now playing support" (YouTube Music, Spotify) lets Maps connect to the app's player.
// - Maps: a starter (NowPlaying, a content provider Android creates when Maps starts) puts the card on Maps' main
//   screen and, while Maps is on screen, connects to YouTube Music's player (its MediaBrowserService, as Android Auto
//   does), to every music app of the "Music apps" option, and follows the one playing. The lyrics: those YouTube Music
//   sends in its media session's extras (from Morphe's Third-party lyrics), else the lyrics YouTube Music itself shows
//   (Maps asks YouTube Music's web service, like YouTube Music's website).
// - YouTube Music: its player allowlist (AllowlistManager.isAllowlistedForMediaBrowser) also accepts Maps. Google's
//   Maps is on the list by Google's signature, which a patched Maps no longer has. Once Maps connects, the line being
//   sung is copied from Morphe's "Third-party lyrics" patch (its LyricsManager) into the session's extras.
// - Spotify: its player (SpotifyMediaBrowserService) answers only apps on its list, by package and certificate, each
//   with the setup Spotify keeps for it; Google Maps is on it. onGetRoot first renames a patched Maps (checked by the
//   calling app's user id) to Google Maps, and its caller check accepts it, so Maps gets Google Maps' setup.
// - Maps: the map centre. Maps centres the map (and the car, while navigating) in its "safe area", the part of the
//   screen no panel covers (26.10: SafeArea, lfh; its bounds lfi: the primary bounds for Maps' buttons, the route view
//   bounds for the map's viewport). SafeArea's constructor first passes the route view's left and right edges
//   through MapCentre.mapLeft / mapRight, which leave out the open card (Settings → Live card: Now playing → Move the
//   map aside),
//   so the card no longer covers the car; the primary bounds' edges go through MapCentre.buttonsLeft / buttonsRight,
//   so Maps lays its buttons and Google logo out beside the open card (as Google's own media card does).

private const val EXTENSION = "app.mapsvoice.extension.livecard.nowplaying"
private const val NOW_PLAYING_CLASS = "Lapp/mapsvoice/extension/livecard/nowplaying/NowPlaying;"
private const val SETTINGS_CLASS = "Lapp/mapsvoice/extension/livecard/nowplaying/NowPlayingSettings;"
private const val SUPPORT_CLASS = "Lapp/mapsvoice/extension/livecard/nowplaying/youtubemusic/YouTubeMusicSupport;"
private const val SPOTIFY_SUPPORT_CLASS = "Lapp/mapsvoice/extension/livecard/nowplaying/spotify/SpotifySupport;"
private const val MAP_CENTRE_CLASS = "Lapp/mapsvoice/extension/livecard/MapCentre;"
private val nowPlayingLogger = Logger.getLogger("app.mapsvoice.patches.livecard.LiveCardNowPlayingPatch")

/** Maps' SafeArea.toString(): the class Maps centres the map in. */
internal object SafeAreaToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("SafeArea(safeAreaBounds="),
    ),
)
private const val BROWSER_SERVICE_ACTION = "android.media.browse.MediaBrowserService"
private val PACKAGE_NAME = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")

private val lyricsOption = booleanOption(
    key = "lyrics",
    default = true,
    title = "Lyrics",
    description = "Show the song's lyrics on the large card.",
)

private val musicAppsOption = stringOption(
    key = "musicApps",
    default = "",
    title = "Music apps",
    description = "Leave empty for YouTube Music and Spotify. For other apps, type their package names (not their names), " +
        "separated by commas, e.g. com.google.android.apps.youtube.music, com.spotify.music. " +
        "With more than one, the card shows the app that is playing.",
    required = false,
) { it.isNullOrBlank() || musicApps(it).all(PACKAGE_NAME::matches) }

/** The option's package names: split at commas (or spaces), without blanks or repeats. */
private fun musicApps(value: String) = value.split(',', ';', ' ', '\n', '\t').map(String::trim)
    .filter(String::isNotEmpty).distinct()

@Suppress("unused")
val liveCardNowPlayingPatch = patch(
    name = "Live card: Now playing",
    description = "Shows the song playing in YouTube Music or Spotify on the map, with its buttons and lyrics. " +
        "Also patch the music app with \"Live card: Now playing support\".",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")
    lyricsOption()
    musicAppsOption()

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val packageName = manifest.root.attribute("package") ?: ""
            if ("android.apps.maps" !in packageName) {
                throw PatchException("Live card: Now playing: not Google Maps ($packageName).")
            }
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
        applyOptions()
        keepMapCentreClear()
        // Settings → Live card: Now playing: card sizes, lyrics, map centre.
        addToBydSettings(SETTINGS_CLASS)
    }
}

@Suppress("unused")
val liveCardNowPlayingSupportPatch = patch(
    name = "Live card: Now playing support",
    description = "Lets Google Maps Automotive show the song of YouTube Music or Spotify on its " +
        "\"Live card: Now playing\". Nothing else changes in the music app.",
) {
    // Spotify: only Spotify 9.2.14 (com.spotify.music), the one of spotify-for-byd-destroyer (owner, 2026-12-19: BYD Multi
    // Patcher's com.spotify.musia is no longer supported).
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC, COMPATIBILITY_SPOTIFY_PHONE)
    extendWith("extensions/extension.mpe")

    execute {
        val spotifyRoot = spotifyOnGetRoot
        if (spotifyRoot != null) {
            allowSpotifyCaller(spotifyRoot, SPOTIFY_SUPPORT_CLASS, "Live card: Now playing support")
            // Spotify 9.2 (com.spotify.music, before Package name renames it) serves no Google Maps: Maps connects
            // as Waze, a navigation app on its list.
            if (packageMetadata.packageName == "com.spotify.music") {
                mutableClassDefBy(SPOTIFY_SUPPORT_CLASS).methods.single { it.name == "connectAs" }
                    .addInstructions(0, "const-string v0, \"com.waze\"\nreturn-object v0")
                nowPlayingLogger.info("Live card: Now playing support: Maps connects to Spotify as Waze")
                spotifyLyrics()
            }
            // The patched Maps under its default and automotive names (Google's own name is listed already).
            spotifySees("app.morphe.android.apps.maps", "app.morphe.android.apps.maps.automotive")
            nowPlayingLogger.info("Live card: Now playing support: Spotify lets Maps connect")
        } else {
            allowMaps()
        }
    }
}

/**
 * Spotify 9.2: Spotify's own lyrics for the card (SpotifyLyrics, which runs in Spotify).
 * - Spotify's lyrics service: the Retrofit interface with a call to "color-lyrics/v3/track/{trackId}".
 * - Where Spotify makes it: a static method (service maker) taking Spotify's Retrofit and returning the service, called
 *   with the Retrofit from a method of Spotify's app component (its dependency graph). SpotifyLyrics.component keeps
 *   the component when it's made (at Spotify's start), and SpotifyLyrics.createService does the same two calls.
 * - Spotify's media session: every MediaSession.setMetadata and setExtras call goes through SpotifyLyrics (it reads the
 *   song, and keeps the lyrics in the extras when Spotify sets its own).
 */
private fun spotifyLyrics() {
    val lyrics = "Lapp/mapsvoice/extension/livecard/nowplaying/spotify/SpotifyLyrics;"
    val session = "Landroid/media/session/MediaSession;"
    val endpoint = "color-lyrics/v3/track/{trackId}"

    var serviceType: String? = null
    classDefForEach { c ->
        if (serviceType != null || !AccessFlags.INTERFACE.isSet(c.accessFlags)) return@classDefForEach
        val found = c.methods.any { m ->
            m.annotations.any { a ->
                a.elements.any { (it.value as? StringEncodedValue)?.value == endpoint }
            }
        }
        if (found) serviceType = c.type
    }
    val service = serviceType ?: throw PatchException("Live card: no Spotify lyrics service ($endpoint)")

    // One pass over Spotify's code: media session calls, and calls of the service maker.
    val sessionCalls = mutableListOf<ClassDef>()
    var maker: MethodReference? = null
    var provider: MethodReference? = null
    classDefForEach { c ->
        if (c.type.startsWith("Lapp/mapsvoice/") || c.type.startsWith("Lapp/morphe/")) return@classDefForEach
        var callsSession = false
        for (m in c.methods) {
            val code = m.implementation?.instructions?.toList() ?: continue
            code.forEachIndexed { i, ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                if (ref.definingClass == session && (ref.name == "setMetadata" || ref.name == "setExtras") &&
                    ins.opcode == Opcode.INVOKE_VIRTUAL
                ) callsSession = true
                if (maker == null && ins.opcode == Opcode.INVOKE_STATIC && ref.returnType == service &&
                    ref.parameterTypes.size == 1
                ) {
                    // The Retrofit argument comes from the call just before (move-result in between).
                    val before = (i - 1 downTo maxOf(0, i - 3)).asSequence().map { code[it] }.firstOrNull {
                        it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_INTERFACE
                    }
                    val from = (before as? ReferenceInstruction)?.reference as? MethodReference
                    if (from != null && from.returnType == ref.parameterTypes[0].toString() &&
                        from.parameterTypes.isEmpty()
                    ) {
                        maker = ref
                        provider = from
                    }
                }
            }
        }
        if (callsSession) sessionCalls += c
    }
    val serviceMaker = maker ?: throw PatchException("Live card: no maker of Spotify's lyrics service")
    val retrofitProvider = provider!!
    val retrofitType = serviceMaker.parameterTypes[0].toString()

    // Media session calls.
    var replaced = 0
    for (c in sessionCalls) {
        for (m in mutableClassDefBy(c).methods) {
            if (m.implementation == null) continue
            m.instructions.toList().forEachIndexed { i, ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                if (ins.opcode != Opcode.INVOKE_VIRTUAL || ref.definingClass != session) return@forEachIndexed
                val argument = when (ref.name) {
                    "setMetadata" -> "Landroid/media/MediaMetadata;"
                    "setExtras" -> "Landroid/os/Bundle;"
                    else -> return@forEachIndexed
                }
                val call = ins as FiveRegisterInstruction
                m.replaceInstruction(
                    i,
                    "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                        "$lyrics->${ref.name}($session$argument)V",
                )
                replaced++
            }
        }
    }
    if (replaced == 0) throw PatchException("Live card: no media session calls in Spotify")

    // Spotify's app component (the provider's class), at the end of its constructors.
    val component = retrofitProvider.definingClass
    val constructors = mutableClassDefBy(component).methods.filter { it.name == "<init>" && it.implementation != null }
    if (constructors.isEmpty()) throw PatchException("Live card: Spotify's component $component has no constructor")
    for (init in constructors) {
        init.instructions.toList().withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }.sortedDescending()
            .forEach { i -> init.addInstruction(i, "invoke-static/range { p0 .. p0 }, $lyrics->component(Ljava/lang/Object;)V") }
    }

    // createService: the component's Retrofit, then the service maker.
    mutableClassDefBy(lyrics).methods.single { it.name == "createService" }.addInstructions(
        0,
        """
            check-cast p0, $component
            invoke-virtual { p0 }, $retrofitProvider
            move-result-object p0
            check-cast p0, $retrofitType
            invoke-static { p0 }, $serviceMaker
            move-result-object p0
            return-object p0
        """,
    )
    nowPlayingLogger.info(
        "Live card: Now playing support: Spotify lyrics ($service, made by $serviceMaker from $retrofitProvider), " +
            "$replaced media session calls",
    )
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
    // Validated above: only letters, digits, '_', '.', ',' and '-', so the literals need no escaping.
    // Package names only (validated above), joined with commas.
    val apps = musicApps(musicAppsOption.value.orEmpty()).joinToString(",")
    if (apps.isNotEmpty()) {
        method("musicAppsOption").addInstructions(0, "const-string v0, \"$apps\"\nreturn-object v0")
    }
}

/**
 * Maps: SafeArea(bounds, size) first replaces its bounds with ones whose route view (the map's viewport) leaves out
 * the open card: new Bounds(primary, new Rect(MapCentre.mapLeft(l, r), top, MapCentre.mapRight(l, r), bottom)), then
 * the same for the primary bounds (Maps' buttons and Google logo) with MapCentre.buttonsLeft / buttonsRight, each only
 * when that changes anything. The bounds class and its rectangle class are found from SafeArea's constructor.
 */
private fun keepMapCentreClear() {
    val safeAreaType = SafeAreaToStringFingerprint.method.definingClass
    val init = mutableClassDefBy(safeAreaType).methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.size == 2
    } ?: throw PatchException("Live card: Now playing: no SafeArea constructor in $safeAreaType")
    val boundsType = init.parameterTypes[0].toString()

    // Bounds(primary, routeView): which field each parameter goes to.
    val boundsInit = mutableClassDefBy(boundsType).methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.size == 2 &&
            it.parameterTypes[0].toString() == it.parameterTypes[1].toString()
    } ?: throw PatchException("Live card: Now playing: no safe area bounds constructor in $boundsType")
    val rectType = boundsInit.parameterTypes[0].toString()
    val (primary, route) = storedParameters(boundsInit, 2, rectType)

    // Rect(left, top, right, bottom).
    val rectInit = mutableClassDefBy(rectType).methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("I", "I", "I", "I")
    } ?: throw PatchException("Live card: Now playing: no $rectType(int, int, int, int)")
    val (left, top, right, bottom) = storedParameters(rectInit, 4, "I")

    // Right after super(): v0..v4 are free (the constructor sets them before use), p1 is the bounds.
    val registers = init.implementation!!.registerCount
    if (AccessFlags.STATIC.isSet(init.accessFlags) || registers - 3 < 5) {
        throw PatchException("Live card: Now playing: unexpected registers in $init")
    }
    val superCall = init.instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_DIRECT && it.getReference<MethodReference>()?.name == "<init>"
    }
    if (superCall < 0) throw PatchException("Live card: Now playing: no super() in $init")
    init.addInstructionsWithLabels(
        superCall + 1,
        """
            iget-object v0, p1, $route
            iget v1, v0, $left
            iget v2, v0, $right
            invoke-static { v1, v2 }, $MAP_CENTRE_CLASS->mapLeft(II)I
            move-result v3
            invoke-static { v1, v2 }, $MAP_CENTRE_CLASS->mapRight(II)I
            move-result v4
            if-ne v3, v1, :adjust
            if-eq v4, v2, :keep
            :adjust
            iget v1, v0, $top
            iget v2, v0, $bottom
            new-instance v0, $rectType
            invoke-direct { v0, v3, v1, v4, v2 }, $rectType-><init>(IIII)V
            iget-object v1, p1, $primary
            new-instance p1, $boundsType
            invoke-direct { p1, v1, v0 }, $boundsType-><init>($rectType$rectType)V
            :keep
            iget-object v0, p1, $primary
            iget v1, v0, $left
            iget v2, v0, $right
            invoke-static { v1, v2 }, $MAP_CENTRE_CLASS->buttonsLeft(II)I
            move-result v3
            invoke-static { v1, v2 }, $MAP_CENTRE_CLASS->buttonsRight(II)I
            move-result v4
            if-ne v3, v1, :buttons
            if-eq v4, v2, :buttonsKept
            :buttons
            iget v1, v0, $top
            iget v2, v0, $bottom
            new-instance v0, $rectType
            invoke-direct { v0, v3, v1, v4, v2 }, $rectType-><init>(IIII)V
            iget-object v1, p1, $route
            new-instance p1, $boundsType
            invoke-direct { p1, v0, v1 }, $boundsType-><init>($rectType$rectType)V
            :buttonsKept
            nop
        """,
    )
    nowPlayingLogger.info("Live card: Now playing: map centre and Maps' buttons kept clear of the card in $init")
}

/** The fields a constructor stores its first [count] parameters in (`iput pN, this, field`), in parameter order. */
private fun storedParameters(init: Method, count: Int, type: String): List<FieldReference> {
    val code = init.implementation!!
    val firstParameter = code.registerCount - count   // p1 (p0 is this)
    return (0 until count).map { n ->
        code.instructions.firstNotNullOfOrNull { ins ->
            val field = ins.getReference<FieldReference>() ?: return@firstNotNullOfOrNull null
            val opcode = ins.opcode
            val store = opcode == Opcode.IPUT || opcode == Opcode.IPUT_OBJECT
            if (store && field.type == type && field.definingClass == init.definingClass &&
                (ins as TwoRegisterInstruction).registerA == firstParameter + n
            ) field else null
        } ?: throw PatchException("Live card: Now playing: ${init.definingClass} doesn't store parameter ${n + 1}")
    }
}

/** YouTube Music: its player allowlist also accepts Maps. p1 = the calling app. */
private fun allowMaps() {
    MediaBrowserAllowlistFingerprint.method.apply {
        addInstructionsAtControlFlowLabel(
            0,
            """
                invoke-static/range { p1 .. p1 }, $SUPPORT_CLASS->allowCaller(Ljava/lang/Object;)Z
                move-result t0
                if-eqz t0, :check
                return t0
            """,
            ExternalLabel("check", getInstruction(0)),
        )
    }
}
