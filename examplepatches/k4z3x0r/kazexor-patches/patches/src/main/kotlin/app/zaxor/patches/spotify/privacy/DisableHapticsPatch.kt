// patches/src/main/kotlin/app/zaxor/patches/spotify/privacy/DisableHapticsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Live-toggleable app-wide haptic feedback suppressor

package app.zaxor.patches.spotify.privacy

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PRIVACY
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyConstants.RUNTIME_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import java.util.logging.Logger

@Suppress("unused")
val disableHapticsPatch = bytecodePatch(
    name = "Disable haptic feedback",
    description = "Suppresses haptic vibration feedback on taps and gestures across Spotify to reduce distraction and save battery (live toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PRIVACY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.DISABLE_HAPTICS)

        fun Instruction.hapticReplacementOrNull(): String? {
            if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
            val ref = methodRefOrNull() ?: return null
            if (ref.definingClass != "Landroid/view/View;" || ref.name != "performHapticFeedback" || ref.returnType != "Z") {
                return null
            }
            val desc = when (ref.parameterTypes.map(CharSequence::toString)) {
                listOf("I") -> "(Landroid/view/View;I)Z"
                listOf("I", "I") -> "(Landroid/view/View;II)Z"
                else -> return null
            }
            val target = "$RUNTIME_CLASS->performHapticFeedback$desc"
            return when (this) {
                is FiveRegisterInstruction -> {
                    val regs = listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount).joinToString { "v$it" }
                    "invoke-static { $regs }, $target"
                }
                is RegisterRangeInstruction -> {
                    val last = startRegister + registerCount - 1
                    "invoke-static/range { v$startRegister .. v$last }, $target"
                }
                else -> null
            }
        }

        val targetClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.methods.any { m -> m.implementation?.instructions?.any { it.hapticReplacementOrNull() != null } == true }) {
                targetClasses += cls.type
            }
        }
        var count = 0
        for (type in targetClasses) {
            val cls = mutableClassDefBy(type)
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val rep = insns[i].hapticReplacementOrNull() ?: continue
                    m.replaceInstruction(i, rep)
                    count++
                }
            }
        }
        Logger.getLogger("SpotifyDisableHaptics").info("Hooked $count View.performHapticFeedback sites")
    }
}
