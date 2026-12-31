package app.ayufa.patches.twitch.chat

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_SEVEN_TV
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal object ChatMessageBodyFingerprint : Fingerprint(
    classFingerprint = ChatLineFormatterFingerprint,
    returnType = "Landroid/text/SpannedString;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "L",
        "Ljava/util/List;",
        "L",
        "Z",
        "L",
        "L",
        "L",
        "L",
        "Z",
    ),
    strings = listOf("https://images-na.curseapp.net/"),
)

@Suppress("unused")
val sevenTvEmotesPatch = bytecodePatch(
    name = "7TV emotes",
    description = "Replaces 7TV global and channel emote names in live chat messages with inline emote images.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        val method = ChatMessageBodyFingerprint.method
        val returns = method.implementation!!.instructions.toList()
            .indices
            .filter { method.implementation!!.instructions.elementAt(it).opcode == Opcode.RETURN_OBJECT }
            .sortedDescending()
        for (index in returns) {
            val instruction = method.implementation!!.instructions.elementAt(index)
            val reg = (instruction as OneRegisterInstruction).registerA
            method.addInstructions(
                index,
                """
                    invoke-static {v$reg}, $TWITCH_SEVEN_TV->apply(Ljava/lang/Object;)Landroid/text/SpannedString;
                    move-result-object v$reg
                """,
            )
        }
    }
}
