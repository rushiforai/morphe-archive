package app.ra1nify.f4t.twitter

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.util.inputStreamFromBundledResource
import app.ra1nify.f4t.shared.TWITTER

private const val IDENTITY_MANIFEST = "AndroidManifest.xml"
private const val STYLES_XML = "res/values/styles.xml"
private const val MAIN_ACTIVITY_NAME = "com.x.android.main.MainActivity"
private const val ICON_RESOURCE = "@mipmap/harpy_icon"
private const val SPLASH_BG_COLOR = "#ff00030f"
private const val APP_LABEL = "Harpy"
private val ICON_DENSITIES = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")

/**
 * Gives the patched X app the Harpy identity: launcher icon (adaptive with monochrome
 * layer, rendered from bundled PNGs) and app name.
 */
@Suppress("unused")
val harpyIdentityPatch = patch(
    name = "Harpy Identity",
    description = "Swaps the stock app icon and launcher label for the Harpy identity: bundled " +
        "PNG layers (foreground/monochrome/background) staged into mipmap resources, an " +
        "adaptive-icon descriptor added, and AndroidManifest application icon, roundIcon " +
        "and label pointed at the Harpy values.",
    default = false,
) {
    compatibleWith(TWITTER)
    dependsOn(harpyTimelinePatch)

    execute {
        installIconResources()
        val splashThemeName = installManifestIdentity()
        installSplashTheme(splashThemeName)
    }
}

private fun installIconResources() {
    for (density in ICON_DENSITIES) {
        for (role in listOf("foreground", "monochrome", "background")) {
            val sourceName = "harpy_icon_${role}_${density}.png"
            val bytes = inputStreamFromBundledResource("harpy_icon", sourceName)
                ?.use { it.readBytes() }
                ?: throw PatchException(
                    "bundled icon resource \"harpy_icon/$sourceName\" is missing from the patch bundle"
                )
            val destination = resourceFile("res/mipmap-$density/harpy_icon_$role.png", false)
            destination.parentFile?.mkdirs()
            destination.writeBytes(bytes)
            if (!destination.isFile || destination.length() != bytes.size.toLong()) {
                throw PatchException(
                    "failed to stage icon layer \"$sourceName\" " +
                        "(staged ${destination.length()} of ${bytes.size} bytes)"
                )
            }
        }
    }

    val iconFile = resourceFile("res/mipmap-anydpi-v26/harpy_icon.xml", false)
    iconFile.parentFile?.mkdirs()
    iconFile.writeText(
        """
        <?xml version="1.0" encoding="utf-8"?>
        <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
            <background android:drawable="@mipmap/harpy_icon_background" />
            <foreground android:drawable="@mipmap/harpy_icon_foreground" />
            <monochrome android:drawable="@mipmap/harpy_icon_monochrome" />
        </adaptive-icon>
        """.trimIndent() + "\n"
    )
    println("[twitter] Harpy icon resources staged (${ICON_DENSITIES.size} densities + adaptive xml)")
}

private fun installManifestIdentity(): String {
    var splashThemeName: String? = null
    resourceXml(IDENTITY_MANIFEST).use { manifest ->
        val root = manifest.root
        if (root.tag != "manifest") {
            throw PatchException(
                "$IDENTITY_MANIFEST has root element \"${root.tag}\", expected \"manifest\""
            )
        }
        val application = manifest.elements("application").firstOrNull()
            ?: throw PatchException("$IDENTITY_MANIFEST declares no <application> element")
        application.setAttribute("android:icon", ICON_RESOURCE)
        application.setAttribute("android:roundIcon", ICON_RESOURCE)
        application.setAttribute("android:label", APP_LABEL)
        println("[twitter] manifest: application icon/roundIcon=$ICON_RESOURCE label=$APP_LABEL")

        val mainActivities = application.elements("activity").filter {
            it.attribute("android:name") == MAIN_ACTIVITY_NAME
        }.toList()
        if (mainActivities.size != 1) {
            throw PatchException(
                "found ${mainActivities.size} $MAIN_ACTIVITY_NAME declaration(s) in " +
                    "$IDENTITY_MANIFEST, expected exactly 1"
            )
        }
        val themeAttr = mainActivities.single().attribute("android:theme")
            ?: throw PatchException("$MAIN_ACTIVITY_NAME declares no android:theme attribute")
        if (!themeAttr.startsWith("@style/")) {
            throw PatchException(
                "$MAIN_ACTIVITY_NAME android:theme=\"$themeAttr\" is not a @style/ reference"
            )
        }
        splashThemeName = themeAttr.removePrefix("@style/")
    }
    return splashThemeName!!
}

/**
 * Replaces the stock MainActivity splash theme attributes with Harpy's deep crow background
 * (#00030F) and adaptive Harpy icon, plus a dark windowBackground fallback for API 28-30.
 */
private fun installSplashTheme(styleName: String) {
    resourceXml(STYLES_XML).use { styles ->
        val matchingStyles = styles.elements("style").filter {
            it.attribute("name") == styleName
        }.toList()
        if (matchingStyles.size != 1) {
            throw PatchException(
                "found ${matchingStyles.size} <style name=\"$styleName\"> in $STYLES_XML, " +
                    "expected exactly 1"
            )
        }
        val style = matchingStyles.single()
        val updates = mapOf(
            "windowSplashScreenBackground" to SPLASH_BG_COLOR,
            "windowSplashScreenAnimatedIcon" to ICON_RESOURCE,
            "android:windowBackground" to SPLASH_BG_COLOR,
        )
        for ((itemName, itemValue) in updates) {
            val existing = style.elements("item").firstOrNull {
                it.attribute("name") == itemName
            }
            if (existing != null) {
                existing.text = itemValue
            } else {
                style.appendChild("item") {
                    setAttribute("name", itemName)
                    text = itemValue
                }
            }
        }
        println("[twitter] styles: updated $styleName splash bg=$SPLASH_BG_COLOR icon=$ICON_RESOURCE")
    }
}
