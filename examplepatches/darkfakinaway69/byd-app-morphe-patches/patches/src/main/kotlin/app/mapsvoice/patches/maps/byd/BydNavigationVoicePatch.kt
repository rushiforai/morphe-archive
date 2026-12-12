package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.settings.addToBydSettings
import app.mapsvoice.patches.maps.mapsMethodsWhere
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.registerList
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import java.util.logging.Logger

// BYD navigation voice volume. Based on fangkampanat's "BYD navigation volume"
// (github.com/fangkampanat/google-maps-automotive-patches, GPL-3.0); thanks to him for finding BYD's stream 14.
//
// Maps plays its voice and alert sounds with MediaPlayer ("MediaAlert"). Every MediaPlayer.setAudioStreamType and
// setAudioAttributes call in Maps' code, wherever it is (no fingerprints of today's Maps), goes to BydNavigationVoice,
// which gives the player BYD's navigation stream when the head unit has it.

private const val VOICE = "Lapp/mapsvoice/extension/maps/byd/BydNavigationVoice;"
private const val MEDIA_PLAYER = "Landroid/media/MediaPlayer;"
private val hooks = mapOf(
    "setAudioStreamType" to "I",
    "setAudioAttributes" to "Landroid/media/AudioAttributes;",
)

private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.BydNavigationVoicePatch")

@Suppress("unused")
val bydNavigationVoicePatch = patch(
    name = "BYD navigation voice volume",
    description = "Maps speaks directions on the BYD head unit's navigation volume instead of the media volume, so " +
        "turning the music down no longer makes Maps quiet. Other head units keep Maps' own volume. Based on " +
        "fangkampanat's BYD navigation volume.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")

    execute {
        addToBydSettings(VOICE)
        fun isHook(i: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Boolean {
            if (i.opcode != Opcode.INVOKE_VIRTUAL && i.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
            val ref = i.methodRef() ?: return false
            return ref.definingClass == MEDIA_PLAYER && ref.returnType == "V" &&
                hooks[ref.name]?.let { listOf(it) == ref.parameterTypes.map(CharSequence::toString) } == true
        }
        val found = mapsMethodsWhere(::isHook)
        var count = 0
        val kinds = mutableSetOf<String>()
        found.forEach { (classDef, method) ->
            val m = mutable(classDef, method)
            m.implementation!!.instructions.toList().forEachIndexed { index, i ->
                if (!isHook(i)) return@forEachIndexed
                val ref = i.methodRef()!!
                val target = "$VOICE->${ref.name}($MEDIA_PLAYER${hooks.getValue(ref.name)})V"
                val r = i.registerList()
                m.replaceInstruction(
                    index,
                    if (i is RegisterRangeInstruction) {
                        "invoke-static/range { v${r[0]} .. v${r[1]} }, $target"
                    } else {
                        "invoke-static { v${r[0]}, v${r[1]} }, $target"
                    },
                )
                kinds += ref.name
                count++
            }
        }
        // Maps sets both: the stream for its sound files and resources, the attributes for its player.
        if (kinds != hooks.keys) throw PatchException("Maps' voice player not found (found ${kinds.ifEmpty { "nothing" }})")
        logger.info("BYD navigation voice volume: $count MediaPlayer calls in ${found.size} methods")
    }
}
