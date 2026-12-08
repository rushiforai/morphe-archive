package app.czyeru.patches.simpletimetracker

import app.czyeru.patches.shared.Constants.COMPATIBILITY_SIMPLE_TIME_TRACKER
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import java.io.File

/**
 * Widget colors that the providers and their bitmap views read with getColor, overridden on Android 12+.
 * Widgets stay dark in both app themes, so these are dark tones with light content.
 */
private val WIDGET_COLORS = mapOf(
    "widget_universal_background_color" to "system_neutral2_900",
    "widget_universal_empty_color" to "system_accent1_100",
)

private fun ensureResources(file: File) {
    if (file.exists()) return
    file.parentFile.mkdirs()
    file.writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n")
}

@Suppress("unused")
val widgetMaterialYouPatch = resourcePatch(
    name = "Material You widgets",
    description = "Wallpaper colors and the launcher's corner radius for the home screen widgets on Android 12+.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    execute {
        fun requireStock(path: String, tag: String, name: String) = document(path).use { doc ->
            val nodes = doc.getElementsByTagName(tag)
            if ((0 until nodes.length).none { (nodes.item(it) as Element).getAttribute("name") == name }) {
                throw PatchException("$tag $name not found in $path.")
            }
        }
        WIDGET_COLORS.keys.forEach { requireStock("res/values/colors.xml", "color", it) }
        requireStock("res/values/dimens.xml", "dimen", "widget_universal_corner_radius")
        if (!get("res/drawable/bg_widget_timer.xml", false).exists()) {
            throw PatchException("res/drawable/bg_widget_timer.xml not found.")
        }

        ensureResources(get("res/values-v31/colors.xml"))
        document("res/values-v31/colors.xml").use { doc ->
            WIDGET_COLORS.forEach { (name, system) ->
                doc.documentElement.appendChild(doc.createElement("color").apply {
                    setAttribute("name", name)
                    textContent = "@android:color/$system"
                })
            }
        }

        ensureResources(get("res/values-v31/dimens.xml"))
        document("res/values-v31/dimens.xml").use { doc ->
            doc.documentElement.appendChild(doc.createElement("dimen").apply {
                setAttribute("name", "widget_universal_corner_radius")
                textContent = "@android:dimen/system_app_widget_background_radius"
            })
        }

        // Timer chips and grid arrows: stock is 70% black, here 85% of a dark accent tone.
        get("res/color-v31/morphe_widget_chip.xml").apply {
            parentFile.mkdirs()
            writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <selector xmlns:android="http://schemas.android.com/apk/res/android">
                    <item android:alpha="0.85" android:color="@android:color/system_accent2_800" />
                </selector>
                """.trimIndent() + "\n"
            )
        }
        get("res/drawable-v31/bg_widget_timer.xml").apply {
            parentFile.mkdirs()
            writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
                    <corners android:radius="@dimen/record_type_card_corner_radius" />
                    <solid android:color="@color/morphe_widget_chip" />
                </shape>
                """.trimIndent() + "\n"
            )
        }
    }
}
