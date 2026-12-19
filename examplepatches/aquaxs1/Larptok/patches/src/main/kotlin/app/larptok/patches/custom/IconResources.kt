package app.larptok.patches.custom

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import java.io.File

/**
 * One launcher icon. [background] is one color or two for a gradient; [glyph] colors the note.
 * An icon with [art] is a picture shipped with the patches (larptok/icons/larptok_icon_art_<key>.webp,
 * 432 px on black, the art inside the launcher's circle). The original keeps TikTok's own icon.
 */
private class IconVariant(
    val key: String,
    val background: List<String> = emptyList(),
    val glyph: String? = null,
    val art: Boolean = false,
) {
    val custom get() = glyph != null || art
}

/** Kept in step with IconSwitcher.KEYS in the extension. */
private val ICONS = listOf(
    IconVariant("original"),
    IconVariant("gold", listOf("#0B0B0B"), "#E8C26A"),
    IconVariant("white", listOf("#FFFFFF"), "#161823"),
    IconVariant("mono", listOf("#000000"), "#FFFFFF"),
    IconVariant("neon", listOf("#7B2FF7", "#F107A3"), "#FFFFFF"),
    IconVariant("ocean", listOf("#0F6FFF", "#22D3EE"), "#FFFFFF"),
    IconVariant("sunset", listOf("#FF5F6D", "#FFC371"), "#FFFFFF"),
    IconVariant("larptok", art = true), // The Larptok logo, the launcher icon after patching.
    IconVariant("money", art = true),
    IconVariant("craft", art = true),
    IconVariant("royale", art = true),
    IconVariant("winter", art = true),
    IconVariant("summer", art = true),
    IconVariant("autumn", art = true),
    IconVariant("spring", art = true),
)

/**
 * The note, drawn clean in the 108 x 108 adaptive-icon grid: stem, flag and a ring whose hole
 * meets the stem. TikTok's own vector only works with its cyan and red copies behind it; its
 * white part alone has dents at the bottom of the ring and at the flag.
 */
private const val NOTE_PATH = "M55.7,32.1L55.7,62.4A7.6,7.6 0 1 1 48.1,54.8L48.1,49.4A13,13 0 1 0 61.1,62.4" +
    "L61.1,45.3C64.3,47.62 68.1,48.93 72.2,48.9L72.2,42.9C66.5,42.4 61.9,37.8 61.4,32.1Z"

/** The icon the launcher shows until another is picked in the Hub. Kept in step with IconSwitcher.DEFAULT. */
private const val DEFAULT_ICON = "larptok"
private const val ALIAS_PREFIX = "app.larptok.icon."
private const val LAUNCHER_ALIAS = "com.ss.android.ugc.aweme.splash.SplashActivity"
private const val MAIN_ACTIVITY = "com.ss.android.ugc.aweme.main.MainActivity"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

private fun aliasName(key: String) = ALIAS_PREFIX + key.replaceFirstChar { it.uppercase() }

private fun Element.children(tag: String): List<Element> {
    val list = mutableListOf<Element>()
    val nodes = childNodes
    for (i in 0 until nodes.length) {
        val node = nodes.item(i)
        if (node is Element && node.tagName == tag) list += node
    }
    return list
}

private fun Element.hasChild(tag: String, name: String) =
    children(tag).any { it.getAttribute("android:name") == name }

/**
 * Larptok's launcher icons: one activity-alias per icon, all opening MainActivity. The Hub
 * enables one and disables the rest. TikTok's own launcher alias stays enabled, only without its
 * place in the launcher, so anything that starts it by name keeps working.
 */
internal val iconResourcePatch = resourcePatch {
    execute {
        decode("res/**")
        val res = get("res")

        document("AndroidManifest.xml").use { xml ->
            val application = xml.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("App icons: the manifest has no <application>.")
            val aliases = xml.getElementsByTagName("activity-alias")
            var launcher: Element? = null
            for (i in 0 until aliases.length) {
                val alias = aliases.item(i) as Element
                if (alias.getAttribute("android:name") == LAUNCHER_ALIAS) launcher = alias
            }
            launcher ?: throw PatchException("App icons: TikTok's launcher alias $LAUNCHER_ALIAS is missing.")
            launcher.children("intent-filter")
                .filter { it.hasChild("action", "android.intent.action.MAIN") && it.hasChild("category", "android.intent.category.LAUNCHER") }
                .forEach { launcher.removeChild(it) }

            ICONS.forEach { icon ->
                val alias = xml.createElement("activity-alias")
                alias.setAttribute("android:name", aliasName(icon.key))
                alias.setAttribute("android:targetActivity", MAIN_ACTIVITY)
                alias.setAttribute("android:exported", "true")
                alias.setAttribute("android:enabled", if (icon.key == DEFAULT_ICON) "true" else "false")
                if (icon.custom) {
                    alias.setAttribute("android:icon", "@mipmap/larptok_icon_${icon.key}")
                    alias.setAttribute("android:roundIcon", "@mipmap/larptok_icon_${icon.key}")
                }
                val filter = xml.createElement("intent-filter")
                val action = xml.createElement("action")
                action.setAttribute("android:name", "android.intent.action.MAIN")
                val category = xml.createElement("category")
                category.setAttribute("android:name", "android.intent.category.LAUNCHER")
                filter.appendChild(action)
                filter.appendChild(category)
                alias.appendChild(filter)
                application.appendChild(alias)
            }
        }

        ICONS.filter { it.custom }.forEach { icon ->
            val back: String
            val fore: String
            if (icon.art) {
                val name = "larptok_icon_art_${icon.key}"
                val stream = IconVariant::class.java.classLoader.getResourceAsStream("larptok/icons/$name.webp")
                    ?: throw PatchException("App icons: the picture $name.webp is missing from the patches.")
                File(res, "drawable-nodpi").mkdirs()
                stream.use { input -> File(res, "drawable-nodpi/$name.webp").outputStream().use { input.copyTo(it) } }
                write(File(res, "drawable/larptok_icon_bg_${icon.key}.xml"), background(listOf("#000000")))
                back = "@drawable/larptok_icon_bg_${icon.key}"
                fore = "@drawable/$name"
            } else {
                write(File(res, "drawable/larptok_icon_bg_${icon.key}.xml"), background(icon.background))
                write(File(res, "drawable/larptok_icon_fg_${icon.key}.xml"), glyph(icon.glyph!!))
                back = "@drawable/larptok_icon_bg_${icon.key}"
                fore = "@drawable/larptok_icon_fg_${icon.key}"
            }
            // Themed icons (Android 13) use the note's outline; a picture has none, so it keeps its colors.
            val monochrome = if (icon.art) "" else "\n    <monochrome android:drawable=\"$fore\"/>"
            write(
                File(res, "mipmap-anydpi-v26/larptok_icon_${icon.key}.xml"),
                """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="$ANDROID_NS">
    <background android:drawable="$back"/>
    <foreground android:drawable="$fore"/>$monochrome
</adaptive-icon>
""",
            )
            // Before Android 8 there are no adaptive icons: the same two layers, stacked.
            write(
                File(res, "mipmap/larptok_icon_${icon.key}.xml"),
                """<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="$ANDROID_NS">
    <item android:drawable="$back"/>
    <item android:drawable="$fore"/>
</layer-list>
""",
            )
        }
    }
}

private fun write(file: File, text: String) {
    file.parentFile.mkdirs()
    file.writeText(text)
}

private fun background(colors: List<String>): String {
    val fill = if (colors.size == 1) {
        """<solid android:color="${colors[0]}"/>"""
    } else {
        """<gradient android:angle="135" android:type="linear" android:startColor="${colors[0]}" android:endColor="${colors[1]}"/>"""
    }
    return """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="$ANDROID_NS" android:shape="rectangle">
    $fill
</shape>
"""
}

/** The note in one [color], 108 dp like an adaptive icon's layer. */
private fun glyph(color: String) = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="$ANDROID_NS"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="$color"
        android:pathData="$NOTE_PATH"/>
</vector>
"""
