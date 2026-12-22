package twitchster.patches.twitch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import twitchster.patches.twitch.Constants.ADS
import twitchster.patches.twitch.Constants.TWITCH_CHECKED

private const val BACKEND = "player_backend"

private fun Method.buildsStreamRequest() = implementation?.instructions?.mapNotNull {
    if (it.opcode == Opcode.CONST_STRING) ((it as ReferenceInstruction).reference as StringReference).string else null
}.orEmpty().let { "usher.ttvnw.net" in it && BACKEND in it }

/**
 * The code that builds the player's stream request adds "player_backend", the name of the
 * player, with Uri.Builder.appendQueryParameter(name, value). Before that call the value goes
 * through the extension, which answers "Exo2", what PurpleTV sends with its Exo player.
 */
@Suppress("unused")
val exoBackendPatch = patch(
    name = "Ask for streams as the Exo player",
    description = "The stream request names PurpleTV's Exo player instead of Twitch's own, as PurpleTV does " +
        "with its Exo player setting.",
) {
    compatibleWith(TWITCH_CHECKED)

    dependsOn(applicationHookPatch, recordStreamRequestPatch)

    execute {
        val owners = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.buildsStreamRequest() }) owners += classDef.type
        }
        var hooked = 0
        owners.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.buildsStreamRequest() }.forEach { method ->
                val code = method.implementation!!.instructions.toList()
                code.indices.filter {
                    code[it].opcode == Opcode.CONST_STRING &&
                        ((code[it] as ReferenceInstruction).reference as StringReference).string == BACKEND
                }.reversed().forEach { name ->
                    val nameRegister = (code[name] as OneRegisterInstruction).registerA
                    val call = (name + 1 until minOf(name + 4, code.size)).firstOrNull { at ->
                        val ins = code[at]
                        ins.opcode == Opcode.INVOKE_VIRTUAL &&
                            ((ins as ReferenceInstruction).reference as MethodReference).name == "appendQueryParameter" &&
                            (ins as Instruction35c).registerD == nameRegister
                    } ?: return@forEach
                    val value = (code[call] as Instruction35c).registerE
                    method.addInstructions(
                        call,
                        """
                            invoke-static/range {v$value .. v$value}, $ADS->playerBackend(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$value
                        """,
                    )
                    hooked++
                }
            }
        }
        if (hooked == 0) throw PatchException("The stream request's player name is no longer added where expected")
        enableFeature("enableExoBackend")
    }
}
