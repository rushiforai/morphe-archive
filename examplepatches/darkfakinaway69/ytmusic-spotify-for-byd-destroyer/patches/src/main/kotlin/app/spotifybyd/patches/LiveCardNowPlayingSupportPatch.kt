package app.spotifybyd.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import java.util.logging.Logger

// Live card: Now playing support, for Spotify and YouTube Music: lets google-maps-automotive-for-byd-destroyer's
// "Live card: Now playing" (in Maps) connect to the app's player and show its song, buttons and lyrics.
// - YouTube Music: its player allowlist also accepts Maps, and the lyrics of Morphe's Third-party lyrics go into its
//   media session's extras (youTubeMusicAllowsMaps in YouTubeMusic.kt; the extension's YouTubeMusicSupport).
// - Spotify's player (SpotifyMediaBrowserService) answers only apps on its list, by package and certificate, each with
//   the setup Spotify keeps for it. Spotify 9.2's list has no Google Maps, so a patched Maps (checked by the calling
//   app's user id) connects as Waze, a navigation app on it (SpotifyPlayerAccess.kt; the extension's SpotifySupport).
// - Spotify's own lyrics go into its media session's extras, where Maps reads them (spotifyLyrics below).

private const val SUPPORT_CLASS = "Lapp/spotifybyd/extension/livecard/SpotifySupport;"
private const val LYRICS_CLASS = "Lapp/spotifybyd/extension/livecard/SpotifyLyrics;"
private val logger = Logger.getLogger("app.spotifybyd.patches.LiveCardNowPlayingSupportPatch")

@Suppress("unused")
val liveCardNowPlayingSupportPatch = patch(
    name = "Live card: Now playing support",
    description = "Lets Google Maps Automotive show the song and lyrics of Spotify or YouTube Music on its " +
        "\"Live card: Now playing\" (google-maps-automotive-for-byd-destroyer). Nothing else changes in the music app.",
) {
    compatibleWith(COMPATIBILITY_SPOTIFY, COMPATIBILITY_YOUTUBE_MUSIC)
    extendWith(EXTENSION)

    execute {
        if (!isSpotify) {
            youTubeMusicAllowsMaps()
            logger.info("Live card: Now playing support: YouTube Music lets Maps connect")
            return@execute
        }
        allowSpotifyCaller(OnGetRootFingerprint.method, SUPPORT_CLASS, "Live card: Now playing support")
        renameSpotifyCommandCaller("Live card: Now playing support")
        // Spotify 9.2 serves no Google Maps: Maps connects as Waze, a navigation app on its list.
        mutableClassDefBy(SUPPORT_CLASS).methods.single { it.name == "connectAs" }
            .addInstructions(0, "const-string v0, \"com.waze\"\nreturn-object v0")
        spotifyLyrics()
        // The patched Maps under its default and automotive names (Google's own name is listed already).
        spotifySees("app.morphe.android.apps.maps", "app.morphe.android.apps.maps.automotive")
        logger.info("Live card: Now playing support: Spotify lets Maps connect as Waze")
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
internal fun spotifyLyrics() {
    val lyrics = LYRICS_CLASS
    // Idempotent: shared by "Live card: Now playing support" and "Music widgets".
    val createServiceMethod = mutableClassDefBy(lyrics).methods.single { it.name == "createService" }
    if ((createServiceMethod.implementation?.instructions?.count() ?: 0) > 2) return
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
        if (c.type.startsWith("Lapp/spotifybyd/") || c.type.startsWith("Lapp/mapsvoice/") ||
            c.type.startsWith("Lapp/morphe/")
        ) return@classDefForEach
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
    logger.info(
        "Live card: Now playing support: Spotify lyrics ($service, made by $serviceMaker from $retrofitProvider), " +
            "$replaced media session calls",
    )
}
