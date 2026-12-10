// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.localization

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.replaceStringConstant
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * mgk.a(Locale)Ljava/lang/String; (classes5.dex) — по локали возвращает имя
 * файла локализации из assets: «localization_ru.bin», «localization_uk.bin» и т.д.
 * Имя затем передаётся в загрузчик строк, который открывает assets/<filename>.
 *
 * Строчка «localization_uk.bin» встречается в этом методе ровно один раз
 * (const-string v39, ветка украинского языка). Замена её на «localization_ru.bin»
 * делает украинский язык загружать русский словарь. Остальные языки не затронуты.
 */
internal object LocalizationFileFingerprint : Fingerprint(
    definingClass = "Lwik;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/util/Locale;"),
)

/**
 * Украинский язык → русский.
 *
 * Заменяет файл локализации с «localization_uk.bin» на «localization_ru.bin» в
 * методе-загрузчике локализаций wik.a(Locale). При выбранном украинском языке
 * приложение грузит русский словарь, остальные языки остаются без изменений.
 */
@Suppress("unused")
val russianLocalizationPatch = patch(
    name = "11 Ukrainian to Russian language",
    description = "При выбранном украинском языке загружает русский словарь: " +
            "localization_uk.bin заменяется на localization_ru.bin в mgk.a(Locale).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        val method = requireNotNull(LocalizationFileFingerprint.methodOrNull) {
            "Не найден mgk.a(Locale) — загрузчик файлов локализации"
        }
        // В методе ровно одна «localization_uk.bin»; замена меняет только её.
        method.replaceStringConstant("localization_uk.bin", "localization_ru.bin")
    }
}
