// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Plus Messenger. Патчи писались по smali версии из присланного архива
     * (в инструкции AntiDelete она указана как v10.5). Все цели ищутся
     * фингерпринтами, а не по обфусцированным именам, поэтому version = null.
     */
    val COMPATIBILITY_PLUS = Compatibility(
        name = "Plus Messenger",
        packageName = "org.telegram.plus",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2AA3E6,
        targets = listOf(
        // Проверено на plus 13.5.0.0 (build 22908, versionName "13.5.0.0").
        // Задаём только проверенную версию — Морфе Менеджер будет корректно
        // сравнивать версию установленного приложения с 13.5.0.0 и предупредит,
        // если она не совпадает. Добавление AppTarget(version = null)
        // (catch-all «любая версия») отключало проверку, поэтому его убрали.
        // isExperimental оставлен в false: версия 13.5.0.0 полностью проверена,
        // а экспериментальные цели Менеджер скрывает и считает несовместимыми
        // без включенного режима экспериментальных версий.
        AppTarget(version = "13.5.0.0")
        )
    )

    /** Класс-помощник анти-удаления (ШАГ 1 инструкции). */
    const val ANTI_DELETE_HELPER = "Lorg/telegram/messenger/AntiDeleteHelper;"

    /** Класс-помощник для снятия FLAG_SECURE. */
    const val SECURE_HELPER = "Lapp/plus/extension/SecureHelper;"

    /** Пакет вспомогательных классов, которые не нужно патчить самих по себе. */
    const val HELPERS_PACKAGE = "Lapp/plus/extension/"
}
