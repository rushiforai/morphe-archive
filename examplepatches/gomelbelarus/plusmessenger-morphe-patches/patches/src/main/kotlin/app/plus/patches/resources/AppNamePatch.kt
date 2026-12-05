// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.resources

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS

private const val APP_NAME = "Telegram"

@Suppress("unused")
val appNamePatch = patch(
    name = "App name Telegram",
    description = "Меняет имя приложения с «Plus» / «Plus Messenger» на «Telegram». Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // ShortAppName — подпись под иконкой (android:label приложения),
        // AppName — имя в самом приложении и у LaunchActivity.
        resourceXml("res/values/strings.xml").use { strings ->
            strings.resource("AppName").text = APP_NAME
            strings.resource("ShortAppName").text = APP_NAME
        }
    }
}
