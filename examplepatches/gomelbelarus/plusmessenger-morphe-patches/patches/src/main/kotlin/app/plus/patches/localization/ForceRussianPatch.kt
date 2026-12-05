// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.localization

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * mgk.a(Locale)Ljava/lang/String; (classes2.dex) — по локали возвращает имя файла
 * локализации: «localization_ru.bin», «localization_uk.bin», «localization_be.bin» и т.д.
 * Имя затем передается в ai7.c(Context, filename, ...), который открывает assets/<filename>
 * и загружает строки. Единственный вызовщик — LocaleController (uh7).
 *
 * Строки «localization_uk.bin» (1 раз, :sswitch_8d) и «localization_be.bin» (2 раза,
 * :pswitch_31b и :pswitch_351) встречаются только в этом методе.
 */
internal object LocalizationFileFingerprint : Fingerprint(
    definingClass = "Lmgk;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/util/Locale;"),
    strings = listOf("localization_ru.bin", "localization_uk.bin", "localization_be.bin"),
)

/**
 * Принудительный русский язык — только для украинского, белорусского и русского.
 *
 * Заменяет имена файлов локализации на «localization_ru.bin» **только** для языков
 * украинский (uk) и белорусский (be): ветки этих языков в mgk.a становятся русскими.
 * Все остальные языки (английский, и т.д.) остаются без изменений — загружают свои
 * оригинальные localization_<tag>.bin. Русский (ru) и так уже возвращает ru.
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val forceRussianPatch = patch(
    name = "Force Russian language",
    description = "Принудительно использует русский язык только при выбранном украинском, белорусском или русском языке: заменяет localization_uk.bin и localization_be.bin на localization_ru.bin, остальные языки оставляют без изменений. Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // Валидация: метод-загрузчик локализации должен существовать (бросает, если нет).
        LocalizationFileFingerprint.method

        // Заменяем uk и be на ru. Эти строки встречаются только в mgk.a:
        // 1 × localization_uk.bin + 2 × localization_be.bin = 3 замены.
        val replaced = replaceStrings(
            string("localization_uk.bin") to "localization_ru.bin",
            string("localization_be.bin") to "localization_ru.bin",
        )
        if (replaced != 3) {
            throw PatchException("Ожидалось 3 замены локализаций (uk + 2 be), получено: $replaced")
        }
    }
}
