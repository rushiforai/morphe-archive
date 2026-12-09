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

/** Twitch's launcher foreground, as the launch screen's layer names it. */
private const val SPLASH_ICON = "@drawable/ic_launcher_foreground"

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
            // The launch screen (Theme.Twitch.Splash) draws background_splash, a layer that holds the launcher
            // icon's foreground; it gets ViolaTV's, so the app doesn't open with Twitch's mark.
            fun swapSplashIcon(path: String, required: Boolean) {
                if (!required && !get(path).exists()) return
                document(path).use { splash ->
                    val items = splash.getElementsByTagName("item")
                    val layers = (0 until items.length).map { items.item(it) as Element }.filter { it.getAttribute("android:drawable") == SPLASH_ICON }
                    val layer = layers.singleOrNull()
                        ?: if (required) throw IllegalStateException("$path holds ${layers.size} launcher foregrounds") else return@use
                    layer.setAttribute("android:drawable", "@drawable/violatv_launcher_foreground")
                    Ledger.record(Injection(Registry.appName.id, "Resource", "${path.removePrefix("res/").removeSuffix(".xml")}: $SPLASH_ICON -> @drawable/violatv_launcher_foreground"))
                }
            }
            swapSplashIcon("res/drawable/background_splash.xml", required = true)
            // Right after Android's launch screen, ViewerLandingActivity shows its own splash overlay (Twitch's
            // blue-teal gradient, Glitch mark, and bottom wordmark) until the landing screen draws; give it ViolaTV's
            // icon on obsidian and clear Twitch's gradient and wordmark so Twitch's branding never flashes after ViolaTV's.
            swapSplashIcon("res/drawable/splash_glitch.xml", required = false)
            if (get("res/drawable/splash_twitch_wordmark.xml").exists()) {
                get("res/drawable/splash_twitch_wordmark.xml").writeText(EMPTY_DRAWABLE)
                Ledger.record(Injection(Registry.appName.id, "Resource", "drawable/splash_twitch_wordmark: cleared"))
            }
            if (get("res/layout/viewer_landing.xml").exists()) {
                document("res/layout/viewer_landing.xml").use { landing ->
                    val frames = landing.getElementsByTagName("FrameLayout")
                    val overlay = (0 until frames.length).map { frames.item(it) as Element }
                        .singleOrNull { it.getAttribute("android:id").endsWith("/splash_overlay") }
                    val gradients = landing.getElementsByTagName("tv.twitch.android.feature.viewer.landing.SplashGradientView")
                    val gradient = (0 until gradients.length).map { gradients.item(it) as Element }.singleOrNull()
                    if (overlay != null && gradient != null) {
                        overlay.setAttribute("android:background", SPLASH_BACKGROUND)
                        gradient.setAttribute("android:layout_width", "0dp")
                        gradient.setAttribute("android:layout_height", "0dp")
                        gradient.setAttribute("android:visibility", "gone")
                        Ledger.record(Injection(Registry.appName.id, "Resource", "layout/viewer_landing: splash_overlay -> $SPLASH_BACKGROUND"))
                    }
                }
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
