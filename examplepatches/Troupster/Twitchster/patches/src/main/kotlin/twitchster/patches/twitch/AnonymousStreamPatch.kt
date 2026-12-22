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

private fun Method.buildsStreamAddress() = implementation?.instructions?.mapNotNull {
    if (it.opcode == Opcode.CONST_STRING) ((it as ReferenceInstruction).reference as StringReference).string else null
}.orEmpty().let { "usher.ttvnw.net" in it && "play_session_id" in it }

/**
 * The code that builds the player's stream playlist address adds the stream token as
 * appendQueryParameter("token", value), then its signature as ("sig", value). Before each call
 * the value goes through the extension, which swaps in a signed-out viewer's token and its
 * signature while the setting is on.
 */
@Suppress("unused")
val anonymousStreamPatch = patch(
    name = "Watch streams signed out",
    description = "Asks Twitch for the stream itself without your login, as PurpleTV's old app does. " +
        "Chat, follows and the rest of the app stay signed in.",
) {
    compatibleWith(TWITCH_CHECKED)

    dependsOn(applicationHookPatch, recordStreamRequestPatch)

    execute {
        val owners = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.buildsStreamAddress() }) owners += classDef.type
        }
        val hooked = mutableMapOf("token" to 0, "sig" to 0)
        owners.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.buildsStreamAddress() }.forEach { method ->
                val code = method.implementation!!.instructions.toList()
                // From the end, so earlier indices stay valid.
                code.indices.reversed().forEach { at ->
                    val ins = code[at]
                    if (ins.opcode != Opcode.CONST_STRING) return@forEach
                    val name = ((ins as ReferenceInstruction).reference as StringReference).string
                    val hook = when (name) {
                        "token" -> "streamToken"
                        "sig" -> "streamSignature"
                        else -> return@forEach
                    }
                    val nameRegister = (ins as OneRegisterInstruction).registerA
                    val call = (at + 1 until minOf(at + 4, code.size)).firstOrNull { c ->
                        val candidate = code[c]
                        candidate.opcode == Opcode.INVOKE_VIRTUAL &&
                            ((candidate as ReferenceInstruction).reference as MethodReference).name == "appendQueryParameter" &&
                            (candidate as Instruction35c).registerD == nameRegister
                    } ?: return@forEach
                    val value = (code[call] as Instruction35c).registerE
                    method.addInstructions(
                        call,
                        """
                            invoke-static/range {v$value .. v$value}, $ADS->$hook(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$value
                        """,
                    )
                    hooked[name] = hooked[name]!! + 1
                }
            }
        }
        if (hooked["token"] == 0 || hooked["sig"] == 0) {
            throw PatchException("The stream token is no longer added where expected ($hooked)")
        }
        enableFeature("enableAnonymousStream")
    }
}
