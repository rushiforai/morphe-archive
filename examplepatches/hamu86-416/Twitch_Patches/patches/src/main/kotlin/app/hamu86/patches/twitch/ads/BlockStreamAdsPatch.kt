package app.hamu86.patches.twitch.ads

import app.hamu86.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hamu86/extension/twitch/StreamAdBlocker;"

@Suppress("unused")
val blockStreamAdsPatch = patch(
    name = "Block stream ads",
    description = "Blocks the ads Twitch inserts into live streams, including pre-roll and mid-roll ads. " +
            "Uses the ad free stream of another player type, like the vaft userscript.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TWITCH)

    extendWith("extensions/extension.mpe")

    execute {
        HttpClientFactoryCreateFingerprint.method.apply {
            val returnIndices = implementation!!.instructions
                .withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
                .reversed()

            if (returnIndices.isEmpty()) {
                throw IllegalStateException("HttpClientFactory.create() has no return instruction")
            }

            // Wrap the client the player gets.
            returnIndices.forEach { index ->
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                addInstructions(
                    index,
                    """
                        invoke-static { v$register }, $EXTENSION_CLASS->wrapHttpClient(Lcom/amazonaws/ivs/net/HttpClient;)Lcom/amazonaws/ivs/net/HttpClient;
                        move-result-object v$register
                    """
                )
            }
        }
    }
}
