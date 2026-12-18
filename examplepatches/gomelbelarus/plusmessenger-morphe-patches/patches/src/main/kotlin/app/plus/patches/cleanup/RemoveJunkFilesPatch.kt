// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.cleanup

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.AppStoreLinkFingerprint
import app.plus.patches.shared.SupportLinkFingerprint
import app.plus.patches.shared.ThemeEditorColorHintFingerprint
import app.plus.patches.shared.ThemesHouseAdClickFingerprint
import app.plus.patches.shared.replaceStringConstant
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element
import java.util.logging.Logger

private fun org.w3c.dom.Document.elements(tag: String): List<Element> {
    val nodes = getElementsByTagName(tag)
    return (0 until nodes.length).map { nodes.item(it) as Element }
}

private const val COMMONMARK_ENTITIES = "/org/commonmark/internal/util/entities.properties"

/** Конфигурация рекламных сервисов Google (gma_ad_services_config), удаляемая из res/. */
private const val GMA_AD_SERVICES_CONFIG = "res/XrZ.xml"

/** Папка с файлами оптимизации DEX в assets (baseline.prof, baseline.profm и т.д.). */
private const val DEXOPT_DIRECTORY = "assets/dexopt"

private const val NEW_SUPPORT_LINK = "https://t.me/DroidModded"

/** Бинарные файлы локализаций из assets, которые удаляются (остаются ru и en). */
private val REMOVED_LOCALIZATIONS = listOf(
    "localization_ar.bin",
    "localization_be.bin",
    "localization_bg.bin",
    "localization_ca.bin",
    "localization_hi.bin",
    "localization_hr.bin",
    "localization_ja.bin",
    "localization_ko.bin",
    "localization_nl.bin",
    "localization_uk.bin",
    "localization_zh_cn.bin",
    "localization_zh_mo.bin",
    "localization_zh_hk.bin",
    "localization_zh_tw.bin",
)

/** Папки в корне APK, которые удаляются целиком. */
private val JUNK_DIRECTORIES = listOf(
    "kotlin/",
    "com/",
    "fabric/",
    "META-INF/",
    "okhttp3/",
    "org/",
)

/**
 * Файлы в корне APK: *.properties, *.proto, *.txt, *.lst, *.level, *.bin
 * (play-services-*.properties, firebase-*.properties, builddef.lst, version.txt,
 * DebugProbesKt.bin, client_analytics.proto, car-app-api.level и т.д.).
 */
private val JUNK_ROOT_FILE = Regex("""[^/]+\.(properties|proto|txt|lst|level|bin)""")

/** commonmark Html5Entities.<clinit> (nh6) — читает entities.properties из org/. */
internal object CommonmarkEntitiesFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = listOf(COMMONMARK_ENTITIES),
)

/**
 * Ln0a (n0a).r() — сборка строки ссылки канала. Содержит строки «ChannelLink» и
 * «https://t.me/plusmsgr», которые нужно очистить.
 */
internal object Ln0aChannelLinkFingerprint : Fingerprint(
    name = "r",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("ChannelLink", "https://t.me/plusmsgr"),
)

@Suppress("unused")
val removeJunkFilesPatch = patch(
    name = "06 Clean resources",
    description = "Удаляет папки kotlin, com, fabric, META-INF, okhttp3, org, assets/dexopt, " +
            "служебные файлы в корне APK (*.properties, *.proto, version.txt, builddef.lst, " +
            "DebugProbesKt.bin и т.д.), конфигурацию рекламных сервисов gma_ad_services_config " +
            "(res/XrZ.xml) и лишние бинарные файлы локализаций из assets (остаются ru и en). " +
            "Также очищает строки брендинга: ссылку поддержки на t.me/DroidModded, " +
            "строку ссылки канала Ln0a.r() (обе строки — ChannelLink и https://t.me/plusmsgr — " +
            "очищаются), ссылку на приложение в Play Store, подсказку цвета в редакторе темы " +
            "на синий FF2196F3 и отключает домашнюю рекламу тем Plus. Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    category("Cleaning 🧹")

    execute {
        // Без org/commonmark/.../entities.properties статический инициализатор commonmark
        // упал бы с NullPointerException (InputStreamReader(null)), а приложение — при разборе
        // Markdown. Если файла нет, подставляем пустой поток: таблица HTML-сущностей просто пустая.
        CommonmarkEntitiesFingerprint.methodOrNull?.apply {
            val instructions = implementation!!.instructions
            val callIndex = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).name == "getResourceAsStream"
            }
            if (callIndex < 0) throw PatchException("getResourceAsStream не найден в commonmark")
            val moveResultIndex = callIndex + 1
            val stream = (getInstruction(moveResultIndex) as OneRegisterInstruction).registerA
            val continueIndex = moveResultIndex + 1
            // Следующая инструкция — const-string vX, "UTF-8": её регистр всё равно
            // перезаписывается, поэтому его можно взять как временный.
            val next = getInstruction(continueIndex)
            if (next.opcode != Opcode.CONST_STRING) throw PatchException("Неожиданный код в commonmark")
            val temp = (next as OneRegisterInstruction).registerA

            addInstructionsWithLabels(
                continueIndex,
                """
                    if-nez v$stream, :stream_ok
                    new-instance v$stream, Ljava/io/ByteArrayInputStream;
                    const/4 v$temp, 0x0
                    new-array v$temp, v$temp, [B
                    invoke-direct {v$stream, v$temp}, Ljava/io/ByteArrayInputStream;-><init>([B)V
                """,
                ExternalLabel("stream_ok", next),
            )
        }

        var deleted = 0
        val entries = listApkEntries()

        JUNK_DIRECTORIES.forEach { directory ->
            if (entries.any { it.startsWith(directory) }) {
                deleteResource(directory)
                deleted += entries.count { it.startsWith(directory) }
            }
        }

        // ─── Удаление папки assets/dexopt вместе с файлами ──────────────────
        // В APK лежат entries: «assets/dexopt/» (пустая папка), baseline.prof,
        // baseline.profm. Удаляем ентри по одному — иначе остались бы
        // orphan-файлы после удаления только папки.
        val dexoptEntries = entries.filter {
            it == DEXOPT_DIRECTORY || it.startsWith(DEXOPT_DIRECTORY + "/")
        }
        if (dexoptEntries.isNotEmpty()) {
            dexoptEntries.forEach { deleteResource(it) }
            deleted += dexoptEntries.size
        }

        entries.filter { JUNK_ROOT_FILE.matches(it) }.forEach { file ->
            deleteResource(file)
            deleted++
        }

        // Конфигурация рекламных сервисов Google: удаляем файл res/XrZ.xml (gma_ad_services_config).
        // Публичная запись resources.arsc и запись в zip удаляются автоматически.
        if (entries.contains(GMA_AD_SERVICES_CONFIG)) {
            deleteResource(GMA_AD_SERVICES_CONFIG)
            deleted++
        }

        // Удаляем из AndroidManifest.xml <property ... android:resource="@xml/gma_ad_services_config"/>,
        // чтобы не осталось висячего референса на удалённый ресурс.
        document("AndroidManifest.xml").use { document ->
            document.elements("property")
                .filter { it.getAttribute("android:resource") == "@xml/gma_ad_services_config" }
                .forEach { it.parentNode.removeChild(it) }
        }

        // Лишние бинарные файлы локализаций из assets: остаются localization_ru.bin и localization_en.bin.
        REMOVED_LOCALIZATIONS.forEach { file ->
            val path = "assets/$file"
            if (entries.contains(path)) {
                deleteResource(path)
                deleted++
            }
        }

        // ─── Брендинг: поддержка, редактор цвета темы, домашняя реклама тем ─────────────────
        // Support link: ссылка на группу Plus → DroidModded.
        SupportLinkFingerprint.methodOrNull?.apply {
            replaceStringConstant("https://t.me/+uufT4kle-OU0ZTJk", NEW_SUPPORT_LINK)
        }

        // Ссылка на приложение в Google Play → пустая строка (обновление из Play Store отключено).
        AppStoreLinkFingerprint.matchAllOrNull().orEmpty().forEach { match ->
            match.method.replaceStringConstant("https://play.google.com/store/apps/details?id=org.telegram.plus", "")
        }

        // Ln0a.r() — строка ссылки на канал Plus: обе строки очищаются до пустых
        // («ChannelLink» и «https://t.me/plusmsgr»).
        Ln0aChannelLinkFingerprint.methodOrNull?.apply {
            replaceStringConstant("https://t.me/plusmsgr", "")
            replaceStringConstant("ChannelLink", "")
        }

        // Theme editor blue color: подсказка HEX-цвета FF009688 (зелёный) → FF2196F3 (синий).
        ThemeEditorColorHintFingerprint.methodOrNull?.apply {
            replaceStringConstant("FF009688", "FF2196F3")
        }

        // Remove themes house ad: «OnHouseNativeAdClicked» → "", ссылка на Google Play и
        // пакет тем удаляются; нажатие на рекламу тем ничего не делает.
        ThemesHouseAdClickFingerprint.methodOrNull?.apply {
            replaceStringConstant("OnHouseNativeAdClicked", "")
            replaceStringConstant("https://play.google.com/store/apps/details?id=es.rafalense.telegram.themes", "")
            replaceStringConstant("es.rafalense.telegram.themes", "")
            // С пустыми строками открытие Google Play упало бы (ActivityNotFoundException),
            // поэтому обработчик сразу выходит.
            addInstruction(0, "return-void")
        }

        Logger.getLogger("RemoveJunkFiles").info("Удалено мусорных файлов: $deleted")
    }
}
