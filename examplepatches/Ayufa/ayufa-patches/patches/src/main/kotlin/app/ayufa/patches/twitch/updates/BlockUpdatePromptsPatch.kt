package app.ayufa.patches.twitch.updates

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_FEATURES
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.smali.ExternalLabel

private const val FORCED_UPDATE = "Ltv/twitch/android/feature/forced/updates/pub/ForcedUpdateResponseModel;"

internal object UpdateAllowedFingerprint : Fingerprint(
    definingClass = FORCED_UPDATE,
    name = "isVersionCodeAllowed",
    returnType = "Z",
    parameters = listOf("I"),
)

internal object UpdateRequiredFingerprint : Fingerprint(
    definingClass = FORCED_UPDATE,
    name = "shouldPromptForUpgrade",
    returnType = "Z",
    parameters = listOf("I"),
)

@Suppress("unused")
val blockUpdatePromptsPatch = bytecodePatch(
    name = "Block update prompts",
    description = "Hides optional and forced in-app update dialogs.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        listOf(UpdateAllowedFingerprint, UpdateRequiredFingerprint).forEach { fp ->
            fp.method.apply {
                val reg = getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $TWITCH_FEATURES->blockUpdates()Z
                        move-result v$reg
                        if-eqz v$reg, :ayufa_updates_off
                        const/4 v$reg, 0x0
                        return v$reg
                    """,
                    ExternalLabel("ayufa_updates_off", getInstruction(0)),
                )
            }
        }
    }
}
