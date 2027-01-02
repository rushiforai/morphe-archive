package app.lowmist.patches.telegramx.suggestions

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.lowmist.patches.telegramx.misc.tdlib.addTdlibInterceptor
import app.lowmist.patches.telegramx.misc.tdlib.tdlibHookPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hideBirthdaySuggestionPatch = patch(
    name = "Hide birthday suggestion",
    description = "Stops Telegram X from asking for a birthday."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(
        settingsPatch,
        tdlibHookPatch
    )

    execute {
        addSetting(
            key = "lowmist_hide_birthday_suggestion",
            title = "Hide birthday suggestion",
            summary = "Telegram X does not ask you to add your birthday"
        )
        addTdlibInterceptor("$EXTENSION_PACKAGE/suggestions/HideBirthdaySuggestionPatch;")
    }
}
