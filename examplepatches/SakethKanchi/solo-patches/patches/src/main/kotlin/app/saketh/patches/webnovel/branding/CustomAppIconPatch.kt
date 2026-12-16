package app.saketh.patches.webnovel.branding

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.saketh.patches.shared.Constants.COMPATIBILITY_WEBNOVEL
import app.saketh.patches.webnovel.controls.patchControlsRuntime
import app.saketh.patches.webnovel.controls.registerFeature
import java.io.File

private const val ORIGINAL = "original"
private const val CUSTOM = "custom"
private const val SPLASH = "com.qidian.Int.reader.SplashActivity"
private const val STOCK_MONOCHROME = "@drawable/ic_launcher_monochrome"

// Redesigns of WebNovel's launcher icon, bundled as full-bleed 432 px layers under /app-icon/<id>.webp.
private val presets = linkedMapOf(
    "midnight" to "Midnight",
    "winter" to "Winter",
    "spring" to "Spring",
    "summer" to "Summer",
    "autumn" to "Autumn",
    "halloween" to "Halloween",
    "christmas" to "Christmas",
    "lunar" to "Lunar New Year",
)

// Morphe's custom icon folder layout, so icon sets made for Morphe's Custom branding work unchanged.
private val densities = listOf("mipmap-mdpi", "mipmap-hdpi", "mipmap-xhdpi", "mipmap-xxhdpi", "mipmap-xxxhdpi")
private const val CUSTOM_BACKGROUND = "morphe_adaptive_background_custom.png"
private const val CUSTOM_FOREGROUND = "morphe_adaptive_foreground_custom.png"
private const val CUSTOM_MONOCHROME = "drawable/morphe_adaptive_monochrome_custom.xml"

/** Density folders of a custom icon set, or null unless every density present has both layers. */
private fun customIconDensities(path: String): List<File>? {
    val folder = File(path.trim())
    val present = densities.map(folder::resolve).filter { it.resolve(CUSTOM_BACKGROUND).isFile || it.resolve(CUSTOM_FOREGROUND).isFile }
    return present.takeIf { sets ->
        sets.isNotEmpty() && sets.all { it.resolve(CUSTOM_BACKGROUND).isFile && it.resolve(CUSTOM_FOREGROUND).isFile }
    }
}

private class Layers(val title: String, val background: String, val foreground: String, val monochrome: String?)

@Suppress("unused")
val customAppIconPatch = patch(
    name = "Custom app icon",
    description = "Adds seasonal redesigns of the WebNovel icon, or your own adaptive icon. " +
        "Switch the launcher icon in Patch controls > App icon; the option picks the icon you start with.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WEBNOVEL)
    dependsOn(patchControlsRuntime)

    val appIcon by stringOption(
        key = "appIcon",
        default = "midnight",
        values = mapOf("Original" to ORIGINAL) + presets.entries.associate { (id, title) -> title to id },
        title = "App icon",
        description = """
            The icon to start with: Original, a preset, or a folder with your own icon in Morphe's custom icon layout.
            A folder icon is also added to the App icon list in Patch controls.
            The folder holds one or more of ${densities.joinToString()}.
            Each of those holds $CUSTOM_BACKGROUND and $CUSTOM_FOREGROUND, square: 108, 162, 216, 324 and 432 px from mdpi to xxxhdpi.
            Add $CUSTOM_MONOCHROME for Android themed icons.
        """.trimIndent(),
        required = true,
    ) { it == ORIGINAL || it in presets || (it != null && customIconDensities(it) != null) }

    execute {
        registerFeature("app_icon")
        val choice = appIcon!!
        val selected = if (choice == ORIGINAL || choice in presets) choice else CUSTOM

        val icons = linkedMapOf(ORIGINAL to Layers("Original", "@mipmap/ic_launcher_background",
            "@drawable/ic_launcher_foreground", STOCK_MONOCHROME))
        presets.forEach { (id, title) ->
            // One xxxhdpi layer; Android scales it for lower densities.
            val stream = checkNotNull(object {}.javaClass.getResourceAsStream("/app-icon/$id.webp")) {
                "App icon $id is missing from the bundle"
            }
            stream.use { input ->
                resourceFile("res/mipmap-xxxhdpi/saketh_icon_$id.webp", copy = false).outputStream().use(input::copyTo)
            }
            // Presets keep WebNovel's W glyph for Android themed icons.
            icons[id] = Layers(title, "@mipmap/saketh_icon_$id", "@android:color/transparent", STOCK_MONOCHROME)
        }
        if (selected == CUSTOM) {
            customIconDensities(choice)!!.forEach { density ->
                density.resolve(CUSTOM_BACKGROUND).copyTo(resourceFile("res/${density.name}/saketh_icon_custom_background.png", copy = false), overwrite = true)
                density.resolve(CUSTOM_FOREGROUND).copyTo(resourceFile("res/${density.name}/saketh_icon_custom_foreground.png", copy = false), overwrite = true)
            }
            // Without its own monochrome layer, a custom icon shows in full color on themed-icon launchers.
            val monochrome = File(choice.trim()).resolve(CUSTOM_MONOCHROME).takeIf(File::isFile)?.let {
                it.copyTo(resourceFile("res/drawable/saketh_icon_custom_monochrome.xml", copy = false), overwrite = true)
                "@drawable/saketh_icon_custom_monochrome"
            }
            icons[CUSTOM] = Layers("Custom", "@mipmap/saketh_icon_custom_background", "@mipmap/saketh_icon_custom_foreground", monochrome)
        }

        icons.forEach { (id, layers) ->
            resourceFile("res/mipmap-anydpi/saketh_launcher_$id.xml", copy = false).writeText(adaptiveIcon(layers))
        }
        // The app list in system settings, recents and the About page use the starting icon.
        listOf("ic_launcher", "ic_launcher_round").forEach { name ->
            resourceXml("res/mipmap-anydpi/$name.xml").use { xml ->
                check(xml.root.tag == "adaptive-icon") { "Expected an adaptive launcher icon: $name" }
            }
            resourceFile("res/mipmap-anydpi/$name.xml", copy = false).writeText(adaptiveIcon(icons.getValue(selected)))
        }

        // One launcher entry per icon; Patch controls enables exactly one of them.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children.single { it.tag == "application" }
            val splash = application.children.single { it.tag == "activity" && it.attribute("android:name") == SPLASH }
            val launcher = splash.children.filter { filter ->
                filter.tag == "intent-filter" && filter.children.any {
                    it.tag == "category" && it.attribute("android:name") == "android.intent.category.LAUNCHER"
                }
            }
            check(launcher.size == 1) { "Expected one launcher entry on SplashActivity" }
            launcher.single().remove()
            icons.entries.forEachIndexed { order, (id, layers) ->
                application.appendChild("activity-alias") {
                    setAttribute("android:name", "app.saketh.icon.$id")
                    setAttribute("android:targetActivity", SPLASH)
                    setAttribute("android:exported", "true")
                    setAttribute("android:enabled", (id == selected).toString())
                    setAttribute("android:icon", "@mipmap/saketh_launcher_$id")
                    setAttribute("android:roundIcon", "@mipmap/saketh_launcher_$id")
                    appendChild("intent-filter") {
                        appendChild("action") { setAttribute("android:name", "android.intent.action.MAIN") }
                        appendChild("category") { setAttribute("android:name", "android.intent.category.LAUNCHER") }
                    }
                    appendChild("meta-data") {
                        setAttribute("android:name", "saketh.app_icon.title")
                        setAttribute("android:value", layers.title)
                    }
                    appendChild("meta-data") {
                        setAttribute("android:name", "saketh.app_icon.order")
                        setAttribute("android:value", order.toString())
                    }
                }
            }
        }
    }
}

private fun adaptiveIcon(layers: Layers) = buildString {
    append("<adaptive-icon xmlns:android=\"http://schemas.android.com/apk/res/android\">")
    append("<background android:drawable=\"${layers.background}\"/>")
    append("<foreground android:drawable=\"${layers.foreground}\"/>")
    if (layers.monochrome != null) append("<monochrome android:drawable=\"${layers.monochrome}\"/>")
    append("</adaptive-icon>")
}
