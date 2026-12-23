package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.settings.onChange
import app.reseam.patch.settings.onView
import app.reseam.patch.settings.section
import app.reseam.patch.settings.shownWhile
import app.reseam.patch.settings.stored
import dev.syrup.tekelsilen.extension.bindings.AddOnSettings
import dev.syrup.tekelsilen.extension.bindings.UsageWidget
import dev.syrup.tekelsilen.extension.bindings.WidgetChoice
import dev.syrup.tekelsilen.vodafone.settings.OtherSettings
import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings
import dev.syrup.tekelsilen.vodafone.settings.WidgetSettings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val NAME = WIDGET_NAME

private val IDS = listOf(NAME, "${NAME}_rows", "${NAME}_title", "${NAME}_updated", "${NAME}_empty",
    "${NAME}_icon", "${NAME}_name", "${NAME}_amount", "${NAME}_bar", "${NAME}_bar_low",
    "${NAME}_ring_track", "${NAME}_ring", "${NAME}_ring_low", "${NAME}_unit")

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
    ${bar("${NAME}_bar", visible = true, tint = NORMAL)}
    ${bar("${NAME}_bar_low", visible = false, tint = LOW)}
</LinearLayout>
"""

/**
 * One usage: the name, then a ring of what is left with the amount inside it. The rings are images because
 * those shrink to fit a small cell, which a progress bar's picture does not.
 */
private val USAGE = """<TextView android:id="@id/${NAME}_name"
        android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginBottom="2dp"
        android:gravity="center" android:text="@string/${NAME}_title" android:textColor="#5F6368"
        android:textSize="11sp" android:textStyle="bold" android:maxLines="1" android:ellipsize="end" />
    <RelativeLayout android:layout_width="wrap_content" android:layout_height="wrap_content">
        ${ring("${NAME}_ring_track")}
        ${ring("${NAME}_ring")}
        ${ring("${NAME}_ring_low", visible = false)}
        <TextView android:id="@id/${NAME}_amount"
            $ON_RING
            android:padding="9dp" android:gravity="center" android:maxLines="1"
            android:text="2.4 GB" android:textColor="#1F1F1F" android:textStyle="bold"
            android:autoSizeTextType="uniform" android:autoSizeMinTextSize="6sp"
            android:autoSizeMaxTextSize="14sp" />
    </RelativeLayout>"""

/** The small widget, with a single usage. */
private val SMALL = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout $ANDROID
    android:id="@id/$NAME"
    android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="vertical" android:gravity="center" android:padding="4dp"
    android:background="@xml/${NAME}_light">
    $USAGE
</LinearLayout>
"""

/**
 * The small widget as a tank: filled from the bottom up to what is left, with a large amount over it. The fills
 * have the ids of the ring's, so the extension sets both looks the same way. [size] is its place in the widget.
 */
private fun tank(size: String) = """<?xml version="1.0" encoding="utf-8"?>
<FrameLayout $ANDROID
    android:id="@id/$NAME"
    $size android:layout_height="match_parent"
    android:background="@xml/${NAME}_light">
    ${fill("${NAME}_ring", "${NAME}_fill", visible = true)}
    ${fill("${NAME}_ring_low", "${NAME}_fill_low", visible = false)}
    <LinearLayout android:layout_width="match_parent" android:layout_height="match_parent"
        android:orientation="vertical" android:padding="8dp">
        <TextView android:id="@id/${NAME}_name"
            android:layout_width="match_parent" android:layout_height="wrap_content"
            android:gravity="center" android:textSize="11sp" android:textStyle="bold"
            android:maxLines="1" android:ellipsize="end" />
        <TextView android:id="@id/${NAME}_amount"
            android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
            android:gravity="center" android:textStyle="bold" android:maxLines="1"
            android:includeFontPadding="false"
            android:autoSizeTextType="uniform" android:autoSizeMinTextSize="8sp" android:autoSizeMaxTextSize="28sp" />
        <TextView android:id="@id/${NAME}_unit"
            android:layout_width="match_parent" android:layout_height="wrap_content"
            android:gravity="center" android:textSize="15sp" android:textStyle="bold" android:maxLines="1"
            android:includeFontPadding="false" />
    </LinearLayout>
</FrameLayout>
"""

private val FILLED = tank("""android:layout_width="match_parent"""")
private val FILLED_CELL = tank("""android:layout_width="0dp" android:layout_weight="1"""")

/** The wide widget with a tank for each usage. They have backgrounds of their own, with a gap between them. */
private val FILLED_STRIP = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout $ANDROID
    android:id="@id/$NAME"
    android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="horizontal" android:showDividers="middle" android:divider="@xml/${NAME}_gap" />
"""

private val GAP = """<?xml version="1.0" encoding="utf-8"?>
<shape $ANDROID android:shape="rectangle"><size android:width="8dp" /><solid android:color="#00000000" /></shape>
"""

private fun fill(id: String, drawable: String, visible: Boolean) =
    """<ImageView android:id="@id/$id" android:layout_width="match_parent" android:layout_height="match_parent"
        android:src="@xml/$drawable" android:visibility="${if (visible) "visible" else "gone"}" />"""

/** A widget that is wide but only as high as the small one. It holds a cell for each usage that fits. */
private val STRIP = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout $ANDROID
    android:id="@id/$NAME"
    android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="horizontal" android:gravity="center_vertical"
    android:paddingHorizontal="8dp" android:paddingVertical="4dp"
    android:background="@xml/${NAME}_light" />
"""

private val CELL = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout $ANDROID
    android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1"
    android:orientation="vertical" android:gravity="center" android:paddingStart="4dp" android:paddingEnd="4dp">
    $USAGE
</LinearLayout>
"""

/** Ties a view to the ring's edges, however small the ring gets. */
private const val ON_RING = """android:layout_width="0dp" android:layout_height="0dp"
            android:layout_alignStart="@id/${NAME}_ring_track" android:layout_alignEnd="@id/${NAME}_ring_track"
            android:layout_alignTop="@id/${NAME}_ring_track" android:layout_alignBottom="@id/${NAME}_ring_track""""

/** A part of a ring, named as its picture: the track, or a fill, which the image level fills up to 10000. */
private fun ring(name: String, visible: Boolean = true) =
    """<ImageView android:id="@id/$name" android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:adjustViewBounds="true" android:src="@xml/$name"
            android:visibility="${if (visible) "visible" else "gone"}" />"""

/**
 * A bar. Its picture is a gray to white gradient that its color is multiplied with, so it
 * fades from a darker shade into the color, as the app's bars do, whatever the color.
 */
private fun bar(id: String, visible: Boolean, tint: String) =
    """<ProgressBar android:id="@id/$id" android:layout_width="match_parent" android:layout_height="6dp"
        android:progressTint="$tint" android:progressTintMode="multiply"
        android:layout_marginTop="6dp" android:max="1000"
        android:progress="${if (visible) 400 else 0}" android:indeterminate="false"
        android:indeterminateOnly="false" android:progressDrawable="@xml/${NAME}_bar"
        android:visibility="${if (visible) "visible" else "gone"}" />"""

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

/** The most a ring takes, in dp, and what its size is divided by for the radius inside it and its thickness. */
private const val RING_SIZE = 72
private const val RING_RADIUS_RATIO = 2.4
private const val RING_THICKNESS_RATIO = 12.5

private fun ringShape(color: String, byLevel: Boolean) =
    """<shape $ANDROID android:shape="ring" android:innerRadiusRatio="$RING_RADIUS_RATIO"
    android:thicknessRatio="$RING_THICKNESS_RATIO" android:useLevel="$byLevel">
    <size android:width="${RING_SIZE}dp" android:height="${RING_SIZE}dp" /><solid android:color="$color" />
</shape>"""

private val RING_TRACK = """<?xml version="1.0" encoding="utf-8"?>
${ringShape(TRACK, byLevel = false)}
"""

/** The fill of a ring, clockwise from the top. */
private fun ringFill(color: String) = """<?xml version="1.0" encoding="utf-8"?>
<rotate $ANDROID android:fromDegrees="270" android:toDegrees="270" android:pivotX="50%" android:pivotY="50%">
    ${ringShape(color, byLevel = true)}
</rotate>
"""

/** The fill of the tank, in the shape of the widget. It is see-through so that the text over it stays readable. */
private fun tankFill(color: String) = """<?xml version="1.0" encoding="utf-8"?>
<clip $ANDROID android:clipOrientation="vertical" android:gravity="bottom">
    <shape android:shape="rectangle">
        <corners android:radius="24dp" /><solid android:color="${color.replace("#", "#8C")}" />
    </shape>
</clip>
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
private fun sampleBar(left: Int): String {
    val color = if (left < 200) LOW else "@color/${NAME}_bar"
    return """<ProgressBar android:layout_width="match_parent" android:layout_height="6dp"
        android:layout_marginTop="6dp" android:max="1000" android:progress="$left" android:indeterminate="false"
        android:indeterminateOnly="false" android:progressDrawable="@xml/${NAME}_bar"
        android:progressTint="$color" android:progressTintMode="multiply"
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
    val bar = sampleBar(sample.left)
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

/** The fill of the preview's ring, as a line of the same size: a layout alone cannot set an image's level. */
private fun ringSample(left: Int): String {
    val center = RING_SIZE / 2.0
    val thickness = RING_SIZE / RING_THICKNESS_RATIO
    val radius = RING_SIZE / RING_RADIUS_RATIO + thickness / 2
    val angle = 2 * PI * left / 1000
    val end = "${center + radius * sin(angle)},${center - radius * cos(angle)}"
    return """<?xml version="1.0" encoding="utf-8"?>
<vector $ANDROID android:width="${RING_SIZE}dp" android:height="${RING_SIZE}dp"
    android:viewportWidth="$RING_SIZE" android:viewportHeight="$RING_SIZE">
    <path android:strokeColor="$NORMAL" android:strokeWidth="$thickness"
        android:pathData="M$center,${center - radius} A$radius,$radius 0 ${if (left > 500) 1 else 0} 1 $end" />
</vector>
"""
}

/** The picker's preview of the small widget. */
private val SMALL_PREVIEW = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout $ANDROID
    android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="vertical" android:gravity="center" android:padding="4dp"
    android:background="@xml/${NAME}_light" android:backgroundTint="@color/${NAME}_background">
    <TextView android:layout_width="match_parent" android:layout_height="wrap_content"
        android:layout_marginBottom="2dp" android:gravity="center" android:text="${SAMPLES[0].name}"
        android:textColor="@color/${NAME}_secondary" android:textSize="11sp" android:textStyle="bold"
        android:maxLines="1" android:ellipsize="end" />
    <RelativeLayout android:layout_width="wrap_content" android:layout_height="wrap_content">
        <ImageView android:id="@id/${NAME}_ring_track"
            android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:adjustViewBounds="true" android:src="@xml/${NAME}_ring_track" android:tint="@color/${NAME}_track" />
        <ImageView android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:adjustViewBounds="true" android:src="@xml/${NAME}_ring_sample" android:tint="@color/${NAME}_bar" />
        <TextView $ON_RING
            android:padding="9dp" android:gravity="center" android:maxLines="1"
            android:text="${SAMPLES[0].short}" android:textColor="@color/${NAME}_text" android:textStyle="bold"
            android:autoSizeTextType="uniform" android:autoSizeMinTextSize="6sp" android:autoSizeMaxTextSize="14sp" />
    </RelativeLayout>
</LinearLayout>
"""

/** A size of the widget: its receiver class, its sizes in dp and cells, and its picker description. */
private class Size(val className: String, val name: String, val width: Int, val height: Int,
    val cellWidth: Int, val cellHeight: Int, val description: String, val preview: String)

/**
 * Lets each small widget show a usage of its own. Android asks when the widget is added, and from Android 12 on
 * also when it is held down.
 */
private val CHOICE = """android:configure="${WidgetChoice.xmlName()}" android:widgetFeatures="reconfigurable""""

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
    ${if (size.cellWidth == 1) CHOICE else ""}
    android:description="@string/${size.description}" />
"""

val usageWidget = patch(PatchStrings.usageWidget) {
    description(PatchStrings.usageWidgetDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionWidget, WidgetSettings.widgetInternet,
        WidgetSettings.widgetMinutes, WidgetSettings.widgetSms, WidgetSettings.widgetAddOns,
        WidgetSettings.widgetAddOnList, WidgetSettings.widgetFilled), stored(WidgetSettings.widgetHiddenAddOns))
    dependsOn(appContext, widgetResources)

    execute {
        IDS.forEach { resources.addId(it) }
        addTexts(STRINGS)
        // Not "drawable": the next free id of those is already used by pictures that are only in the split APKs.
        val pictures = mapOf(
            "${NAME}_bar" to BAR,
            "${NAME}_ring_track" to RING_TRACK, "${NAME}_ring_sample" to ringSample(SAMPLES[0].left),
            "${NAME}_ring" to ringFill(NORMAL), "${NAME}_ring_low" to ringFill(LOW),
            "${NAME}_fill" to tankFill(NORMAL), "${NAME}_fill_low" to tankFill(LOW),
            "${NAME}_gap" to GAP,
        )
        addXml("xml", pictures)
        addXml("layout", mapOf(NAME to WIDGET, "${NAME}_small" to SMALL, "${NAME}_filled" to FILLED,
            "${NAME}_filled_strip" to FILLED_STRIP, "${NAME}_filled_cell" to FILLED_CELL,
            "${NAME}_strip" to STRIP, "${NAME}_cell" to CELL, "${NAME}_row" to ROW))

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
        addXml("layout", previews)
        addXml("xml", sizes.associate { it.name to provider(it) })
        manifest.edit {
            for (size in sizes) {
                addWidget(size.className, size.name, label = "${NAME}_label")
                log.info("Usage widget: ${size.className} is a ${size.cellWidth}×${size.cellHeight} home screen widget.")
            }
            val choice = XmlDocument.compile("""<activity $ANDROID
    android:name="${WidgetChoice.xmlName()}" android:exported="false" android:excludeFromRecents="true"
    android:theme="@android:style/Theme.Translucent.NoTitleBar"
    android:configChanges="orientation|screenSize|screenLayout|smallestScreenSize|uiMode" />""").use { adopt(it.root) }
            findByTag("application").single().appendChild(choice)
            log.info("Usage widget: ${WidgetChoice.xmlName()} chooses what a 1×1 widget shows.")
        }

        // The usage colors, when that patch is in the app, color the widget too.
        for (setting in listOf(WidgetSettings.widgetInternet, WidgetSettings.widgetMinutes,
                WidgetSettings.widgetSms, WidgetSettings.widgetAddOns, WidgetSettings.widgetFilled,
                OtherSettings.usageColors)) {
            onChange(setting) { UsageWidget.onSettingChanged(activity) }
        }

        // The packages differ for each line, so the extension draws their toggles from the saved usages.
        shownWhile(WidgetSettings.widgetAddOnList, WidgetSettings.widgetAddOns)
        onView(WidgetSettings.widgetAddOnList) { returnValue(AddOnSettings.create(context)) }
        log.info("Usage widget: ${WidgetSettings.widgetAddOnList.key} lists a toggle for each add-on package.")

        // Saved whether or not the usages are also shown on the home screen.
        usageLoaded.after { UsageWidget.onLoaded(thisObject, paramOfType(USAGES)) }
        log.info("Usage widget: ${usageLoaded.descriptor} saves the usages for the widget and redraws it.")
    }
}
