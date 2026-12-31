package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.maps.arguments
import app.mapsvoice.patches.maps.key
import app.mapsvoice.patches.maps.mapsMethodsWhere
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.settings.addToBydSettings
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import java.util.logging.Logger

// BYD navigation voice volume. Maps plays its voice and alert sounds with Android's MediaPlayer. It gets the extension's own
// kind of MediaPlayer instead, wherever it makes one: that uses the car's navigation volume when the head unit has one.

private const val VOICE = "Lapp/mapsvoice/extension/maps/byd/BydNavigationVoice;"
private const val PLAYER = "Landroid/media/MediaPlayer;"
private const val BYD_PLAYER = "Lapp/mapsvoice/extension/maps/byd/BydVoicePlayer;"

private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.BydNavigationVoicePatch")

@Suppress("unused")
val bydNavigationVoicePatch = patch(
    name = "BYD navigation voice volume",
    description = "Directions use the BYD head unit's navigation volume, so turning the music " +
        "down no longer makes Maps quiet. Media volume instead: Settings → BYD Settings → Voice. Other head units keep Maps' own volume.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")

    execute {
        addToBydSettings(VOICE)
        fun Instruction.makesPlayer() = opcode == Opcode.NEW_INSTANCE && (this as ReferenceInstruction).reference.toString() == PLAYER
        val players = mapsMethodsWhere { it.makesPlayer() }
        if (players.isEmpty()) throw PatchException("Maps' voice player not found")
        players.forEach { (owner, method) ->
            val changed = mutable(owner, method)
            method.implementation!!.instructions.forEachIndexed { at, step ->
                if (step.makesPlayer()) {
                    changed.replaceInstruction(at, "new-instance v${(step as OneRegisterInstruction).registerA}, $BYD_PLAYER")
                } else if (step.methodRef()?.key() == "$PLAYER-><init>()V") {
                    changed.replaceInstruction(at, "invoke-direct { v${step.arguments.single()} }, $BYD_PLAYER-><init>()V")
                }
            }
        }
        logger.info("BYD navigation voice volume: players in ${players.joinToString { "${it.second}" }}")
    }
}
