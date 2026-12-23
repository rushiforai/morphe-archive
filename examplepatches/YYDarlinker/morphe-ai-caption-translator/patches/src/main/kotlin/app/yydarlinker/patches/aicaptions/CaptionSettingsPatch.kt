package app.yydarlinker.patches.aicaptions

import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val PACKAGE = "app.yydarlinker.aicaptions.settings."
private const val KEY = "android:key"
private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

private const val ADD_ON_PREFS = "morphe_addon_prefs.xml"
private const val ADD_ON_ROOT = "morphe-add-on-preferences"
private const val CAPTIONS_SCREEN = "morphe_captions_screen"
private const val PRESENTATION = "morphe_captions_presentation"
private const val SCREEN_KEY = "ai_caption_settings_screen"
/** A row of the screen: the class of its preference, its key, and its title and summary (the Chinese source text). */
private class Row(val type: String, val key: String, val title: String, val summary: String? = null)

private class Section(val key: String, val title: String, val rows: List<Row>)

private val ENABLED = Row("CaptionSettingsSwitch", "ai_caption_enabled", "启用 AI 字幕翻译")
private const val FLYOUT_SUMMARY = "在播放器弹出菜单中显示快捷开关；隐藏不关闭 AI 字幕，下次打开菜单生效"
private val FLYOUT = Row(
    "CaptionSettingsSwitch", "ai_caption_flyout_menu", "普通视频弹出菜单中的 AI 字幕开关", FLYOUT_SUMMARY,
)
private val SHORTS_FLYOUT = Row(
    "CaptionSettingsSwitch", "ai_caption_shorts_flyout_menu", "Shorts 弹出菜单中的 AI 字幕开关", FLYOUT_SUMMARY,
)

private val SECTIONS = listOf(
    Section(
        "translation_config", "翻译配置",
        listOf(
            Row("CaptionSettingsPreference", "ai_caption_profiles", "API 配置方案"),
            Row("CaptionSettingsPreference", "ai_caption_base_url", "API 地址"),
            Row("CaptionSettingsPreference", "ai_caption_api_key", "API Key"),
            Row("CaptionSettingsPreference", "ai_caption_model", "模型"),
            Row("CaptionSettingsPreference", "ai_caption_test_api", "测试 API"),
            Row("CaptionSettingsPreference", "ai_caption_delete_key", "清除本方案的 API Key"),
        ),
    ),
    Section(
        "style", "字幕样式",
        listOf(
            Row("CaptionSettingsPreference", "ai_caption_follow_official",
                "跟随 Morphe 字幕外观", "AI 字幕自动使用 Morphe 的字幕外观设置"),
            Row(
                "CaptionSettingsPreference", "ai_caption_text_size", "字幕大小",
            ),
            Row(
                "CaptionSettingsPreference", "ai_caption_background_opacity", "背景不透明度",
            ),
            Row(
                "CaptionSettingsPreference", "ai_caption_reset_position", "恢复字幕默认位置",
                "恢复竖直位置，保留字号和背景设置",
            ),
        ),
    ),
    Section(
        "cache_diagnostics", "缓存与诊断",
        listOf(
            Row("CaptionSettingsPreference", "ai_caption_clear_cache", "清除字幕缓存"),
            Row("CaptionSettingsPreference", "ai_caption_diagnostics", "字幕诊断"),
        ),
    ),
)

/**
 * The resource keys of the text that a row shows: the add-on's strings are generated from the Chinese source text,
 * and `source-keys.tsv` lists which string belongs to which text. A text without an entry is shown as it is.
 */
private fun stringReference(text: String): String {
    val rows = captionResourceLoader.getResourceAsStream("captionlocales/source-keys.tsv")
        ?.bufferedReader()?.use { it.readLines() } ?: return text
    val name = rows.firstOrNull { it.substringBefore('\t') == text }?.substringAfter('\t') ?: return text
    return "@string/$name"
}

private fun Document.elements(): List<Element> {
    val nodes = getElementsByTagName("*")
    return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
}

private fun Document.preference(tag: String, title: String, summary: String? = null, key: String? = null): Element =
    createElement(tag).also {
        key?.let { value -> it.setAttribute(KEY, value) }
        it.setAttribute("android:title", stringReference(title))
        summary?.let { value -> it.setAttribute("android:summary", stringReference(value)) }
    }

/** The AI caption screen, with the order of its rows written out because the host would sort them by key. */
private fun Document.buildScreen(): Element {
    val screen = createElement("PreferenceScreen")
    screen.setAttribute(KEY, SCREEN_KEY)
    screen.setAttribute("android:title", "@string/cap_ai_title")
    screen.setAttribute("android:summary", "@string/cap_ai_summary")
    screen.setAttribute("android:singleLineTitle", "false")
    screen.setAttribute("android:iconSpaceReserved", "false")

    for (row in listOf(ENABLED, FLYOUT, SHORTS_FLYOUT)) {
        screen.appendChild(preference(PACKAGE + row.type, row.title, row.summary, row.key))
    }
    for (section in SECTIONS) {
        val tag = if (section.key == "style") PACKAGE + "CaptionStyleCategory" else "PreferenceCategory"
        val category = preference(tag, section.title, key = "ai_caption_section_${section.key}")
        for ((order, row) in section.rows.withIndex()) {
            category.appendChild(preference(PACKAGE + row.type, row.title, row.summary, row.key).apply {
                if (row.key == "ai_caption_follow_official") setAttribute("android:selectable", "false")
                setAttribute("android:order", order.toString())
                setAttribute("android:iconSpaceReserved", "false")
            })
        }
        screen.appendChild(category)
    }
    for ((order, node) in (0 until screen.childNodes.length).map { screen.childNodes.item(it) as Element }.withIndex()) {
        node.setAttribute("android:order", order.toString())
        node.setAttribute("android:iconSpaceReserved", "false")
    }
    return screen
}

private fun declareCaptionSettings() {
    val file = resourceFile(ADD_ON_PREFS)
    if (!file.exists()) {
        file.writeText("<$ADD_ON_ROOT/>")
    }
    document(ADD_ON_PREFS).use { declaration ->
        val root = declaration.documentElement
        if (root.tagName != ADD_ON_ROOT) throw PatchException("Invalid add-on preferences: $ADD_ON_PREFS")
        if (!root.hasAttribute("xmlns:android")) root.setAttribute("xmlns:android", ANDROID_NAMESPACE)

        val containers = declaration.elements().filter { it.parentNode == root && it.tagName == "screen" }
        val target = containers.firstOrNull {
            it.getAttribute("key") == CAPTIONS_SCREEN && it.getAttribute("after") == PRESENTATION
        } ?: declaration.createElement("screen").apply {
            setAttribute("key", CAPTIONS_SCREEN)
            setAttribute("after", PRESENTATION)
            root.appendChild(this)
        }
        val existing = declaration.elements().filter {
            it.parentNode in containers && it.getAttribute(KEY) == SCREEN_KEY
        }
        val first = existing.firstOrNull { it.parentNode == target }
        target.insertBefore(declaration.buildScreen(), first)
        existing.forEach { it.parentNode.removeChild(it) }
    }
}

private fun addStockScreen() {
    val morphe = "res/xml/morphe_prefs.xml"
    if (listDecodableFiles(morphe).isNotEmpty() || resourceFile(morphe, copy = false).exists()) return
    val stockPages = decode("res/xml/settings_fragment.xml", "res/xml/settings_fragment_cairo.xml")
    if (stockPages.isEmpty()) {
        throw PatchException("Could not find the settings XML of Morphe or YouTube. Select the settings patch of Morphe.")
    }
    for (path in stockPages) {
        document(path).use { page ->
            if (page.elements().none { it.getAttribute(KEY) == SCREEN_KEY }) {
                page.documentElement.appendChild(page.buildScreen())
            }
        }
    }
}

/** The AI caption screen; network security policy remains owned by the host and other patches. */
internal val captionSettingsPatch = patch(
    description = "Adds the AI caption screen to the settings of Morphe.",
) {
    execute { declareCaptionSettings() }
    finalize {
        addStockScreen()
    }
}
