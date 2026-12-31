package io.github.sabopura.violatv.install

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.hooks.Injection
import io.github.sabopura.violatv.hooks.Ledger
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Registry
import org.w3c.dom.Element

/**
 * ViolaTV's icon, "Prism V": two faceted ribbons, amethyst to glowing lilac, folded into a V on obsidian. Each layer
 * of the adaptive icon is a vector drawable kept beside this file in the bundle (made in the icon's design work,
 * 108 units with the V inside the 66-unit circle every launcher shape keeps); the monochrome one, for themed
 * icons, cuts a slit between the ribbons so the V still reads in one colour.
 */
internal fun iconLayer(name: String): String =
    AppNameLayers::class.java.getResourceAsStream("violatv_launcher_$name.xml")?.use { it.readBytes().decodeToString() }
        ?: throw IllegalStateException("the patches file lacks the icon's $name layer")

/** Only names the package of the icon's layers for [iconLayer]. */
private object AppNameLayers

private const val LAUNCHER = "@mipmap/violatv_launcher"

private const val ADAPTIVE ="""<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/violatv_launcher_background"/>
    <foreground android:drawable="@drawable/violatv_launcher_foreground"/>
    <monochrome android:drawable="@drawable/violatv_launcher_monochrome"/>
</adaptive-icon>
"""

internal const val EMPTY_DRAWABLE = """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#00000000"/>
</shape>
"""

private const val SPLASH_BACKGROUND = "#FF0C0B11"

internal const val SPLASH = """<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:gravity="fill" android:drawable="@drawable/violatv_launcher_foreground"/>
</layer-list>"""

// Android's splash without an icon background uses a 288dp square.
internal const val SPLASH_MARK = """<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:width="288dp" android:height="288dp" android:gravity="center"
        android:drawable="@drawable/violatv_launcher_foreground"/>
</layer-list>"""

private fun Element.elements(tag: String): List<Element> {
    val nodes = getElementsByTagName(tag)
    return List(nodes.length) { nodes.item(it) as Element }
}

// Morphe decodes values files lazily, so a directory listing misses styles.xml.
internal fun splashStyles(paths: List<String>, patch: (String) -> Boolean): List<String> {
    val changed = paths.filter { it.startsWith("res/values") && it.endsWith("/styles.xml") && patch(it) }
    check(changed.isNotEmpty()) { "Missing Theme.Twitch.Splash" }
    return changed.sorted()
}

internal fun splashTheme(resources: Element): Boolean {
    val styles = resources.elements("style").filter { it.getAttribute("name") == "Theme.Twitch.Splash" }
    for (style in styles) {
        val items = style.elements("item")
        fun item(name: String) = checkNotNull(items.singleOrNull { it.getAttribute("name") == name }) {
            "Expected one $name in Theme.Twitch.Splash"
        }
        item("windowSplashScreenAnimatedIcon").textContent = "@drawable/violatv_splash"
        item("windowSplashScreenBackground").textContent = SPLASH_BACKGROUND
    }
    return styles.isNotEmpty()
}

internal fun splashOverlay(layout: Element) {
    val overlay = checkNotNull(layout.elements("FrameLayout").singleOrNull {
        it.getAttribute("android:id").endsWith("/splash_overlay")
    }) { "Missing splash_overlay in viewer_landing" }
    val mark = checkNotNull(overlay.elements("ImageView").singleOrNull {
        it.getAttribute("android:id").endsWith("/splash_glitch")
    }) { "Missing splash_glitch in splash_overlay" }
    mark.setAttribute("android:src", "@drawable/violatv_splash_mark")
    overlay.setAttribute("android:background", SPLASH_BACKGROUND)
    for (gradient in overlay.elements("tv.twitch.android.feature.viewer.landing.SplashGradientView")) {
        gradient.setAttribute("android:layout_width", "0dp")
        gradient.setAttribute("android:layout_height", "0dp")
        gradient.setAttribute("android:visibility", "gone")
    }
}

/**
 * Feature B7. The launcher shows the app by its label (Twitch's `app_name`, "Twitch") and its icon; this
 * patch names it as the option says ("ViolaTV" by default) and, unless turned off, gives it ViolaTV's icon (Prism V) as
 * an adaptive icon (with a themed layer), on the launcher and on the launch screen. Twitch's own string and icon
 * files stay, so nothing else that uses them changes. Best with "Separate app", so the official Twitch keeps its own name and icon beside it.
 */
@Suppress("unused")
val appNamePatch = resourcePatch(
    name = Group.APP_NAME.patchName,
    description = Group.APP_NAME.description,
    default = Registry.appName.defaultOn,
) {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch)

    val appName by stringOption(
        key = "appName",
        default = "ViolaTV",
        title = "App name",
        description = "The name under the app's icon.",
        required = true,
    ) { value -> !value.isNullOrBlank() }
    val icon by booleanOption(
        key = "icon",
        default = true,
        title = "ViolaTV's icon",
        description = "Gives the app ViolaTV's icon instead of Twitch's.",
    )

    execute {
        val name = appName!!.trim()
        document("res/values/strings.xml").use { strings ->
            val nodes = strings.getElementsByTagName("string")
            val label = (0 until nodes.length).map { nodes.item(it) as Element }.singleOrNull { it.getAttribute("name") == "app_name" }
                ?: throw IllegalStateException("Twitch's strings have no single app_name")
            // aapt reads a leading @ or ? as a reference, and \ ' " as escapes.
            label.textContent = name.replace("\\", "\\\\").replace("'", "\\'").replace("\"", "\\\"").replace(Regex("^([@?])"), "\\\\$1")
            Ledger.record(Injection(Registry.appName.id, "Resource", "string/app_name: $name"))
        }
        if (icon != false) {
            for (layer in listOf("foreground", "background", "monochrome")) {
                get("res/drawable").resolve("violatv_launcher_$layer.xml").writeText(iconLayer(layer))
            }
            get("res/mipmap-anydpi-v26").apply { mkdirs() }.resolve("violatv_launcher.xml").writeText(ADAPTIVE)
            // Target the theme itself. Android 12+ resolves a different, animated background_splash.
            fun record(change: String) = Ledger.record(Injection(Registry.appName.id, "Resource", change))
            for ((drawable, xml) in mapOf("violatv_splash" to SPLASH, "violatv_splash_mark" to SPLASH_MARK)) {
                get("res/drawable").resolve("$drawable.xml").writeText(xml)
                record("drawable/$drawable: @drawable/violatv_launcher_foreground")
            }
            splashStyles(listDecodableFiles()) { path ->
                get(path).readText().contains("Theme.Twitch.Splash") && document(path).use { styles ->
                    splashTheme(styles.documentElement)
                }
            }.forEach { record("$it Theme.Twitch.Splash: @drawable/violatv_splash on $SPLASH_BACKGROUND") }
            if (get("res/drawable/splash_twitch_wordmark.xml").exists()) {
                get("res/drawable/splash_twitch_wordmark.xml").writeText(EMPTY_DRAWABLE)
                Ledger.record(Injection(Registry.appName.id, "Resource", "drawable/splash_twitch_wordmark: cleared"))
            }
            document("res/layout/viewer_landing.xml").use { landing ->
                splashOverlay(landing.documentElement)
                record("layout/viewer_landing: splash_glitch -> @drawable/violatv_splash_mark on $SPLASH_BACKGROUND, gradient hidden")
            }
            document("AndroidManifest.xml").use { manifest ->
                val application = manifest.getElementsByTagName("application").item(0) as Element
                for (attribute in listOf("android:icon", "android:roundIcon")) {
                    val old = application.getAttribute(attribute).ifEmpty { "None" }
                    application.setAttribute(attribute, LAUNCHER)
                    // Gate G9 matches this against the manifest, where a reference reads as the resource's name.
                    Ledger.record(Injection(Registry.appName.id, "Manifest", "application@$attribute: $old -> $LAUNCHER"))
                }
            }
        }
    }
}
