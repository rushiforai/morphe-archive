package twitchster.patches.twitch

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import twitchster.patches.twitch.Constants.ADS

private fun Method.strings() = implementation?.instructions?.mapNotNull {
    if (it.opcode == Opcode.CONST_STRING) ((it as ReferenceInstruction).reference as StringReference).string else null
}.orEmpty()

/** The code that builds the player's stream playlist address names Twitch's playlist host and a play session. */
private fun Method.buildsStreamAddress() = strings().let { "usher.ttvnw.net" in it && "play_session_id" in it }

/**
 * Records the stream playlist address the app builds for its player, for the diagnostic report
 * and the ad test, which can ask Twitch again with it. Each Uri.Builder.build() result in that
 * code goes to the extension. Used by the Decline ad breaks patch.
 */
internal val recordStreamRequestPatch = patch {
    dependsOn(applicationHookPatch)

    execute {
        val owners = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.buildsStreamAddress() }) owners += classDef.type
        }
        var hooked = 0
        owners.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.buildsStreamAddress() }.forEach { method ->
                val code = method.implementation!!.instructions.toList()
                code.indices.reversed().forEach { at ->
                    val call = code[at]
                    if (call.opcode != Opcode.INVOKE_VIRTUAL) return@forEach
                    val reference = (call as ReferenceInstruction).reference as MethodReference
                    if (reference.definingClass != "Landroid/net/Uri\$Builder;" || reference.name != "build") return@forEach
                    val result = code.getOrNull(at + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } ?: return@forEach
                    val register = (result as OneRegisterInstruction).registerA
                    method.addInstruction(at + 2, "invoke-static/range {v$register .. v$register}, $ADS->recordStream(Landroid/net/Uri;)V")
                    hooked++
                }
            }
        }
        if (hooked == 0) throw PatchException("The stream playlist address is no longer built where expected")
    }
}
