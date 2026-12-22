package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.settings.onChange
import app.reseam.patch.settings.section
import dev.syrup.tekelsilen.extension.bindings.UsageWidget
import dev.syrup.tekelsilen.vodafone.settings.OtherSettings
import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings
import dev.syrup.tekelsilen.vodafone.settings.WidgetSettings

private const val NAME = "tekel_silen_widget"
private const val ANDROID = """xmlns:android="http://schemas.android.com/apk/res/android""""

private val IDS = listOf(NAME, "${NAME}_rows", "${NAME}_title", "${NAME}_updated", "${NAME}_empty",
    "${NAME}_icon", "${NAME}_name", "${NAME}_amount", "${NAME}_bar", "${NAME}_bar_low")

/** Texts of the widget picker and the widget, which Android shows in the phone's language. */
private val STRINGS = mapOf(
    "${NAME}_label" to ("Remaining usage" to "Kalan kullanım"),
    "${NAME}_title" to ("Remaining usage" to "Kalan kullanım"),
    "${NAME}_description" to ("What is left of your tariff and packages" to "Tarifenden ve paketlerinden kalanlar"),
    "${NAME}_large_description" to ("All of your tariff and packages" to "Tüm tarifen ve paketlerin"),
    "${NAME}_small_description" to ("What is left of your first usage" to "İlk kullanımından kalan"),
    "${NAME}_internet" to ("Internet" to "İnternet"),
    "${NAME}_minutes" to ("Minutes" to "Dakika"),
    "${NAME}_internet_add_on" to ("Internet - Add-on" to "İnternet - Ek paket"),
    "${NAME}_minutes_add_on" to ("Minutes - Add-on" to "Dakika - Ek paket"),
    "${NAME}_empty" to ("Open the app to load your usage." to "Kullanımını yüklemek için uygulamayı aç."),
)

// The layouts set no style: the engine leaves out the index Android finds it by, so each view is set up in full.
// Colors in them are for the picker's preview; the extension sets the phone's colors when it draws.

/** The list widget: the app's icon, a title and the time of the usages, then rows that share the height. */
private val WIDGET = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout $ANDROID
    android:id="@id/$NAME"
    android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="vertical" android:padding="16dp"
    android:background="@xml/${NAME}_light">
    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content"
        android:orientation="horizontal" android:gravity="center_vertical">
        <ImageView android:id="@id/${NAME}_icon"
            android:layout_width="20dp" android:layout_height="20dp" android:layout_marginEnd="8dp" />
        <TextView android:id="@id/${NAME}_title"
            android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1"
            android:text="@string/${NAME}_title" android:textSize="14sp" android:textStyle="bold"
            android:textColor="#1F1F1F" android:maxLines="1" android:ellipsize="end" />
        <TextView android:id="@id/${NAME}_updated"
            android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:layout_marginStart="8dp" android:textSize="11sp" android:textColor="#5F6368" />
    </LinearLayout>
    <LinearLayout android:id="@id/${NAME}_rows"
        android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
        android:layout_marginTop="4dp" android:orientation="vertical" />
    <TextView android:id="@id/${NAME}_empty"
        android:layout_width="match_parent" android:layout_height="wrap_content"
        android:text="@string/${NAME}_empty" android:textSize="13sp" android:textColor="#5F6368" />
</LinearLayout>
"""

/** A row of the list: name and amount over a bar. Rows share the height of the list. */
private val ROW = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout $ANDROID
    android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
    android:orientation="vertical" android:gravity="center_vertical">
    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content"
        android:orientation="horizontal">
        <TextView android:id="@id/${NAME}_name"
            android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1"
            android:textSize="13sp" android:textStyle="bold" android:maxLines="1" android:ellipsize="end" />
        <TextView android:id="@id/${NAME}_amount"
            android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:layout_marginStart="8dp" android:textSize="13sp" />
    </LinearLayout>
    ${bar("${NAME}_bar", "${NAME}_bar", "match_parent", "6dp", visible = true, tint = NORMAL)}
    ${bar("${NAME}_bar_low", "${NAME}_bar", "match_parent", "6dp", visible = false, tint = LOW)}
</LinearLayout>
"""

/** The small widget: the name, then a ring of what is left with the amount inside it. */
private val SMALL = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout $ANDROID
    android:id="@id/$NAME"
    android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="vertical" android:gravity="center" android:padding="8dp"
    android:background="@xml/${NAME}_light">
    <TextView android:id="@id/${NAME}_name"
        android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginBottom="4dp"
        android:gravity="center" android:text="@string/${NAME}_title" android:textColor="#5F6368"
        android:textSize="11sp" android:textStyle="bold" android:maxLines="1" android:ellipsize="end" />
    <FrameLayout android:layout_width="56dp" android:layout_height="56dp">
        ${bar("${NAME}_bar", "${NAME}_ring", "56dp", "56dp", visible = true)}
        ${bar("${NAME}_bar_low", "${NAME}_ring_low", "56dp", "56dp", visible = false)}
        <TextView android:id="@id/${NAME}_amount"
            android:layout_width="match_parent" android:layout_height="match_parent"
            android:padding="10dp" android:gravity="center" android:maxLines="1"
            android:text="2.4 GB" android:textColor="#1F1F1F" android:textStyle="bold"
            android:autoSizeTextType="uniform" android:autoSizeMinTextSize="8sp"
            android:autoSizeMaxTextSize="14sp" />
    </FrameLayout>
</LinearLayout>
"""

/**
 * A bar, or a ring. A bar's picture is a gray to white gradient that its color is multiplied with, so it
 * fades from a darker shade into the color, as the app's bars do, whatever the color.
 */
private fun bar(id: String, drawable: String, width: String, height: String, visible: Boolean,
    tint: String? = null) =
    """<ProgressBar android:id="@id/$id" android:layout_width="$width" android:layout_height="$height"
        ${tint?.let { "android:progressTint=\"$it\" android:progressTintMode=\"multiply\"" } ?: ""}
        android:layout_marginTop="${if (tint != null) "6dp" else "0dp"}" android:max="1000"
        android:progress="${if (visible) 400 else 0}" android:indeterminate="false"
        android:indeterminateOnly="false" android:progressDrawable="@xml/$drawable"
        android:visibility="${if (visible) "visible" else "gone"}" />"""

private fun background(color: String) = """<?xml version="1.0" encoding="utf-8"?>
<shape $ANDROID android:shape="rectangle">
    <solid android:color="$color" />
    <corners android:radius="24dp" />
</shape>
"""

/**
 * The colors of the widget on Android 12 and later, from the wallpaper, for the day and the night. The home
 * screen looks them up when it shows the widget, so they follow a new wallpaper or theme at once.
 */
private val COLORS = mapOf(
    "background" to ("system_neutral1_50" to "system_neutral1_800"),
    "text" to ("system_neutral1_900" to "system_neutral1_50"),
    "secondary" to ("system_neutral2_700" to "system_neutral2_200"),
    "track" to ("system_accent1_200" to "system_neutral2_600"),
    "bar" to ("system_accent1_600" to "system_accent1_200"),
)

/** The track shows under both bars; the extension tints both to the phone's colors on Android 12 and later. */
private const val TRACK = "#59808080"
private const val NORMAL = "#80868B"
private const val LOW = "#E60000"

/** A bar like the app's: 6dp tall with round ends, which the fill keeps as it grows. */
private val BAR = """<?xml version="1.0" encoding="utf-8"?>
<layer-list $ANDROID>
    <item android:id="@android:id/background">
        <shape android:shape="rectangle"><corners android:radius="3dp" /><solid android:color="$TRACK" /></shape>
    </item>
    <item android:id="@android:id/progress">
        <scale android:scaleWidth="100%" android:scaleGravity="left|center_vertical">
            <shape android:shape="rectangle">
                <corners android:radius="3dp" />
                <gradient android:angle="0" android:startColor="#A8A8A8" android:endColor="#FFFFFF" />
            </shape>
        </scale>
    </item>
</layer-list>
"""

private fun ringDrawable(color: String) = """<?xml version="1.0" encoding="utf-8"?>
<layer-list $ANDROID>
    <item android:id="@android:id/background">
        <shape android:shape="ring" android:innerRadiusRatio="2.6" android:thicknessRatio="10"
            android:useLevel="false"><solid android:color="$TRACK" /></shape>
    </item>
    <item android:id="@android:id/progress">
        <rotate android:fromDegrees="270" android:toDegrees="270" android:pivotX="50%" android:pivotY="50%">
            <shape android:shape="ring" android:innerRadiusRatio="2.6" android:thicknessRatio="10"
                android:useLevel="true"><solid android:color="$color" /></shape>
        </rotate>
    </item>
</layer-list>
"""

/** A usage in the picker's previews: name, amounts in full and short, and the share left. */
private class Sample(val name: String, val full: String, val short: String, val left: Int)

private val SAMPLES = listOf(
    Sample("@string/${NAME}_internet", "24.6 GB / 60 GB", "24.6 GB", 410),
    Sample("@string/${NAME}_minutes", "750 DK / 1000 DK", "750 DK", 750),
    Sample("SMS", "40 SMS / 250 SMS", "40 SMS", 160),
    Sample("@string/${NAME}_internet_add_on", "5 GB / 10 GB", "5 GB", 500),
    Sample("@string/${NAME}_minutes_add_on", "100 DK / 100 DK", "100 DK", 1000),
)

/** The sample of a share left, red when little is, as the widget shows it. */
private fun sampleBar(left: Int, ring: Boolean): String {
    val low = left < 200
    val picture = if (ring) "${NAME}_ring${if (low) "_low" else ""}" else "${NAME}_bar"
    val size = if (ring) "android:layout_width=\"56dp\" android:layout_height=\"56dp\""
    else "android:layout_width=\"match_parent\" android:layout_height=\"6dp\" android:layout_marginTop=\"6dp\""
    val color = if (low) LOW else "@color/${NAME}_bar"
    val tint = when {
        ring && low -> ""
        ring -> "android:progressTint=\"$color\""
        else -> "android:progressTint=\"$color\" android:progressTintMode=\"multiply\""
    }
    return """<ProgressBar $size android:max="1000" android:progress="$left" android:indeterminate="false"
        android:indeterminateOnly="false" android:progressDrawable="@xml/$picture" $tint
        android:progressBackgroundTint="@color/${NAME}_track" />"""
}

/**
 * The picker's preview of a list widget, with sample usages in the phone's colors. The picker only shows
 * previews from Android 12 on, so they can use the colors of the wallpaper.
 */
private fun preview(rows: Int, short: Boolean, icon: String?): String {
    val iconView = icon?.let {
        """<ImageView android:layout_width="20dp" android:layout_height="20dp"
            android:layout_marginEnd="8dp" android:src="$it" />"""
    } ?: ""
    val time = if (short) "" else
        """<TextView android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:text="12:00" android:textSize="11sp" android:textColor="@color/${NAME}_secondary" />"""
    val sampleRows = SAMPLES.take(rows).joinToString("\n") { sampleRow(it, short) }
    return """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout $ANDROID
    android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="vertical" android:padding="16dp"
    android:background="@xml/${NAME}_light" android:backgroundTint="@color/${NAME}_background">
    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content"
        android:orientation="horizontal" android:gravity="center_vertical">
        $iconView
        <TextView android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1"
            android:text="@string/${NAME}_title" android:textSize="14sp" android:textStyle="bold"
            android:textColor="@color/${NAME}_text" android:maxLines="1" android:ellipsize="end" />
        $time
    </LinearLayout>
    <LinearLayout android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
        android:layout_marginTop="4dp" android:orientation="vertical">
$sampleRows
    </LinearLayout>
</LinearLayout>
"""
}

private fun sampleRow(sample: Sample, short: Boolean): String {
    val amount = if (short) sample.short else sample.full
    val bar = sampleBar(sample.left, ring = false)
    return """        <LinearLayout android:layout_width="match_parent" android:layout_height="0dp"
            android:layout_weight="1" android:orientation="vertical" android:gravity="center_vertical">
            <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content"
                android:orientation="horizontal">
                <TextView android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1"
                    android:text="${sample.name}" android:textSize="13sp" android:textStyle="bold"
                    android:textColor="@color/${NAME}_text" android:maxLines="1" android:ellipsize="end" />
                <TextView android:layout_width="wrap_content" android:layout_height="wrap_content"
                    android:layout_marginStart="8dp" android:text="$amount"
                    android:textSize="13sp" android:textColor="@color/${NAME}_secondary" />
            </LinearLayout>
            $bar
        </LinearLayout>"""
}

/** The picker's preview of the small widget. */
private val SMALL_PREVIEW = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout $ANDROID
    android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="vertical" android:gravity="center" android:padding="8dp"
    android:background="@xml/${NAME}_light" android:backgroundTint="@color/${NAME}_background">
    <TextView android:layout_width="match_parent" android:layout_height="wrap_content"
        android:layout_marginBottom="4dp" android:gravity="center" android:text="${SAMPLES[0].name}"
        android:textColor="@color/${NAME}_secondary" android:textSize="11sp" android:textStyle="bold"
        android:maxLines="1" android:ellipsize="end" />
    <FrameLayout android:layout_width="56dp" android:layout_height="56dp">
        ${sampleBar(SAMPLES[0].left, ring = true)}
        <TextView android:layout_width="match_parent" android:layout_height="match_parent"
            android:padding="10dp" android:gravity="center" android:maxLines="1"
            android:text="${SAMPLES[0].short}" android:textColor="@color/${NAME}_text" android:textStyle="bold"
            android:autoSizeTextType="uniform" android:autoSizeMinTextSize="8sp" android:autoSizeMaxTextSize="14sp" />
    </FrameLayout>
</LinearLayout>
"""

/** A size of the widget: its receiver class, its sizes in dp and cells, and its picker description. */
private class Size(val className: String, val name: String, val width: Int, val height: Int,
    val cellWidth: Int, val cellHeight: Int, val description: String, val preview: String)

/** Every size can be resized to any other, and changes layout to fit. */
private fun provider(size: Size) = """<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider $ANDROID
    android:minWidth="${size.width}dp" android:minHeight="${size.height}dp"
    android:minResizeWidth="40dp" android:minResizeHeight="40dp"
    android:targetCellWidth="${size.cellWidth}" android:targetCellHeight="${size.cellHeight}"
    android:resizeMode="horizontal|vertical" android:widgetCategory="home_screen"
    android:updatePeriodMillis="1800000"
    android:initialLayout="@layout/${if (size.cellWidth == 1) "${NAME}_small" else NAME}"
    android:previewLayout="@layout/${size.preview}"
    android:description="@string/${size.description}" />
"""

val usageWidget = patch(PatchStrings.usageWidget) {
    description(PatchStrings.usageWidgetDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionWidget, WidgetSettings.widgetInternet,
        WidgetSettings.widgetMinutes, WidgetSettings.widgetSms, WidgetSettings.widgetAddOns))

    execute {
        IDS.forEach { resources.addId(it) }
        STRINGS.forEach { (name, texts) ->
            resources.addString(name, texts.first)
            resources.add("string", name, texts.second, "tr")
        }
        // Not "drawable": the next free id of those is already used by pictures that are only in the split APKs.
        val pictures = mapOf(
            "${NAME}_light" to background("#FFFFFF"), "${NAME}_dark" to background("#202124"),
            "${NAME}_bar" to BAR,
            "${NAME}_ring" to ringDrawable(NORMAL), "${NAME}_ring_low" to ringDrawable(LOW),
        )
        COLORS.forEach { (name, colors) ->
            resources.add("color", "${NAME}_$name", "@android:color/${colors.first}")
            resources.add("color", "${NAME}_$name", "@android:color/${colors.second}", "night")
        }
        pictures.forEach { (name, xml) -> resources.addFile("xml", name, "res/xml/$name.xml", xml.toByteArray()) }
        resources.addFile("layout", NAME, "res/layout/$NAME.xml", WIDGET.toByteArray())
        resources.addFile("layout", "${NAME}_small", "res/layout/${NAME}_small.xml", SMALL.toByteArray())
        resources.addFile("layout", "${NAME}_row", "res/layout/${NAME}_row.xml", ROW.toByteArray())

        val sizes = listOf(
            Size(UsageWidget.xmlName(), "${NAME}_info", 180, 110, 4, 2, "${NAME}_description",
                "${NAME}_preview_wide"),
            Size("${UsageWidget.xmlName()}\$Small", "${NAME}_small_info", 40, 40, 1, 1, "${NAME}_small_description",
                "${NAME}_preview_small"),
            Size("${UsageWidget.xmlName()}\$Medium", "${NAME}_medium_info", 110, 110, 2, 2, "${NAME}_description",
                "${NAME}_preview_medium"),
            Size("${UsageWidget.xmlName()}\$Large", "${NAME}_large_info", 250, 250, 4, 4, "${NAME}_large_description",
                "${NAME}_preview_large"),
        )

        // The app's icon, by the name release builds keep for it, or none in the previews.
        val icon = "@mipmap/ic_launcher".takeIf { resources.id("mipmap", "ic_launcher") != null }
        val previews = mapOf(
            "${NAME}_preview_small" to SMALL_PREVIEW,
            "${NAME}_preview_medium" to preview(rows = 3, short = true, icon = icon),
            "${NAME}_preview_wide" to preview(rows = 3, short = false, icon = icon),
            "${NAME}_preview_large" to preview(rows = SAMPLES.size, short = false, icon = icon),
        )
        previews.forEach { (name, xml) -> resources.addFile("layout", name, "res/layout/$name.xml", xml.toByteArray()) }
        manifest.edit {
            val application = findByTag("application").single()
            for (size in sizes) {
                resources.addFile("xml", size.name, "res/xml/${size.name}.xml", provider(size).toByteArray())
                val receiver = XmlDocument.compile("""<receiver $ANDROID
    android:name="${size.className}" android:exported="false" android:label="@string/${NAME}_label">
    <intent-filter><action android:name="android.appwidget.action.APPWIDGET_UPDATE" /></intent-filter>
    <meta-data android:name="android.appwidget.provider" android:resource="@xml/${size.name}" />
</receiver>""").use { adopt(it.root) }
                application.appendChild(receiver)
                log.info("Usage widget: ${size.className} is a ${size.cellWidth}×${size.cellHeight} home screen widget.")
            }
        }

        // The usage colors, when that patch is in the app, color the widget too.
        for (setting in listOf(WidgetSettings.widgetInternet, WidgetSettings.widgetMinutes,
                WidgetSettings.widgetSms, WidgetSettings.widgetAddOns, OtherSettings.usageColors)) {
            onChange(setting) { UsageWidget.onSettingChanged(activity) }
        }

        // Saved whether or not the usages are also shown on the home screen.
        usageLoaded.after { UsageWidget.onLoaded(thisObject, param(0)) }
        log.info("Usage widget: ${usageLoaded.descriptor} saves the usages for the widget and redraws it.")
    }
}
