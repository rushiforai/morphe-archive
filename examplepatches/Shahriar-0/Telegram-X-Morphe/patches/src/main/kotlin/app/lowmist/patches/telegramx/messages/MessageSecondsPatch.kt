package app.lowmist.patches.telegramx.messages

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val messageSecondsPatch = patch(
    name = "Message times with seconds",
    description = "Adds an option to show the seconds in the time of messages."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(settingsPatch)

    execute {
        addSetting(
            key = "lowmist_message_seconds",
            title = "Show seconds",
            summary = "The time of a message has seconds, such as 9:41:27"
        )

        CreateMessageTimeFingerprint.let {
            val formatTime = it.instructionMatches.last().methodReference

            FormatOriginalTimeExtensionFingerprint.method.addInstructions(
                0,
                """
                    invoke-static { p0, p1, p2 }, $formatTime
                    move-result-object t0
                    return-object t0
                """
            )

            // Also for scheduled and forwarded messages.
            it.method.apply {
                instructions.withIndex().filter { (_, instruction) ->
                    instruction.getReference<MethodReference>() == formatTime
                }.forEach { (index, instruction) ->
                    val registers = instruction.registersUsed.joinToString { register -> "v$register" }
                    replaceInstruction(
                        index,
                        "invoke-static { $registers }, $MESSAGE_SECONDS_EXTENSION_CLASS->" +
                                "formatTime(JLjava/util/concurrent/TimeUnit;)Ljava/lang/String;"
                    )
                }
            }
        }
    }
}
