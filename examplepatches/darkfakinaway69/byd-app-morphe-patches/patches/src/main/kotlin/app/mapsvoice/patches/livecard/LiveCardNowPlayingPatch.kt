package app.mapsvoice.patches.livecard

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.settings.addToBydSettings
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

// "Live card: Now playing" (Google Maps Automotive) shows a card with the song playing: its picture, title and artist,
// previous / play-pause / next, a seek bar, and the song's lyrics, scrolling with it.
// - Maps: a starter (NowPlaying, a content provider Android creates when Maps starts) puts the card on Maps' main
//   screen and, while Maps is on screen, follows the music app playing.
// - The players (owner, 2026-12-30): with notification access (MusicAccess, a service added to the manifest; it reads no
//   notification) Android tells Maps which players there are, of any app, patched or not. BYD's Android has no screen for
//   that access, so Maps asks for it through the head unit's own ADB (MusicAccessPrompt, CarAdb).
// - The music apps' patch, "Live card: Now playing support" (in ytmusic-spotify-for-byd-destroyer), is needed for Spotify's
//   lyrics only: it lets Maps connect to the app's player service and puts the lyrics in its session's extras. Patched
//   apps also show without notification access. YouTube Music's lyrics Maps asks YouTube Music's web service for, like
//   its website; a patched one also sends those of Morphe's Third-party lyrics.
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
private const val LISTENER_ACTION = "android.service.notification.NotificationListenerService"
private const val LISTENER_PERMISSION = "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE"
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
    description = "Leave empty: the card follows any music app. To limit it to some apps, type their package names (not " +
        "their names), separated by commas, e.g. com.google.android.apps.youtube.music, com.spotify.music.",
    required = false,
) { it.isNullOrBlank() || musicApps(it).all(PACKAGE_NAME::matches) }

/** The option's package names: split at commas (or spaces), without blanks or repeats. */
private fun musicApps(value: String) = value.split(',', ';', ' ', '\n', '\t').map(String::trim)
    .filter(String::isNotEmpty).distinct()

@Suppress("unused")
val liveCardNowPlayingPatch = patch(
    name = "Live card: Now playing",
    description = "Shows the song playing in any music app, or the car's radio, on the map, with its buttons. Lyrics for YouTube Music; for " +
        "Spotify, also patch Spotify with \"Live card: Now playing support\". Turn it on in BYD Settings, Live cards.",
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
            // Notification access is given to this service. Exported: Android starts it, and only Android may.
            application.appendChild("service") {
                setAttribute("android:name", "$EXTENSION.MusicAccess")
                setAttribute("android:label", "Maps")
                setAttribute("android:exported", "true")
                setAttribute("android:permission", LISTENER_PERMISSION)
                appendChild("intent-filter") {
                    appendChild("action") { setAttribute("android:name", LISTENER_ACTION) }
                }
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
 * the open card: new Bounds(primary, new Rect(MapCentre.mapLeft(l, r), top, MapCentre.mapRight(l, r),
 * MapCentre.mapBottom(top, bottom))) (the bottom: only in portrait, where the cards lie at the bottom), then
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
            iget v1, v0, $top
            iget v2, v0, $bottom
            invoke-static { v1, v2 }, $MAP_CENTRE_CLASS->mapBottom(II)I
            move-result v2
            iget v1, v0, $left
            if-ne v3, v1, :adjust
            iget v1, v0, $right
            if-ne v4, v1, :adjust
            iget v1, v0, $bottom
            if-eq v2, v1, :keep
            :adjust
            iget v1, v0, $top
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
