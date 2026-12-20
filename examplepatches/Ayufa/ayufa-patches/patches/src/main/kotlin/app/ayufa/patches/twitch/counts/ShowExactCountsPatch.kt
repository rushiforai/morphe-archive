package app.ayufa.patches.twitch.counts

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_FEATURES
import app.ayufa.util.parameterRegister
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.smali.ExternalLabel

internal object CompactCountFingerprint : Fingerprint(
    definingClass = "Ltv/twitch/android/util/NumberFormatUtil;",
    returnType = "Ljava/lang/String;",
    parameters = listOf("J", "Z"),
    strings = listOf("%.1f Tsd."),
)

@Suppress("unused")
val showExactCountsPatch = bytecodePatch(
    name = "Show exact counts",
    description = "Displays full viewer and follower counts (e.g. 24,213) instead of abbreviated numbers (e.g. 24.2K).",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        CompactCountFingerprint.method.apply {
            val countLow = parameterRegister(0)
            val countHigh = countLow + 1
            val reg = getFreeRegisterProvider(0, 1, countLow, countHigh).getFreeRegister()
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $TWITCH_FEATURES->exactCountsEnabled()Z
                    move-result v$reg
                    if-eqz v$reg, :ayufa_exact_off
                    invoke-static/range { v$countLow .. v$countHigh }, $TWITCH_FEATURES->exactCount(J)Ljava/lang/String;
                    move-result-object v$reg
                    return-object v$reg
                """,
                ExternalLabel("ayufa_exact_off", getInstruction(0)),
            )
        }
    }
}
