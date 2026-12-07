package app.geotrivia.patches.theme

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.patch.resourcePatch
import java.util.Base64

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val MONOCHROME_ICON_PATH = "res/drawable-xxhdpi-v4/geotrivia_monochrome.png"
private val ADAPTIVE_ICONS = listOf(
    "res/mipmap-anydpi-v26/ic_launcher.xml",
    "res/mipmap-anydpi-v26/ic_launcher_round.xml",
)

// 216x216 alpha mask of the original Geotrivia foreground. The blue ocean
// and white eye backgrounds are transparent, so the launcher's Material You
// background (medium gray on the user's theme) shows through. Green land and
// the face stay opaque as the themed foreground symbol.
private val MONOCHROME_ICON_BASE64 =
        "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"

/**
 * Adds a new drawable containing an alpha-only silhouette of the real launcher
 * foreground and points the adaptive icon's monochrome layer at it. Themed
 * launchers tint the opaque pixels with their Material You colors; the
 * transparent eyes and smile show the launcher background through.
 */
@Suppress("unused")
val materialYouIconPatch = resourcePatch(
    name = "Material You icon",
    description = "Adds a monochrome alpha silhouette of the real Geotrivia launcher " +
        "artwork so Android 13+ can tint it with the Material You theme colors. " +
        "The normal colored icon is unchanged.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    execute {
        val icon = Base64.getDecoder().decode(MONOCHROME_ICON_BASE64)
        get(MONOCHROME_ICON_PATH, false).apply {
            parentFile?.mkdirs()
            writeBytes(icon)
        }

        ADAPTIVE_ICONS.forEach { path ->
            document(path).use { document ->
                val root = document.documentElement
                val existing = root.getElementsByTagName("monochrome")
                if (existing.length == 0) {
                    val monochrome = document.createElement("monochrome")
                    monochrome.setAttributeNS(
                        ANDROID_NS,
                        "android:drawable",
                        "@drawable/geotrivia_monochrome",
                    )
                    root.appendChild(monochrome)
                } else {
                    (existing.item(0) as org.w3c.dom.Element).setAttributeNS(
                        ANDROID_NS,
                        "android:drawable",
                        "@drawable/geotrivia_monochrome",
                    )
                }
            }
        }
    }
}
