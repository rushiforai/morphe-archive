package app.zen.patches

import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import org.w3c.dom.Element
import java.util.logging.Logger

private const val MONETIZATION_PREFIX = "monetization_ads_"

/** Папки/файлы, удаляемые целиком. */
private val DELETED_PATHS = listOf(
    "kotlin/",          // *.kotlin_builtins — нужны только kotlin-reflect, которого в приложении нет
    "lib/x86/",
    "lib/x86_64/",
    // Профайлер Systrace из Tracer (OK.ru) вырезан R8: класс SystraceHook, к которому привязаны
    // JNI-функции libtrhook2 (и её зависимость libxhook), в dex отсутствует, библиотеки никто не загружает.
    "lib/arm64-v8a/libtrhook2.so",
    "lib/arm64-v8a/libxhook.so",
    "lib/armeabi-v7a/libtrhook2.so",
    "lib/armeabi-v7a/libxhook.so",
)

/** Служебные файлы в корне APK (версии библиотек, proto-схемы, данные отладчика корутин). */
private val ROOT_FILE_PATTERNS = listOf(
    Regex("""[^/]+\.properties"""),
    Regex("""[^/]+\.proto"""),
    Regex("""DebugProbesKt\.bin"""),
    Regex("""kotlin-tooling-metadata\.json"""),
)

/**
 * Служебные файлы в META-INF и других папках: версии библиотек androidx (*.version), лицензии,
 * метаданные сборки. Приложение их не читает. META-INF/services (ServiceLoader) не трогаются.
 */
private val META_FILE_PATTERNS = listOf(
    Regex("""META-INF/[^/]+\.version"""),
    Regex("""META-INF/(.+/)?[^/]*(LICENSE|NOTICE)[^/]*"""),
    Regex("""META-INF/version-control-info\.textproto"""),
    Regex("""META-INF/.+/[^/]+\.properties"""),
    Regex("""META-INF/versions/.+"""),
    Regex("""okhttp3/.+/NOTICE"""),
)

/**
 * Компоненты SDK Яндекс Рекламы в манифесте. Удаляются, потому что вместе с ресурсами
 * monetization_ads_* SDK больше не может работать (например, его автозапуск через
 * YandexAdsInitializeProvider читает сертификаты из raw/monetization_ads_*).
 */
private val REMOVED_COMPONENTS = setOf(
    "com.yandex.mobile.ads.common.AdActivity",
    "com.yandex.mobile.ads.core.initializer.YandexAdsInitializeProvider",
    "com.yandex.mobile.ads.features.debugpanel.ui.IntegrationInspectorActivity",
    "com.yandex.mobile.ads.features.debugpanel.data.local.DebugPanelFileProvider",
)

/** Языки, ресурсы которых остаются. Ресурсы без языка (res/values и т.д.) — русские — не трогаются. */
private val KEPT_LANGUAGES = setOf("ru", "en")

/** Регион-псевдолокаль для тестирования переводов (en-rXC), не нужна пользователям. */
private val PSEUDO_REGIONS = setOf("XA", "XB", "XC")

/**
 * Язык и регион из имени папки ресурсов: values-uk → ("uk", null), values-en-rGB → ("en", "GB"),
 * values-b+sr+Latn → ("sr", "Latn"), drawable-night → null.
 */
private fun localeOf(dir: String): Pair<String, String?>? {
    val qualifiers = dir.split('-').drop(1)
    for ((i, q) in qualifiers.withIndex()) {
        if (q.startsWith("b+")) {
            val parts = q.split('+')
            return parts.getOrElse(1) { "" } to parts.getOrNull(2)
        }
        if (Regex("[a-z]{2,3}").matches(q) && q != "car") {
            val region = qualifiers.getOrNull(i + 1)
                ?.takeIf { Regex("r([A-Z]{2}|[0-9]{3})").matches(it) }
                ?.substring(1)
            return q to region
        }
    }
    return null
}

/** Типы values-файлов, в которых есть записи monetization_ads_*. */
private val VALUES_FILES = listOf("strings", "colors", "dimens", "integers", "bools", "drawables", "ids")

@Suppress("unused")
val cleanPatch = patch(
    name = "Clean",
    description = "Удаляет из APK лишнее: папку kotlin, папку assets/dexopt (baseline-профиль), " +
        "библиотеки x86/x86_64 и неиспользуемые libtrhook2/libxhook, " +
        "служебные файлы в корне (*.properties, *.proto, DebugProbesKt.bin, kotlin-tooling-metadata.json) " +
        "и в META-INF (*.version, лицензии, метаданные сборки), " +
        "переводы на все языки, кроме русского и английского, " +
        "все ресурсы monetization_ads_* (файлы и записи) и компоненты SDK рекламы из манифеста. " +
        "Включает патч Remove ads.",
    default = true,
) {
    compatibleWith(ZEN_COMPATIBILITY)

    // Без рекламного SDK-кода, отключённого Remove ads, удалённые ресурсы рекламы привели бы к падениям.
    dependsOn(removeAdsPatch)

    execute {
        val logger = Logger.getLogger("ZenClean")

        // 1. Папки и библиотеки.
        DELETED_PATHS.forEach(::deleteResource)

        // 1a. assets/dexopt (baseline-профиль ART), который патчер иначе переносит в APK заново.
        removeBaselineProfile(logger)

        // 2. Служебные файлы в корне APK.
        val rootFiles = listApkEntries().filter { name -> ROOT_FILE_PATTERNS.any { it.matches(name) } }
        rootFiles.forEach(::deleteResource)
        logger.info("Clean: removed ${rootFiles.size} root files")
        val metaFiles = listApkEntries().filter { name -> META_FILE_PATTERNS.any { it.matches(name) } }
        metaFiles.forEach(::deleteResource)
        logger.info("Clean: removed ${metaFiles.size} META-INF files")

        // 3. Переводы на все языки, кроме русского и английского: папки values-uk, values-de,
        //    drawable-kk ... Удаление values-файла очищает записи этой конфигурации в resources.arsc.
        val localeFiles = listDecodableFiles("res").filter { path ->
            val dir = path.removePrefix("res/").substringBefore('/')
            val (language, region) = localeOf(dir) ?: return@filter false
            language !in KEPT_LANGUAGES || region in PSEUDO_REGIONS
        }
        localeFiles.forEach(::deleteResource)
        logger.info(
            "Clean: removed ${localeFiles.size} files of " +
                "${localeFiles.map { it.removePrefix("res/").substringBefore('/').substringAfter('-') }.toSet().size} " +
                "language configurations",
        )

        // 4. Файлы monetization_ads_* (res/drawable*, layout, anim, font, raw ...).
        val monetizationFiles = listDecodableFiles("res")
            .filter { !it.startsWith("res/values") && it.substringAfterLast('/').startsWith(MONETIZATION_PREFIX) }
        monetizationFiles.forEach(::deleteResource)
        // ... и любые другие записи архива с таким именем (вне res/).
        listApkEntries()
            .filter { !it.startsWith("res/") && it.substringAfterLast('/').startsWith(MONETIZATION_PREFIX) }
            .forEach(::deleteResource)

        // 5. Записи monetization_ads_* в values (строки, цвета, размеры, integer ...) во всех конфигурациях.
        //    public.xml не трогаем: id остаются за пустыми записями, остальные ресурсы не сдвигаются.
        var removedValues = 0
        decode(*VALUES_FILES.map { "res/values*/$it.xml" }.toTypedArray())
            .filter { path -> resourceFile(path).let { it.isFile && it.readText().contains("\"$MONETIZATION_PREFIX") } }
            .forEach { path ->
                document(path).use { document ->
                    val root = document.documentElement
                    val children = root.childNodes
                    (children.length - 1 downTo 0)
                        .mapNotNull { children.item(it) as? Element }
                        .filter { it.getAttribute("name").startsWith(MONETIZATION_PREFIX) }
                        .forEach { root.removeChild(it); removedValues++ }
                }
            }
        logger.info("Clean: removed ${monetizationFiles.size} monetization_ads_ files and $removedValues values entries")

        // 6. Компоненты рекламного SDK в манифесте.
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val children = application.childNodes
            (children.length - 1 downTo 0)
                .mapNotNull { children.item(it) as? Element }
                .filter { it.getAttribute("android:name") in REMOVED_COMPONENTS }
                .forEach { application.removeChild(it) }
        }
    }
}
