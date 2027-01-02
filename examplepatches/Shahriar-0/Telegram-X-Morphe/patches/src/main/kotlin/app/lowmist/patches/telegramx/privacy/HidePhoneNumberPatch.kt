package app.lowmist.patches.telegramx.privacy

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/privacy/HidePhoneNumberPatch;"

@Suppress("unused")
val hidePhoneNumberPatch = patch(
    name = "Hide phone number",
    description = "Adds an option to cover your own phone number in the menu, the settings and your profile."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(settingsPatch)

    execute {
        addSetting(
            key = "lowmist_hide_phone_number",
            title = "Hide my phone number",
            summary = "Covers it in the menu, the settings and your profile on this device. " +
                    "Who can see it on Telegram does not change."
        )

        ShowPhoneNumberSwitchFingerprint.instructionMatches[1].getMethodCalled().addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->isFeatureForced(I)Z
                move-result t0
                if-eqz t0, :original
                return t0
                :original
                nop
            """
        )
    }
}
