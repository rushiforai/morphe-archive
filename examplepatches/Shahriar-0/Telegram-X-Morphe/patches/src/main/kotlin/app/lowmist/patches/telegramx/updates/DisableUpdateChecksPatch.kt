package app.lowmist.patches.telegramx.updates

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/updates/DisableUpdateChecksPatch;"

@Suppress("unused")
val disableUpdateChecksPatch = patch(
    name = "Disable update checks",
    description = "Stops Telegram X from offering updates, which cannot be installed over a patched app."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(settingsPatch)

    execute {
        addSetting(
            key = "lowmist_disable_update_checks",
            title = "Disable update checks",
            summary = "Updates of Telegram X cannot be installed over the patched app. Patch the new version instead."
        )

        NetworkTypeChangedFingerprint.instructionMatches.last().getMethodCalled().addInstructions(
            0,
            """
                invoke-static { }, $EXTENSION_CLASS->disableUpdateChecks()Z
                move-result t0
                if-eqz t0, :original
                return-void
                :original
                nop
            """
        )
    }
}
