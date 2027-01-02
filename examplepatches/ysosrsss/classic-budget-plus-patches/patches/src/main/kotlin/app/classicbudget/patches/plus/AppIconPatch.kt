package app.classicbudget.patches.plus

import app.classicbudget.patches.shared.Constants.COMPATIBILITY_YNAB_CLASSIC
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// The original icon is one finished picture (a 152 px square in a 192 px image). Android 8+ puts such an icon, made
// small, on a white tile. Here the same picture, taken from the user's own APK, is the foreground of an adaptive icon,
// and the layer behind it goes on with its gradient and its ribbon to the edge of any launcher shape.
private const val ICON = "cb_app_icon"
private const val ORIGINAL = "ic_launcher"

// On a layer of 108 units the square is 59 wide: 0.388 for a pixel of the picture, which starts at 16.737. A percentage,
// because launchers draw the layers in many sizes and an inset in dp stays the same in all of them.
private const val INSET = "15.497%"
private const val START = 16.737
private const val PIXEL = 0.38816

/**
 * The picture's gradient and ribbon, both measured on it, from edge to edge. A band for each unit (one step of colour)
 * instead of a gradient: a vector takes a gradient only from Android 7 and in a form not every resource compiler reads.
 * Each band goes down to the bottom, under the next ones, so no gap can show between them.
 */
private fun background(): String {
    val bands = (0 until 108).joinToString("\n") { top ->
        val y = (top + 0.5 - START) / PIXEL
        val (red, green, blue) = listOf(76.0 - 0.3855 * y, 203.96 - 0.3645 * y, 231.95 - 0.3486 * y)
            .map { Math.round(it).toInt().coerceIn(0, 255) }
        val color = "#" + listOf(red, green, blue).joinToString("") { it.toString(16).padStart(2, '0') }
        "    <path android:fillColor=\"$color\" android:pathData=\"M0,${top}h108V108H0z\" />"
    }
    return """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">
$bands
    <path android:fillColor="#F27132" android:pathData="M73.64,0L93.93,0L0,93.93L0,73.64z" />
</vector>"""
}

@Suppress("unused")
val appIconPatch = resourcePatch(
    name = "App icon without a white frame",
    description = "Makes the original icon fill the whole launcher tile on Android 8 and newer, instead of a small picture on a white background. " +
        "Without this patch the icon looks as in the original app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YNAB_CLASSIC)
    execute {
        get("res/drawable-v21/${ICON}_background.xml", false).apply {
            parentFile.mkdirs()
            writeText(background())
        }
        get("res/drawable-v21/${ICON}_foreground.xml", false).writeText("""
            <inset xmlns:android="http://schemas.android.com/apk/res/android" android:drawable="@drawable/${ICON}_picture"
                android:insetLeft="$INSET" android:insetTop="$INSET" android:insetRight="$INSET" android:insetBottom="$INSET" />
        """.trimIndent())
        get("res/mipmap-anydpi-v26/$ICON.xml", false).apply {
            parentFile.mkdirs()
            writeText("""
                <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
                    <background android:drawable="@drawable/${ICON}_background" />
                    <foreground android:drawable="@drawable/${ICON}_foreground" />
                </adaptive-icon>
            """.trimIndent())
        }
        // Android 5 to 7: the picture as it is.
        var found = false
        for (density in listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")) {
            for (folder in listOf("res/mipmap-$density", "res/mipmap-$density-v4")) {
                val picture = get("$folder/$ORIGINAL.png")
                if (!picture.exists()) continue
                picture.copyTo(get("$folder/$ICON.png", false), true)
                // The foreground is the largest picture on every screen: the xxhdpi one has other colours, and the
                // square would show on the background.
                if (density == "xxxhdpi") {
                    val target = get("res/drawable-nodpi/${ICON}_picture.png", false)
                    target.parentFile.mkdirs()
                    picture.copyTo(target, true)
                    found = true
                }
            }
        }
        require(found) { "The original app icon was not found" }
        document("AndroidManifest.xml").use { doc ->
            (doc.getElementsByTagName("application").item(0) as Element).setAttribute("android:icon", "@mipmap/$ICON")
        }
    }
}
