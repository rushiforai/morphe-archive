package app.morphe.patches.vkvideo.misc

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO_TV
import org.w3c.dom.Element

private const val BACKGROUND_LAYER = "res/drawable/ic_launcher_background.xml"
private const val FOREGROUND_LAYER = "res/drawable/ic_launcher_foreground.xml"
private const val GENERATED_BACKGROUND_LAYER = "res/drawable/morphe_ic_launcher_background.xml"
private const val GENERATED_FOREGROUND_LAYER = "res/drawable/morphe_ic_launcher_foreground.xml"

private val MONOCHROME_CANDIDATES = listOf(
    "res/drawable-v26/ic_launcher_monochrome.xml",
    "res/drawable/ic_launcher_monochrome.xml",
)

private val ADAPTIVE_ICON_PATHS = listOf(
    "res/mipmap-anydpi-v26/ic_launcher.xml",
    "res/mipmap-anydpi-v26/ic_launcher_round.xml",
)

private val INVERTED_OUTER_BOX_PREFIX = Regex(
    "^\\s*M\\s*-1(?:\\.0+)?\\s+-1(?:\\.0+)?\\s+L\\s*109(?:\\.0+)?\\s+-1(?:\\.0+)?\\s+L\\s*109(?:\\.0+)?\\s+109(?:\\.0+)?\\s+L\\s*-1(?:\\.0+)?\\s+109(?:\\.0+)?\\s*Z\\s*"
)

private const val DEFAULT_BACKGROUND_COLOR = "#0077FF"
private const val DEFAULT_FOREGROUND_COLOR = "#FFFFFF"

private val hexColor = Regex("^#([0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")

private fun ResourcePatchContext.recolorLayer(path: String, color: String) {
    if (!get(path).exists()) {
        println("WARNING: icon layer $path not found - left unchanged")
        return
    }

    var recolored = 0
    document(path).use { document ->
        val nodes = document.getElementsByTagName("path")
        for (i in 0 until nodes.length) {
            val element = nodes.item(i) as? Element ?: continue
            if (!element.hasAttribute("android:fillColor")) continue
            element.setAttribute("android:fillColor", color)
            recolored++
        }
    }

    println("IconColorPatch: recolored $recolored fill(s) in $path to $color")
}

private fun ResourcePatchContext.recolorAdaptiveV2(bg: String, fg: String) {
    val monoPath = MONOCHROME_CANDIDATES.firstOrNull { get(it).exists() }
    if (monoPath == null) {
        println("WARNING: neither legacy vector layers nor ic_launcher_monochrome.xml found - icon left unchanged")
        return
    }

    var rawPathData: String? = null
    document(monoPath).use { doc ->
        val paths = doc.getElementsByTagName("path")
        for (i in 0 until paths.length) {
            val el = paths.item(i) as? Element ?: continue
            val pd = el.getAttribute("android:pathData")
            if (pd.isNotBlank()) {
                rawPathData = pd
                break
            }
        }
    }

    val fullPath = rawPathData
    if (fullPath == null || !INVERTED_OUTER_BOX_PREFIX.containsMatchIn(fullPath)) {
        println("WARNING: unexpected pathData format in $monoPath - icon left unchanged")
        return
    }

    val glyphPath = INVERTED_OUTER_BOX_PREFIX.replaceFirst(fullPath, "").trim()
    if (glyphPath.isEmpty()) {
        println("WARNING: empty glyph path after stripping outer box in $monoPath - icon left unchanged")
        return
    }

    get("res/drawable").mkdirs()
    get(GENERATED_BACKGROUND_LAYER).writeText(
        """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="$bg"
        android:pathData="M0,0h108v108h-108z" />
</vector>
"""
    )
    get(GENERATED_FOREGROUND_LAYER).writeText(
        """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="$fg"
        android:fillType="evenOdd"
        android:pathData="$glyphPath" />
</vector>
"""
    )

    var updatedIcons = 0
    for (adaptivePath in ADAPTIVE_ICON_PATHS) {
        if (!get(adaptivePath).exists()) continue
        document(adaptivePath).use { doc ->
            val backgrounds = doc.getElementsByTagName("background")
            for (i in 0 until backgrounds.length) {
                (backgrounds.item(i) as? Element)?.setAttribute(
                    "android:drawable",
                    "@drawable/morphe_ic_launcher_background"
                )
            }
            val foregrounds = doc.getElementsByTagName("foreground")
            for (i in 0 until foregrounds.length) {
                (foregrounds.item(i) as? Element)?.setAttribute(
                    "android:drawable",
                    "@drawable/morphe_ic_launcher_foreground"
                )
            }
        }
        updatedIcons++
    }

    println("IconColorPatch: generated adaptive vector icon layers (bg=$bg, fg=$fg, updated=$updatedIcons)")
}

@Suppress("unused")
val iconColorPatch = resourcePatch(
    name = "App icon colors",
    description = "Recolors the adaptive launcher icon: the background plate and the glyph drawn on top of it.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VK_VIDEO)
    compatibleWith(COMPATIBILITY_VK_VIDEO_TV)

    val backgroundColor: Option<String> = stringOption(
        key = "backgroundColor",
        default = DEFAULT_BACKGROUND_COLOR,
        title = "Icon background color",
        description = "Color of the icon background plate (#RRGGBB or #AARRGGBB).",
        required = true,
        validator = { it == null || it.matches(hexColor) },
    )

    val foregroundColor: Option<String> = stringOption(
        key = "foregroundColor",
        default = DEFAULT_FOREGROUND_COLOR,
        title = "Icon glyph color",
        description = "Color of the glyph on top of the background (#RRGGBB or #AARRGGBB).",
        required = true,
        validator = { it == null || it.matches(hexColor) },
    )

    execute {
        val bg = backgroundColor.value!!
        val fg = foregroundColor.value!!
        if (get(BACKGROUND_LAYER).exists() && get(FOREGROUND_LAYER).exists()) {
            recolorLayer(BACKGROUND_LAYER, bg)
            recolorLayer(FOREGROUND_LAYER, fg)
        } else {
            recolorAdaptiveV2(bg, fg)
        }

        // Recolor Android TV leanback banner background when present
        val tvBanners = listOf(
            "res/drawable/tv_banner.xml",
            "res/drawable-ru/tv_banner.xml",
        )
        for (bannerPath in tvBanners) {
            if (!get(bannerPath).exists()) continue
            var updated = 0
            document(bannerPath).use { doc ->
                val paths = doc.getElementsByTagName("path")
                for (i in 0 until paths.length) {
                    val el = paths.item(i) as? Element ?: continue
                    val pd = el.getAttribute("android:pathData").trim()
                    val fc = el.getAttribute("android:fillColor").lowercase()
                    if (pd == "M0,0h320v180h-320z" || fc == "#ff0a0a0a" || fc == "#0a0a0a") {
                        el.setAttribute("android:fillColor", bg)
                        updated++
                    }
                }
            }
            println("IconColorPatch: recolored $updated background path(s) in $bannerPath to $bg")
        }
    }
}
