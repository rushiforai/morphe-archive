package app.potify.patches.branding

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private fun Element.androidAttr(name: String): String =
    getAttributeNS(ANDROID_NAMESPACE, name)
        .ifBlank { getAttribute("android:$name") }
        .ifBlank { getAttribute(name) }

private fun Element.setAndroidAttr(name: String, value: String) {
    setAttributeNS(ANDROID_NAMESPACE, "android:$name", value)
}

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val APP_NAME = "Spotify"
private const val ORIGINAL_NAME = "Potify"

private const val POTIFY_ICON_COLOR = 0x1DB954

private fun potify(name: String, packageName: String) = Compatibility(
    name = name,
    packageName = packageName,
    apkFileType = ApkFileType.APK,
    appIconColor = POTIFY_ICON_COLOR,
    targets = listOf(AppTarget(version = null)), // Resources only: any Potify version.
)

private val potifyDev = potify("Potify", "app.potify.dev")
private val potifyLocal = potify("Potify (Local test)", "app.potify.local")
private val potifyAutomix = potify("Potify Mix Lab", "app.potify.automixlab")

private const val SPOTIFY_MARK_PATH = """M70.563,50.822C61.537,45.462 46.65,44.97 38.034,47.585C36.65,48.005 35.187,47.223 34.768,45.84C34.348,44.455 35.129,42.993 36.513,42.573C46.404,39.57 62.846,40.15 73.236,46.318C74.481,47.057 74.889,48.664 74.151,49.907C73.413,51.151 71.804,51.561 70.563,50.822ZM70.267,58.761C69.634,59.789 68.29,60.111 67.264,59.48C59.74,54.855 48.266,53.515 39.363,56.217C38.209,56.566 36.99,55.915 36.639,54.763C36.291,53.609 36.942,52.391 38.095,52.041C48.264,48.954 60.907,50.449 69.549,55.76C70.575,56.392 70.898,57.736 70.267,58.761ZM66.841,66.386C66.338,67.211 65.264,67.469 64.441,66.966C57.866,62.948 49.59,62.04 39.844,64.267C38.905,64.482 37.969,63.893 37.755,62.955C37.539,62.015 38.126,61.079 39.067,60.865C49.733,58.427 58.882,59.476 66.262,63.986C67.085,64.488 67.344,65.563 66.841,66.386ZM54,26C38.536,26 26,38.536 26,53.999C26,69.465 38.536,82 54,82C69.464,82 82,69.465 82,53.999C82,38.536 69.464,26 54,26L54,26Z"""

private val spotifyBackground = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="108dp"
        android:height="108dp"
        android:viewportWidth="108"
        android:viewportHeight="108">
        <path
            android:fillColor="#000000"
            android:pathData="M0,0h108v108h-108z" />
    </vector>
""".trimIndent() + "\n"

private val spotifyForeground = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="108dp"
        android:height="108dp"
        android:viewportWidth="108"
        android:viewportHeight="108">
        <path
            android:fillColor="#1DB954"
            android:pathData="$SPOTIFY_MARK_PATH" />
    </vector>
""".trimIndent() + "\n"

private val spotifyMonochrome = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="108dp"
        android:height="108dp"
        android:viewportWidth="108"
        android:viewportHeight="108">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="$SPOTIFY_MARK_PATH" />
    </vector>
""".trimIndent() + "\n"

/** Renames Potify to Spotify and replaces its default launcher and splash icons with the Spotify mark. */
@Suppress("unused")
val spotifyBrandingPatch = resourcePatch(
    name = "Spotify branding",
    description = "Renames Potify to Spotify and replaces the default launcher, monochrome (themed), and splash icons with the Spotify mark.",
    default = true,
) {
    compatibleWith(potifyDev, potifyLocal, potifyAutomix)

    execute {
        check(get("res/drawable/ic_launcher_monochrome.xml").exists()) {
            "This APK is not Potify (res/drawable/ic_launcher_monochrome.xml was not found)"
        }

        // Update AndroidManifest.xml labels
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: error("Potify manifest has no application element")
            application.setAttributeNS(ANDROID_NAMESPACE, "android:label", APP_NAME)
            application.setAttributeNS(ANDROID_NAMESPACE, "android:icon", "@mipmap/ic_launcher_spotify")
            application.setAttributeNS(ANDROID_NAMESPACE, "android:roundIcon", "@mipmap/ic_launcher_spotify")

            val aliases = manifest.getElementsByTagName("activity-alias")
            (0 until aliases.length)
                .mapNotNull { aliases.item(it) as? Element }
                .forEach { alias ->
                    val aliasName = alias.androidAttr("name")
                    if (alias.hasAttributeNS(ANDROID_NAMESPACE, "label") ||
                        alias.hasAttribute("android:label") ||
                        alias.hasAttribute("label")
                    ) {
                        alias.setAndroidAttr("label", APP_NAME)
                    }
                    when {
                        aliasName.endsWith(".LauncherSpotify") -> {
                            alias.setAndroidAttr("enabled", "true")
                            alias.setAndroidAttr("icon", "@mipmap/ic_launcher_spotify")
                            alias.setAndroidAttr("roundIcon", "@mipmap/ic_launcher_spotify")
                            println("[SpotifyBrandingPatch] Enabled alias: $aliasName")
                        }
                        aliasName.contains(".Launcher") -> {
                            alias.setAndroidAttr("enabled", "false")
                            alias.setAndroidAttr("icon", "@mipmap/ic_launcher_spotify")
                            alias.setAndroidAttr("roundIcon", "@mipmap/ic_launcher_spotify")
                            println("[SpotifyBrandingPatch] Disabled alias: $aliasName")
                        }
                    }
                }
        }

        // Update app_name and restart prompt in strings.xml
        val renamedStrings = setOf("app_name", "restart_app_icon_message")
        val stringElementPattern = Regex(
            """<string\b(?=[^>]*\bname\s*=\s*["'](?:${renamedStrings.joinToString("|")})["'])[^>]*>""",
        )
        listDecodableFiles("res/values*/strings.xml").forEach { path ->
            if (!stringElementPattern.containsMatchIn(get(path).readText())) return@forEach

            document(path).use { strings ->
                val resources = strings.getElementsByTagName("string")
                (0 until resources.length)
                    .mapNotNull { resources.item(it) as? Element }
                    .filter { it.getAttribute("name") in renamedStrings }
                    .forEach { it.textContent = it.textContent.replace(ORIGINAL_NAME, APP_NAME) }
            }
        }

        fun replaceIfExists(path: String, content: String) {
            val file = get(path)
            if (file.exists()) {
                file.writeText(content)
                println("[SpotifyBrandingPatch] Replaced: $path")
            } else {
                println("[SpotifyBrandingPatch] Missing (skipped): $path")
            }
        }

        // Replace default adaptive icon layers + Android 12+ splash icon
        replaceIfExists("res/drawable/ic_launcher_background.xml", spotifyBackground)
        replaceIfExists("res/drawable/ic_launcher_foreground.xml", spotifyForeground)
        replaceIfExists("res/drawable/ic_launcher_monochrome.xml", spotifyMonochrome)
        replaceIfExists("res/drawable/splash_icon.xml", spotifyForeground)

        // Point Christmas alias mipmap directly at the replaced Spotify adaptive icon layers
        val spotifyAdaptiveIcon = """
            <?xml version="1.0" encoding="utf-8"?>
            <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
                <background android:drawable="@drawable/ic_launcher_background" />
                <foreground android:drawable="@drawable/ic_launcher_foreground" />
                <monochrome android:drawable="@drawable/ic_launcher_monochrome" />
            </adaptive-icon>
        """.trimIndent()
        listOf(
            "res/mipmap-anydpi-v26/ic_launcher.xml",
            "res/mipmap-anydpi-v26/ic_launcher_round.xml",
            "res/mipmap-anydpi-v26/ic_launcher_spotify.xml",
            "res/mipmap-anydpi-v26/ic_launcher_christmas.xml",
            "res/mipmap-anydpi-v26/ic_launcher_green.xml",
            "res/mipmap-anydpi-v26/ic_launcher_og.xml",
            "res/mipmap-anydpi-v26/ic_launcher_minimalistic.xml",
            "res/mipmap-anydpi-v26/ic_launcher_apple_music.xml",
            "res/mipmap-anydpi-v26/ic_launcher_blue.xml",
            "res/mipmap-anydpi-v26/ic_launcher_dune.xml",
            "res/mipmap-anydpi-v26/ic_launcher_gta_vi.xml",
            "res/mipmap-anydpi-v26/ic_launcher_orange.xml",
            "res/mipmap-anydpi-v26/ic_launcher_pink.xml",
            "res/mipmap-anydpi-v26/ic_launcher_purple.xml",
        
        ).forEach { replaceIfExists(it, spotifyAdaptiveIcon) }
    }
}
