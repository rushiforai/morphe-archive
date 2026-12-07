// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.resources

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS

/**
 * Имя приложения: Plus / Plus Messenger → Telegram.
 *
 * Перезаписывает строковые ресурсы AppName (имя в приложении и LaunchActivity)
 * и ShortAppName (подпись под иконкой, android:label) на «Telegram». Добавленный
 * values/strings.xml перекрывает значения из бинарного resources.arsc, другие
 * строки APK остаются нетронутыми.
 */
private const val APP_NAME = "Telegram"

@Suppress("unused")
val appNamePatch = patch(
    name = "05 App name Telegram",
    description = "Меняет имя приложения с «Plus» / «Plus Messenger» на «Telegram»: " +
            "AppName и ShortAppName из res/values/strings.xml.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // Запись values/strings.xml перекрывает одноимённые строки APK, не удаляя остальные.
        resourceFile("res/values/strings.xml", copy = false).apply {
            parentFile?.mkdirs()
            writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <resources>
                    <string name="AppName">$APP_NAME</string>
                    <string name="ShortAppName">$APP_NAME</string>
                </resources>
                """.trimIndent()
            )
        }
    }
}
