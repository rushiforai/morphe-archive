package app.ayufa.patches.twitch.chat

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_FEATURES
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EVENT_DISPATCHER_TS = "Ltv/twitch/android/core/mvp/viewdelegate/EventDispatcher;"

internal object ChatLineItemFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("L", "Z", "L", "Z", "L", EVENT_DISPATCHER_TS, EVENT_DISPATCHER_TS),
    strings = listOf("client-nonce", "gifs"),
)

internal object IrcMessageTagsFingerprint : Fingerprint(
    returnType = "L",
    strings = listOf("tmi-sent-ts", "source-badges"),
)

@Suppress("unused")
val chatTimestampsPatch = bytecodePatch(
    name = "Chat timestamps",
    description = "Displays the send time in front of each live chat message.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        ChatLineItemFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p3 .. p4 }, $TWITCH_FEATURES->showTimestamps(Ljava/lang/Object;Z)Z
                move-result p4
            """,
        )

        IrcMessageTagsFingerprint.method.apply {
            val event = returnType
            val instructions = implementation!!.instructions.toList()
            val create = instructions.indices.singleOrNull { index ->
                instructions[index].opcode == Opcode.INVOKE_DIRECT_RANGE &&
                    ((instructions[index] as ReferenceInstruction).reference as? MethodReference)?.let {
                        it.definingClass == event && it.name == "<init>" && it.parameterTypes.getOrNull(2)?.toString() == "Ljava/lang/Long;"
                    } == true
            } ?: throw PatchException("Twitch: IRC message event send time not found")
            val reg = (instructions[create] as RegisterRangeInstruction).startRegister + 3
            addInstructions(
                create,
                """
                    invoke-static/range { v$reg .. v$reg }, $TWITCH_FEATURES->sentTime(Ljava/lang/Long;)Ljava/lang/Long;
                    move-result-object v$reg
                """,
            )
        }
    }
}
