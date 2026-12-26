package app.morphe.patches.moovit

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.shared.Constants.COMPATIBILITY_MOOVIT
import app.morphe.util.inputStreamFromBundledResource

val moovitBranding = patch(
    name = "Branding",
    description = "Customize the app name, launcher icons and splash screen independently.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    val changeName by booleanOption(
        key = "changeAppName", default = true, title = "Change app name",
        description = "Use the custom name in the launcher.",
    )
    val changeIcon by booleanOption(
        key = "changeAppIcon", default = true, title = "Change app icon",
        description = "Use the blue and teal pin on black for standard, round and adaptive icons.",
    )
    val changeSplash by booleanOption(
        key = "changeSplashScreen", default = true, title = "Change splash screen",
        description = "Show the Morphe pin and white Moovit logo on black in light and dark mode.",
    )
    val label by stringOption(
        key = "appName", default = "Moovit Morphe", title = "Custom app name",
        description = "Used only when Change app name is enabled.",
    )
    execute {
        if (changeName == true) {
            val name = label.orEmpty().trim()
            require(name.isNotEmpty()) { "App name cannot be empty" }
            resourceXml("AndroidManifest.xml").use {
                it.elements("application").single().setAttribute("android:label", name)
            }
        }

        if (changeSplash == true) {
            // Only change the launch themes. Moovit uses orange_50 throughout the app.
            resourceXml("res/values/styles.xml").use { styles ->
                for (mode in listOf("Light", "Dark")) {
                    val theme = styles.elements("style").single { it.attribute("name") == "${mode}SplashTheme.Moovit" }
                    theme.children("item").single {
                        it.attribute("name") == "windowSplashScreenBackground"
                    }.text = "#000000"
                }
            }
            val gradient = resourceFile("res/color/morphe_splash_pin.xml", copy = false)
            gradient.parentFile.mkdirs()
            gradient.writeText(
                """
                <gradient xmlns:android="http://schemas.android.com/apk/res/android"
                    android:startX="108" android:startY="155" android:startColor="#1C50A8"
                    android:endX="180" android:endY="83" android:endColor="#04BFC1" />
                """.trimIndent(),
            )
            // Each group clips a solid fill to the original artwork in the 288 dp viewport.
            resourceXml("res/drawable/img_launcher.xml").use { vector ->
                val fills = vector.elements("group").map { it.children("path").single() }.toList()
                check(fills.size == 3) { "Unexpected Moovit splash artwork" }
                val (pin, face, wordmark) = fills
                pin.setAttribute("android:fillColor", "@color/morphe_splash_pin")
                face.setAttribute("android:fillColor", "#000000")
                wordmark.setAttribute("android:fillColor", "#FFFFFF")
            }

        }

        if (changeIcon == true) {
            for ((density, scale) in mapOf("mdpi" to 2, "hdpi" to 3, "xhdpi" to 4, "xxhdpi" to 6, "xxxhdpi" to 8)) {
                val variants = mapOf(
                    "" to "square-${24 * scale}", "_round" to "round-${24 * scale}",
                    "_foreground" to "adaptive-${54 * scale}", "_background" to "background-${54 * scale}",
                )
                for ((suffix, asset) in variants) {
                    val file = resourceFile("res/mipmap-$density-v4/ic_launcher$suffix.png", copy = false)
                    file.parentFile.mkdirs()
                    checkNotNull(inputStreamFromBundledResource("moovit/launcher", "$asset.png")).use { input ->
                        file.outputStream().use(input::copyTo)
                    }
                }
            }
        }
    }
}
