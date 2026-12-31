package app.spotifybyd.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import java.util.logging.Logger

// Live card: Now playing support, for Spotify and YouTube Music: lets google-maps-automotive-for-byd-destroyer's
// "Live card: Now playing" (in Maps) connect to the app's player and show its song, buttons and lyrics.
// Since Maps' 1.5.3-dev.4 the card sees every player by itself (Android's notification access) and finds YouTube Music's
// lyrics itself, so this is needed for Spotify's lyrics only. It also still serves an older Maps, and a head unit that
// doesn't give Maps that access.
// - YouTube Music: its player allowlist also accepts Maps, and the lyrics of Morphe's Third-party lyrics go into its
//   media session's extras (youTubeMusicAllowsMaps in YouTubeMusic.kt; the extension's YouTubeMusicSupport).
// - Spotify's player (SpotifyMediaBrowserService) answers only apps on its list, by package and certificate, each with
//   the setup Spotify keeps for it. Spotify's list has no Google Maps, so a patched Maps (checked by the calling
//   app's user id) connects as Waze, a navigation app on it (SpotifyPlayerAccess.kt; the extension's SpotifySupport).
// - Spotify's own lyrics go into its media session's extras, where Maps reads them (spotifyLyrics below).

private const val SUPPORT_CLASS = "Lapp/spotifybyd/extension/livecard/SpotifySupport;"
private const val LYRICS_CLASS = "Lapp/spotifybyd/extension/livecard/SpotifyLyrics;"
private val logger = Logger.getLogger("app.spotifybyd.patches.LiveCardNowPlayingSupportPatch")

@Suppress("unused")
val liveCardNowPlayingSupportPatch = patch(
    name = "Live card: Now playing support",
    description = "Spotify: its lyrics on the \"Live card: Now playing\" of Google Maps Automotive " +
        "(google-maps-automotive-for-byd-destroyer). YouTube Music: optional, for the lyrics of Morphe's Third-party lyrics. " +
        "Also shows the song in a Maps that can't see other apps' players. Nothing else changes in the music app.",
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
        // Spotify serves no Google Maps: Maps connects as Waze, a navigation app on its list.
        mutableClassDefBy(SUPPORT_CLASS).methods.single { it.name == "connectAs" }
            .addInstructions(0, "const-string v0, \"com.waze\"\nreturn-object v0")
        spotifyLyrics()
        // The patched Maps under its default and automotive names (Google's own name is listed already).
        spotifySees("app.morphe.android.apps.maps", "app.morphe.android.apps.maps.automotive")
        logger.info("Live card: Now playing support: Spotify lets Maps connect as Waze")
    }
}

/**
 * Spotify's own lyrics for the card (SpotifyLyrics, which runs in Spotify).
 * - Spotify's lyrics service: the Retrofit interface with a call to "color-lyrics/v3/track/{trackId}"
 *   (Spotify 8.9: v2).
 * - Where Spotify makes it: a static method (service maker) taking Spotify's Retrofit and returning the service, called
 *   with the Retrofit from a method of Spotify's app component (its dependency graph). SpotifyLyrics.component keeps
 *   the component when it's made (at Spotify's start), and SpotifyLyrics.createService does the same two calls.
 *   Spotify 8.9 makes it inside a method of the component, which returns the object that uses it: createService takes
 *   it from there.
 * - Spotify's media session: every MediaSession.setMetadata and setExtras call goes through SpotifyLyrics (it reads the
 *   song, and keeps the lyrics in the extras when Spotify sets its own).
 */
internal fun spotifyLyrics() {
    val lyrics = LYRICS_CLASS
    // Idempotent: shared by "Live card: Now playing support" and "Music widgets".
    val createServiceMethod = mutableClassDefBy(lyrics).methods.single { it.name == "createService" }
    if ((createServiceMethod.implementation?.instructions?.count() ?: 0) > 2) return
    val session = "Landroid/media/session/MediaSession;"
    val endpoints = listOf("color-lyrics/v3/track/{trackId}", "color-lyrics/v2/track/{trackId}")   // 9.2, 8.9

    val services = mutableMapOf<String, String>()
    classDefForEach { c ->
        if (!AccessFlags.INTERFACE.isSet(c.accessFlags)) return@classDefForEach
        for (m in c.methods) for (a in m.annotations) for (e in a.elements) {
            val value = (e.value as? StringEncodedValue)?.value
            if (value in endpoints) services.putIfAbsent(value!!, c.type)
        }
    }
    val service = endpoints.firstNotNullOfOrNull { services[it] }
        ?: throw PatchException("Live card: no Spotify lyrics service (${endpoints.joinToString()})")

    // One pass over Spotify's code: media session calls, and calls of the service maker.
    val sessionCalls = mutableListOf<ClassDef>()
    var maker: MethodReference? = null
    var provider: MethodReference? = null
    val users = mutableListOf<MethodReference>()   // 8.9: the component's own methods that make the service in place
    classDefForEach { c ->
        if (c.type.startsWith("Lapp/spotifybyd/") || c.type.startsWith("Lapp/mapsvoice/") ||
            c.type.startsWith("Lapp/morphe/")
        ) return@classDefForEach
        var callsSession = false
        for (m in c.methods) {
            val code = m.implementation?.instructions?.toList() ?: continue
            code.forEachIndexed { i, ins ->
                if (ins.opcode == Opcode.CONST_CLASS && !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.isEmpty() && m.returnType.startsWith("L") &&
                    ((ins as ReferenceInstruction).reference as TypeReference).type == service
                ) users += m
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
    // How to get the service from Spotify's app component, and that component's class.
    val component: String
    val createService: String
    val found: String
    val serviceMaker = maker
    if (serviceMaker != null) {   // 9.2: the component's Retrofit, then the service maker
        val retrofitProvider = provider!!
        component = retrofitProvider.definingClass
        found = "made by $serviceMaker from $retrofitProvider"
        createService = """
            invoke-virtual { p0 }, $retrofitProvider
            move-result-object p0
            check-cast p0, ${serviceMaker.parameterTypes[0]}
            invoke-static { p0 }, $serviceMaker
            move-result-object p0
            return-object p0
        """
    } else {   // 8.9: the component makes the object that uses the service, which keeps it in a public field
        // Another class also makes the service, as a plain Object. Which one comes first differs between the builds of
        // the same Spotify version (APK and APKM).
        val (user, field) = users.firstNotNullOfOrNull { user ->
            classDefByOrNull(user.returnType)?.instanceFields
                ?.singleOrNull { it.type == service && AccessFlags.PUBLIC.isSet(it.accessFlags) }?.let { user to it }
        } ?: throw PatchException("Live card: no maker of Spotify's lyrics service")
        component = user.definingClass
        found = "from $user"
        createService = """
            invoke-virtual { p0 }, $user
            move-result-object p0
            iget-object p0, p0, $field
            return-object p0
        """
    }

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

    // Spotify's app component, at the end of its constructors.
    val constructors = mutableClassDefBy(component).methods.filter { it.name == "<init>" && it.implementation != null }
    if (constructors.isEmpty()) throw PatchException("Live card: Spotify's component $component has no constructor")
    for (init in constructors) {
        init.instructions.toList().withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }.sortedDescending()
            .forEach { i -> init.addInstruction(i, "invoke-static/range { p0 .. p0 }, $lyrics->component(Ljava/lang/Object;)V") }
    }

    createServiceMethod.addInstructions(0, "check-cast p0, $component\n" + createService.trimIndent())
    logger.info(
        "Live card: Now playing support: Spotify lyrics ($service, $found), " +
            "$replaced media session calls",
    )
}
