// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.branding

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.indicesOfString
import app.plus.patches.shared.replaceStringConstant
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PLUS_CHANNEL_LINK = "https://t.me/plusmsgr"
private const val PLUS_SUPPORT_GROUP_LINK = "https://t.me/+uufT4kle-OU0ZTJk"
private const val NEW_SUPPORT_LINK = "https://t.me/DroidModded"
private const val THEMES_PACKAGE = "es.rafalense.telegram.themes"
private const val THEMES_PLAY_LINK = "https://play.google.com/store/apps/details?id=$THEMES_PACKAGE"

/** PlusConfig (j0a.q()Ljava/lang/String;) — суффикс канала Plus из строки ChannelLink. */
internal object PlusChannelSuffixFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("ChannelLink", PLUS_CHANNEL_LINK),
)

/** org.telegram.messenger.a.c()Ljava/lang/String; — ссылка на группу поддержки Plus. */
internal object SupportLinkFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    strings = listOf(PLUS_SUPPORT_GROUP_LINK),
)

/** op2.onClick(View) — клик по «домашней» рекламе приложения тем Plus. */
internal object ThemesHouseAdClickFingerprint : Fingerprint(
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    strings = listOf("OnHouseNativeAdClicked", THEMES_PLAY_LINK, THEMES_PACKAGE),
)

/** Components.i0.<init> — редактор цвета темы, подсказка (hint) поля HEX-цвета. */
internal object ThemeEditorColorHintFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("FF009688"),
)

@Suppress("unused")
val removePlusChannelLinkPatch = patch(
    name = "Remove Plus channel link",
    description = "Удаляет ссылку https://t.me/plusmsgr и вызов строки «ChannelLink» в j0a.q(), " +
            "а также саму строку ChannelLink из strings.xml и public.xml. Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    category("Cleaning 🧹")

    execute {
        // Было:
        //   const-string v0, "ChannelLink"
        //   const v1, 0x7f0ff46a
        //   invoke-static {v1, v0}, LocaleController.getString(ILjava/lang/String;)
        //   move-result-object v0
        //   const-string v1, "https://t.me/plusmsgr"
        //   const-string v2, ""
        //   invoke-virtual {v0, v1, v2}, String.replace(...)
        //   move-result-object v0
        // Стало:
        //   const-string v0, ""
        PlusChannelSuffixFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val start = indicesOfString("ChannelLink").singleOrNull()
                ?: throw PatchException("ChannelLink не найден в j0a.q()")
            val replaceCall = (start until instructions.size).firstOrNull { i ->
                val instruction = instructions[i]
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        it.definingClass == "Ljava/lang/String;" && it.name == "replace"
                    }
            } ?: throw PatchException("String.replace не найден в j0a.q()")
            val moveResult = replaceCall + 1
            if (instructions[moveResult].opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Неожиданный код после String.replace в j0a.q()")
            }
            val register = (instructions[moveResult] as OneRegisterInstruction).registerA

            removeInstructions(start, moveResult - start + 1)
            addInstruction(start, "const-string v$register, \"\"")
        }

        // Строка ChannelLink удаляется из таблицы ресурсов (strings.xml и public.xml).
        // Её ID в коде (0x7f0ff46a) — только ключ для localization-файлов, Android-ресурс не нужен.
        resourceXml("res/values/strings.xml").use { strings ->
            strings.resourceOrNull("ChannelLink")?.remove()
                ?: throw PatchException("Строка ChannelLink не найдена в strings.xml")
        }
    }
}

@Suppress("unused")
val supportLinkPatch = patch(
    name = "Support link DroidModded",
    description = "Заменяет ссылку на группу Plus (https://t.me/+uufT4kle-OU0ZTJk) " +
            "на https://t.me/DroidModded. Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    category("Cleaning 🧹")

    execute {
        SupportLinkFingerprint.method.replaceStringConstant(PLUS_SUPPORT_GROUP_LINK, NEW_SUPPORT_LINK)
    }
}

@Suppress("unused")
val removeThemesHouseAdPatch = patch(
    name = "Remove themes house ad",
    description = "В op2: «OnHouseNativeAdClicked» → \"\", удалены ссылка на Google Play и пакет " +
            "es.rafalense.telegram.themes; нажатие на рекламу тем ничего не делает. Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    category("Cleaning 🧹")

    execute {
        ThemesHouseAdClickFingerprint.method.apply {
            replaceStringConstant("OnHouseNativeAdClicked", "")
            replaceStringConstant(THEMES_PLAY_LINK, "")
            replaceStringConstant(THEMES_PACKAGE, "")
            // С пустыми строками открытие Google Play упало бы (ActivityNotFoundException),
            // поэтому обработчик сразу выходит.
            addInstruction(0, "return-void")
        }
    }
}

@Suppress("unused")
val themeEditorBlueHintPatch = patch(
    name = "Theme editor blue color",
    description = "Подсказка HEX-цвета в редакторе темы (i0): FF009688 (зелёный Plus) → FF2196F3 (синий). " +
            "Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        ThemeEditorColorHintFingerprint.method.replaceStringConstant("FF009688", "FF2196F3")
    }
}
