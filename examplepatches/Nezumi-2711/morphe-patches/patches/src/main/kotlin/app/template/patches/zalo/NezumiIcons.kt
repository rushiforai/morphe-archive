package app.template.patches.zalo

import app.morphe.patcher.patch.resourceFile

// Hugeicons (Stroke Rounded, MIT) used by Nezumi's Settings pages. The VectorDrawables are generated
// by scripts/hugeicons/generate_icons.py and bundled under resources/zalo/icons; the extension
// resolves them by name (ZaloUi.icon -> nezumi_ic_<name>). Zalo's own zds_ic_* icons are untouched.

private const val ICONS_PATH = "/zalo/icons"

/**
 * Copies the bundled icons into `res/drawable`. Called from installNezumiCore, so it runs once for
 * every patch with a settings row; overwriting makes a second run harmless.
 */
internal fun addNezumiIcons() {
    val index = NezumiIconsMarker::class.java.getResourceAsStream("$ICONS_PATH/index.txt")
        ?: error("Nezumi icons: $ICONS_PATH/index.txt is missing from the patches file")
    val names = index.use { it.reader().readLines() }.filter { it.isNotBlank() }
    check(names.isNotEmpty()) { "Nezumi icons: index is empty" }
    // Reuse the decoded folder whichever way aapt named it (with or without the -v4 suffix).
    val res = resourceFile("res")
    val drawable = listOf("drawable", "drawable-v4").map { res.resolve(it) }.firstOrNull { it.isDirectory }
        ?: res.resolve("drawable")
    drawable.mkdirs()
    names.forEach { name ->
        val stream = NezumiIconsMarker::class.java.getResourceAsStream("$ICONS_PATH/$name")
            ?: error("Nezumi icons: bundled icon $name is missing from the patches file")
        stream.use { input -> drawable.resolve(name).outputStream().use { input.copyTo(it) } }
    }
}

private object NezumiIconsMarker
