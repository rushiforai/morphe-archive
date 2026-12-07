// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/ShuffleFromCarControlsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Route Android Auto & external shuffle commands to Shuffle+
// Derived from farbener/shuffle-plus-spotify (GPL-3.0).

package app.zaxor.patches.spotify.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.SHUFFLE_PLUS_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureCosmosBridgeHooked
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import java.util.logging.Logger

private const val SET_SHUFFLING_CMD = "Lcom/spotify/player/model/command/SetShufflingContextCommand;"
private const val SET_SHUFFLING_VAL = "$SET_SHUFFLING_CMD->value()Z"

@Suppress("unused")
val shuffleFromCarControlsPatch = bytecodePatch(
    name = "Shuffle+ from car & external controls",
    description = "Routes shuffle toggles from Android Auto, Bluetooth head units, and external controls through Shuffle+ (opt-in, live toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch, shufflePlusPatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureCosmosBridgeHooked()
        markSpotifyFeatureApplied(SpotifyFeatureId.SHUFFLE_FROM_CAR_CONTROLS)

        val hits = mutableListOf<Triple<String, Method, Pair<Int, Int>>>()
        classDefForEach { cls ->
            for (method in cls.methods) {
                if (method.parameterTypes.map(CharSequence::toString) != listOf(SET_SHUFFLING_CMD)) continue
                val code = method.implementation?.instructions?.toList() ?: continue
                val refs = code.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
                if (SET_SHUFFLING_VAL !in refs || "SetShufflingContext" !in refs) continue
                val callIdx = code.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == SET_SHUFFLING_VAL }
                val res = code.getOrNull(callIdx + 1)
                if (callIdx >= 0 && res?.opcode == Opcode.MOVE_RESULT) {
                    hits += Triple(cls.type, method, (callIdx + 2) to (res as OneRegisterInstruction).registerA)
                }
            }
        }

        val hit = hits.singleOrNull()
        if (hit != null) {
            val (owner, method, spot) = hit
            val target = mutableClassDefBy(owner).methods.single {
                it.name == method.name && it.parameterTypes == method.parameterTypes
            }
            val (insertIdx, reg) = spot
            target.addInstructions(
                insertIdx,
                """
                    invoke-static/range { v$reg .. v$reg }, $SHUFFLE_PLUS_CLASS->onShuffleCommand(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
            Logger.getLogger("SpotifyCommandShuffle").info("Hooked SetShufflingContext sender in $owner->${method.name}")
        } else {
            Logger.getLogger("SpotifyCommandShuffle").warning("SetShufflingContext sender matched ${hits.size} candidates.")
        }
    }
}
