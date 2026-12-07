// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/ShufflePlusPatch.kt
// Kotlin / Morphe Patcher 2.7 / Fisher-Yates SecureRandom Shuffle+ with Recently-Played Cooldown
// Derived from spicetify/morphe-patches & farbener/shuffle-plus-spotify (GPL-3.0).

package app.zaxor.patches.spotify.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.SHUFFLE_PLUS_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.applySpotifyDefault
import app.zaxor.patches.spotify.shared.ensureCosmosBridgeHooked
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.value.IntEncodedValue
import java.util.logging.Logger

private val CONTEXT_ONLY = listOf("Landroid/content/Context;")
private const val GET_STRING = "Landroid/content/res/Resources;->getString(I)Ljava/lang/String;"

private val CORE_ESPERANTO_FIELDS = mapOf(
    "Lcom/spotify/player/esperanto/proto/EsContextPlayerState\$ContextPlayerState;" to mapOf("CONTEXT_URI" to 2, "TRACK" to 7),
    "Lcom/spotify/player/esperanto/proto/EsProvidedTrack\$ProvidedTrack;" to mapOf("CONTEXT_TRACK" to 1),
    "Lcom/spotify/player/esperanto/proto/EsContextTrack\$ContextTrack;" to mapOf("URI" to 1, "UID" to 2, "METADATA" to 3),
    "Lspotify/playlist/esperanto/proto/PlaylistGetRequest;" to mapOf("URI" to 1, "QUERY" to 2, "POLICY" to 3),
    "Lspotify/playlist/esperanto/proto/PlaylistGetResponse;" to mapOf("STATUS" to 1, "DATA" to 2),
)

@Suppress("unused")
val shufflePlusPatch = bytecodePatch(
    name = "Shuffle+ (True random shuffle)",
    description = "Long-press (or optionally tap) Now Playing's shuffle button to play the current playlist, album, or Liked Songs in cryptographic Fisher-Yates order with recently-played cooldown.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val tapShuffles by booleanOption(
        key = "tapShuffles",
        default = false,
        title = "Tap shuffles by default",
        description = "Single tap on Now Playing's shuffle button runs Shuffle+ as well (toggleable live in Spotify X0R).",
    )

    val recentHours by intOption(
        key = "recentHours",
        default = 24,
        title = "Played-song cooldown window (hours)",
        description = "Songs played within the last N hours move to the end of the shuffle (0–168, adjustable live).",
    )

    execute {
        ensureCosmosBridgeHooked()
        markSpotifyFeatureApplied(SpotifyFeatureId.SHUFFLE_PLUS)
        applySpotifyDefault("sp_shuffle_tap", (tapShuffles == true).toString())
        applySpotifyDefault("sp_shuffle_cooldown_hours", (recentHours ?: 24).coerceIn(0, 168).toString())

        // Verify Esperanto protobuf field numbers still match this Spotify build
        val mismatches = CORE_ESPERANTO_FIELDS.flatMap { (type, fields) ->
            val def = classDefByOrNull(type)
            fields.mapNotNull { (name, expected) ->
                val actual = (def?.staticFields?.firstOrNull { it.name == "${name}_FIELD_NUMBER" }
                    ?.initialValue as? IntEncodedValue)?.value
                if (actual == expected) null else "$type#$name expected $expected got $actual"
            }
        }
        if (mismatches.isNotEmpty()) {
            throw PatchException("Spotify Esperanto protocol mismatch: $mismatches")
        }

        // Structural discovery of Now Playing shuffle button (zero hardcoded Lp/*)
        val candidates = mutableListOf<Pair<String, Int>>()
        classDefForEach { cls ->
            for (method in cls.methods) {
                if (method.name != "<init>" || method.parameterTypes != CONTEXT_ONLY) continue
                val code = method.implementation?.instructions?.toList() ?: continue
                val refs = code.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
                val store = code.getOrNull(code.size - 2)
                if (refs.any { it.startsWith("Landroidx/appcompat/widget/AppCompatImageButton;-><init>") } &&
                    refs.count { it == GET_STRING } == 4 &&
                    store?.opcode == Opcode.IPUT_OBJECT &&
                    code.last().opcode == Opcode.RETURN_VOID
                ) {
                    candidates += cls.type to (store as TwoRegisterInstruction).registerA
                }
            }
        }

        val match = candidates.singleOrNull()
        if (match != null) {
            val (btnType, reg) = match
            val ctor = mutableClassDefBy(btnType).methods.single { it.name == "<init>" && it.parameterTypes == CONTEXT_ONLY }
            val end = ctor.implementation!!.instructions.count() - 1
            ctor.addInstructions(
                end,
                "invoke-static/range { v$reg .. v$reg }, $SHUFFLE_PLUS_CLASS->onShuffleButton(Landroid/view/View;)V",
            )
            Logger.getLogger("SpotifyShufflePlus").info("Hooked Now Playing shuffle button on $btnType")
        } else {
            Logger.getLogger("SpotifyShufflePlus").warning(
                "Now Playing shuffle button shape matched ${candidates.size} classes; Shuffle+ remains accessible via Spotify X0R Hub.",
            )
        }
    }
}
