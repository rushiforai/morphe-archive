package app.template.patches.movinglife

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.MOVINGLIFE_COMPATIBILITY
import org.w3c.dom.Element

private const val ML_WIDGET_BRIDGE = "Lapp/template/extension/MovingLifeWidgetBridge;"

private val MovingLifeMainActivityOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/moving/movinglife/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private fun buildCardShapeXml(solid: String, stroke: String) = """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="$solid" />
    <corners android:radius="22dp" />
    <stroke android:width="1dp" android:color="$stroke" />
</shape>
"""

private const val PREVIEW_SPARKLINE_XML = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="260dp"
    android:height="36dp"
    android:viewportWidth="260"
    android:viewportHeight="36">
    <path
        android:pathData="M10,22 L52,18 L94,24 L136,15 L178,19 L220,12 L250,10"
        android:strokeWidth="2.5"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeColor="#55FFFFFF" />
    <path
        android:pathData="M10,22 L52,20 L94,21 L136,18 L178,17 L220,14 L250,12"
        android:strokeWidth="3.5"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeColor="#FF00E5CC" />
    <path
        android:fillColor="#FFF3F6FC"
        android:pathData="M250,12 m-4,0 a4,4 0 1,0 8,0 a4,4 0 1,0 -8,0" />
</vector>
"""

private fun buildWeightWidgetLayoutXml(preview: Boolean): String {
    val weightText = if (preview) "68.4 kg" else "--.- kg"
    val deltaText = if (preview) "-0.3 kg" else ""
    val deltaVis = if (preview) "visible" else "gone"
    val dateText = if (preview) "Goal 66.0 kg · 62%" else "MovingLife"
    val metricsText = if (preview) "Fat 16.2% · Muscle 52.1% · 1640 kcal" else "Weigh in once to sync"
    val chartSrc = if (preview) """
            android:src="@drawable/ml_preview_sparkline"""" else ""

    return """<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/ml_widget_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <ImageView
        android:id="@+id/ml_widget_bg"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:contentDescription=""
        android:scaleType="fitXY"
        android:src="@drawable/ml_bg_amoled" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical"
        android:paddingLeft="16dp"
        android:paddingTop="12dp"
        android:paddingRight="16dp"
        android:paddingBottom="12dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <TextView
                android:id="@+id/ml_widget_weight"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:includeFontPadding="false"
                android:maxLines="1"
                android:text="$weightText"
                android:textColor="#FFF3F6FC"
                android:textSize="21sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/ml_widget_delta"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginLeft="10dp"
                android:includeFontPadding="false"
                android:maxLines="1"
                android:text="$deltaText"
                android:textColor="#FF00E5CC"
                android:textSize="13sp"
                android:textStyle="bold"
                android:visibility="$deltaVis" />

            <TextView
                android:id="@+id/ml_widget_date"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:ellipsize="end"
                android:gravity="right"
                android:includeFontPadding="false"
                android:maxLines="1"
                android:text="$dateText"
                android:textColor="#B8F3F6FC"
                android:textSize="12sp" />

            <TextView
                android:id="@+id/ml_widget_weigh_btn"
                android:layout_width="28dp"
                android:layout_height="28dp"
                android:layout_marginLeft="8dp"
                android:gravity="center"
                android:includeFontPadding="false"
                android:text="+"
                android:textColor="#FF4FD8D5"
                android:textSize="18sp"
                android:textStyle="bold" />
        </LinearLayout>

        <TextView
            android:id="@+id/ml_widget_metrics"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="4dp"
            android:ellipsize="end"
            android:includeFontPadding="false"
            android:maxLines="1"
            android:text="$metricsText"
            android:textColor="#B8F3F6FC"
            android:textSize="12sp" />

        <ImageView
            android:id="@+id/ml_widget_chart"
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_marginTop="6dp"
            android:layout_weight="1"
            android:contentDescription="Weight trend"
            android:scaleType="fitCenter"$chartSrc />
    </LinearLayout>
</FrameLayout>
"""
}

private fun buildCompactWidgetLayoutXml(preview: Boolean): String {
    val weightText = if (preview) "68.4 kg" else "--.- kg"
    val deltaText = if (preview) "-0.3 kg" else ""
    val deltaVis = if (preview) "visible" else "gone"
    val subText = if (preview) "Fat 16.2% · Muscle 52.1%" else "Tap to open MovingLife"
    val badgeText = if (preview) "Goal 62%" else "2.0"

    return """<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/ml_compact_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <ImageView
        android:id="@+id/ml_compact_bg"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:contentDescription=""
        android:scaleType="fitXY"
        android:src="@drawable/ml_bg_amoled" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingLeft="16dp"
        android:paddingTop="8dp"
        android:paddingRight="16dp"
        android:paddingBottom="8dp">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/ml_compact_weight"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:includeFontPadding="false"
                    android:maxLines="1"
                    android:text="$weightText"
                    android:textColor="#FFF3F6FC"
                    android:textSize="19sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/ml_compact_delta"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginLeft="8dp"
                    android:includeFontPadding="false"
                    android:maxLines="1"
                    android:text="$deltaText"
                    android:textColor="#FF00E5CC"
                    android:textSize="12.5sp"
                    android:textStyle="bold"
                    android:visibility="$deltaVis" />
            </LinearLayout>

            <TextView
                android:id="@+id/ml_compact_sub"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:ellipsize="end"
                android:includeFontPadding="false"
                android:maxLines="1"
                android:text="$subText"
                android:textColor="#B8F3F6FC"
                android:textSize="11.5sp" />
        </LinearLayout>

        <TextView
            android:id="@+id/ml_compact_badge"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginLeft="10dp"
            android:includeFontPadding="false"
            android:maxLines="1"
            android:text="$badgeText"
            android:textColor="#FF00E5CC"
            android:textSize="12sp"
            android:textStyle="bold" />
    </LinearLayout>
</FrameLayout>
"""
}

private fun buildBodyWidgetLayoutXml(preview: Boolean): String {
    val weightText = if (preview) "68.4 kg" else "--.- kg"
    val fatText = if (preview) "16.2%" else "--"
    val leanText = if (preview) "57.3 kg" else "--"
    val muscleText = if (preview) "52.1%" else "--"
    val bmrText = if (preview) "1640 kcal" else "--"

    fun metricColumn(label: String, valueId: String, value: String) = """
        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:includeFontPadding="false"
                android:maxLines="1"
                android:text="$label"
                android:textColor="#B8F3F6FC"
                android:textSize="10.5sp" />

            <TextView
                android:id="@+id/$valueId"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:includeFontPadding="false"
                android:maxLines="1"
                android:text="$value"
                android:textColor="#FFF3F6FC"
                android:textSize="13sp"
                android:textStyle="bold" />
        </LinearLayout>
    """.trimIndent()

    return """<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/ml_body_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <ImageView
        android:id="@+id/ml_body_bg"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:contentDescription=""
        android:scaleType="fitXY"
        android:src="@drawable/ml_bg_amoled" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical"
        android:paddingLeft="16dp"
        android:paddingTop="10dp"
        android:paddingRight="16dp"
        android:paddingBottom="10dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <TextView
                android:id="@+id/ml_body_title"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:includeFontPadding="false"
                android:maxLines="1"
                android:text="Body composition"
                android:textColor="#FF00E5CC"
                android:textSize="12sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/ml_body_weight"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:includeFontPadding="false"
                android:maxLines="1"
                android:text="$weightText"
                android:textColor="#FFF3F6FC"
                android:textSize="13sp"
                android:textStyle="bold" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_marginTop="8dp"
            android:layout_weight="1"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            ${metricColumn("Body fat", "ml_body_fat", fatText)}

            ${metricColumn("Lean mass", "ml_body_lean", leanText)}

            ${metricColumn("Muscle", "ml_body_muscle", muscleText)}

            ${metricColumn("BMR", "ml_body_bmr", bmrText)}
        </LinearLayout>
    </LinearLayout>
</FrameLayout>
"""
}

private const val WEIGHT_WIDGET_INFO_XML = """<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:configure="app.template.extension.MovingLifeWidgetConfigActivity"
    android:initialLayout="@layout/ml_weight_widget"
    android:minHeight="100dp"
    android:minResizeHeight="76dp"
    android:minResizeWidth="200dp"
    android:minWidth="300dp"
    android:previewLayout="@layout/ml_weight_widget_preview"
    android:resizeMode="horizontal|vertical"
    android:targetCellHeight="2"
    android:targetCellWidth="5"
    android:updatePeriodMillis="1800000"
    android:widgetCategory="home_screen"
    android:widgetFeatures="reconfigurable" />
"""

private const val COMPACT_WIDGET_INFO_XML = """<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:configure="app.template.extension.MovingLifeWidgetConfigActivity"
    android:initialLayout="@layout/ml_compact_widget"
    android:minHeight="48dp"
    android:minResizeHeight="40dp"
    android:minResizeWidth="180dp"
    android:minWidth="250dp"
    android:previewLayout="@layout/ml_compact_widget_preview"
    android:resizeMode="horizontal|vertical"
    android:targetCellHeight="1"
    android:targetCellWidth="4"
    android:updatePeriodMillis="1800000"
    android:widgetCategory="home_screen"
    android:widgetFeatures="reconfigurable" />
"""

private const val BODY_WIDGET_INFO_XML = """<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:configure="app.template.extension.MovingLifeWidgetConfigActivity"
    android:initialLayout="@layout/ml_body_widget"
    android:minHeight="90dp"
    android:minResizeHeight="74dp"
    android:minResizeWidth="220dp"
    android:minWidth="250dp"
    android:previewLayout="@layout/ml_body_widget_preview"
    android:resizeMode="horizontal|vertical"
    android:targetCellHeight="2"
    android:targetCellWidth="4"
    android:updatePeriodMillis="1800000"
    android:widgetCategory="home_screen"
    android:widgetFeatures="reconfigurable" />
"""

/**
 * Adds three configurable MovingLife home-screen widgets (Weight & Trend, Compact Bar, and
 * Body Composition) with shared on-device theme, opacity, and live picker previews.
 */
@Suppress("unused")
val movingLifeWidgetsPatch = bytecodePatch(
    name = "Weight & trend widgets",
    description = "Adds three configurable MovingLife home-screen widgets (Weight & EMA Trend, Compact Bar, and Body Composition) with shared AMOLED/Midnight/Light/Transparent theming, opacity control, and kg/lb support.",
    default = true,
) {
    compatibleWith(MOVINGLIFE_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    dependsOn(
        resourcePatch {
            execute {
                val resDir = this["res", false]
                mapOf(
                    "drawable/ml_bg_light.xml" to buildCardShapeXml("#FFFCFCF8", "#FFE6E4DE"),
                    "drawable/ml_bg_dark.xml" to buildCardShapeXml("#F2121722", "#26FFFFFF"),
                    "drawable/ml_bg_amoled.xml" to buildCardShapeXml("#FF050608", "#FF232A3B"),
                    "drawable/ml_bg_midnight.xml" to buildCardShapeXml("#FF121722", "#FF2A3347"),
                    "drawable/ml_bg_transparent.xml" to buildCardShapeXml("#00000000", "#33FFFFFF"),
                    "drawable/ml_preview_sparkline.xml" to PREVIEW_SPARKLINE_XML,
                    "layout/ml_weight_widget.xml" to buildWeightWidgetLayoutXml(preview = false),
                    "layout/ml_weight_widget_preview.xml" to buildWeightWidgetLayoutXml(preview = true),
                    "layout/ml_compact_widget.xml" to buildCompactWidgetLayoutXml(preview = false),
                    "layout/ml_compact_widget_preview.xml" to buildCompactWidgetLayoutXml(preview = true),
                    "layout/ml_body_widget.xml" to buildBodyWidgetLayoutXml(preview = false),
                    "layout/ml_body_widget_preview.xml" to buildBodyWidgetLayoutXml(preview = true),
                    "xml/ml_weight_widget_info.xml" to WEIGHT_WIDGET_INFO_XML,
                    "xml/ml_compact_widget_info.xml" to COMPACT_WIDGET_INFO_XML,
                    "xml/ml_body_widget_info.xml" to BODY_WIDGET_INFO_XML,
                ).forEach { (relPath, content) ->
                    val target = resDir.resolve(relPath)
                    target.parentFile?.mkdirs()
                    target.writeText(content)
                }

                document("AndroidManifest.xml").use { doc ->
                    val appNode = doc.getElementsByTagName("application").item(0) as? Element ?: return@use

                    fun addWidgetReceiver(className: String, label: String, xmlRes: String) {
                        val existing = doc.getElementsByTagName("receiver")
                        val already = (0 until existing.length).any { i ->
                            (existing.item(i) as? Element)?.getAttribute("android:name") == className
                        }
                        if (already) return
                        val receiver = doc.createElement("receiver")
                        receiver.setAttribute("android:name", className)
                        receiver.setAttribute("android:exported", "true")
                        receiver.setAttribute("android:label", label)

                        val filter = doc.createElement("intent-filter")
                        val action = doc.createElement("action")
                        action.setAttribute("android:name", "android.appwidget.action.APPWIDGET_UPDATE")
                        filter.appendChild(action)
                        receiver.appendChild(filter)

                        val meta = doc.createElement("meta-data")
                        meta.setAttribute("android:name", "android.appwidget.provider")
                        meta.setAttribute("android:resource", xmlRes)
                        receiver.appendChild(meta)

                        appNode.appendChild(receiver)
                    }

                    addWidgetReceiver(
                        "app.template.extension.MovingLifeWeightWidgetProvider",
                        "MovingLife Weight & Trend",
                        "@xml/ml_weight_widget_info",
                    )
                    addWidgetReceiver(
                        "app.template.extension.MovingLifeCompactWidgetProvider",
                        "MovingLife Compact Bar",
                        "@xml/ml_compact_widget_info",
                    )
                    addWidgetReceiver(
                        "app.template.extension.MovingLifeBodyWidgetProvider",
                        "MovingLife Body Composition",
                        "@xml/ml_body_widget_info",
                    )

                    val cfgName = "app.template.extension.MovingLifeWidgetConfigActivity"
                    val existingActs = doc.getElementsByTagName("activity")
                    val cfgAdded = (0 until existingActs.length).any { i ->
                        (existingActs.item(i) as? Element)?.getAttribute("android:name") == cfgName
                    }
                    if (!cfgAdded) {
                        val act = doc.createElement("activity")
                        act.setAttribute("android:name", cfgName)
                        act.setAttribute("android:exported", "true")
                        act.setAttribute("android:label", "Configure MovingLife Widget")
                        act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")

                        val filter = doc.createElement("intent-filter")
                        val action = doc.createElement("action")
                        action.setAttribute("android:name", "android.appwidget.action.APPWIDGET_CONFIGURE")
                        filter.appendChild(action)
                        act.appendChild(filter)

                        appNode.appendChild(act)
                    }
                }
            }
        },
    )

    execute {
        MovingLifeMainActivityOnCreateFingerprint.methodOrNull?.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $ML_WIDGET_BRIDGE->init(Landroid/content/Context;)V",
        )
    }
}
