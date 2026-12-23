package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.settings.onChange
import app.reseam.patch.settings.section
import dev.syrup.tekelsilen.extension.bindings.UsageWidget
import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings
import dev.syrup.tekelsilen.vodafone.settings.WidgetSettings

/** The start of the names of what all widgets share. */
internal const val WIDGET_NAME = "tekel_silen_widget"
internal const val ANDROID = """xmlns:android="http://schemas.android.com/apk/res/android""""

private fun background(color: String) = """<?xml version="1.0" encoding="utf-8"?>
<shape $ANDROID android:shape="rectangle">
    <solid android:color="$color" />
    <corners android:radius="24dp" />
</shape>
"""

/**
 * The colors of the widgets on Android 12 and later, from the wallpaper, for the day and the night. The home
 * screen looks them up when it shows a widget, so they follow a new wallpaper or theme at once.
 */
private val COLORS = mapOf(
    "background" to ("system_neutral1_50" to "system_neutral1_800"),
    "text" to ("system_neutral1_900" to "system_neutral1_50"),
    "secondary" to ("system_neutral2_700" to "system_neutral2_200"),
    "track" to ("system_accent1_200" to "system_neutral2_600"),
    "bar" to ("system_accent1_600" to "system_accent1_200"),
)

/**
 * A background for each opacity that the setting offers, named after it. Widgets can only choose between
 * pictures: their color is looked up by the home screen, so the extension cannot make it see-through itself.
 */
private fun backgrounds(name: String, color: String) =
    (0..100 step WidgetSettings.OPACITY_STEP).associate { percent ->
        "${WIDGET_NAME}_${name}_$percent" to background(color.replace("#", "#%02X".format(percent * 255 / 100)))
    }

/** The backgrounds and colors that the widgets share, and the setting for how see-through they are. */
internal val widgetResources = patch {
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionWidget, WidgetSettings.widgetOpacity))

    execute {
        COLORS.forEach { (name, colors) ->
            resources.add("color", "${WIDGET_NAME}_$name", "@android:color/${colors.first}")
            resources.add("color", "${WIDGET_NAME}_$name", "@android:color/${colors.second}", "night")
        }
        // Not "drawable": the next free id of those is already used by pictures that are only in the split APKs.
        addXml("xml", mapOf("${WIDGET_NAME}_light" to background("#FFFFFF")) +
            backgrounds("light", "#FFFFFF") + backgrounds("dark", "#202124"))
        onChange(WidgetSettings.widgetOpacity) { UsageWidget.onOpacityChanged(activity) }
        log.info("Widgets: adds the colors of ${WIDGET_NAME} and its backgrounds, " +
            "which ${WidgetSettings.widgetOpacity.key} chooses between.")
    }
}

/** Adds texts by name, in English and Turkish. */
internal fun PatchRuntime.addTexts(texts: Map<String, Pair<String, String>>) =
    texts.forEach { (name, text) ->
        resources.addString(name, text.first)
        resources.add("string", name, text.second, "tr")
    }

/** Adds XML files by name, as resources of this type. */
internal fun PatchRuntime.addXml(type: String, files: Map<String, String>) =
    files.forEach { (name, xml) -> resources.addFile(type, name, "res/$type/$name.xml", xml.toByteArray()) }

/** Declares a widget with its class, the name of its description in "xml", and the name of its label. */
internal fun XmlDocument.addWidget(className: String, info: String, label: String) {
    val receiver = XmlDocument.compile("""<receiver $ANDROID
    android:name="$className" android:exported="false" android:label="@string/$label">
    <intent-filter><action android:name="android.appwidget.action.APPWIDGET_UPDATE" /></intent-filter>
    <meta-data android:name="android.appwidget.provider" android:resource="@xml/$info" />
</receiver>""").use { adopt(it.root) }
    findByTag("application").single().appendChild(receiver)
}
