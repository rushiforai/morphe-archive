package app.template.patches.clue

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.CLUE_COMPATIBILITY
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import org.w3c.dom.Element

private const val WIDGET_BRIDGE_CLASS = "Lapp/template/extension/ClueWidgetBridge;"
private const val WIDGET_CONFIG_ACTIVITY = "app.template.extension.ClueWidgetConfigActivity"

private val WidgetThemeGetterFingerprint = Fingerprint(
    custom = { method: Method, classDef: ClassDef ->
        classDef.type == WIDGET_BRIDGE_CLASS && method.name == "readTheme"
    },
)

private val WidgetMainActivityOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/helloclue/ui/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val CurrentCycleResponseConstructorFingerprint = Fingerprint(
    definingClass = "Lcom/helloclue/cycleviewbase/data/model/CurrentCycleResponse;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/util/List;",
        "Lcom/helloclue/model/cycles/Cycle;",
        "Lcom/helloclue/model/cycles/Analysis;",
        "Ljava/lang/String;",
        "Ljava/util/List;",
        "Lcom/helloclue/cycleviewbase/data/model/PeriodConfirmation;",
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

private val SymptomPredictionResponseConstructorFingerprint = Fingerprint(
    definingClass = "Lcom/helloclue/predictions/data/model/SymptomPredictionResponse;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "Ljava/util/List;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

private val AnalysisConstructorFingerprint = Fingerprint(
    definingClass = "Lcom/helloclue/model/cycles/Analysis;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/Integer;",
        "Ljava/lang/Integer;",
        "Ljava/lang/Integer;",
        "Ljava/lang/Integer;",
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

private data class WidgetPalette(
    val cardDrawable: String,
    val tileDrawable: String,
    val bgSolid: String,
    val bgStroke: String,
    val tileSolid: String,
    val tileStroke: String,
    val titleColor: String,
    val secondaryColor: String,
    val mutedColor: String,
    val badgeNeutralBg: String,
    val badgeNeutralText: String,
    val badgePeriodBg: String,
    val badgeFertileBg: String,
    val badgePmsBg: String,
    val periodColor: String,
    val fertileColor: String,
    val pmsColor: String,
    val trackColor: String,
    val useShadow: Boolean,
)

private fun paletteFor(theme: String): WidgetPalette = when (theme) {
    "dark" -> WidgetPalette(
        cardDrawable = "@drawable/clue_bg_dark",
        tileDrawable = "@drawable/clue_tile_dark",
        bgSolid = "#FF1B1B20",
        bgStroke = "#26FFFFFF",
        tileSolid = "#FF26262D",
        tileStroke = "#1AFFFFFF",
        titleColor = "#FFFCFCF8",
        secondaryColor = "#B8FCFCF8",
        mutedColor = "#80FCFCF8",
        badgeNeutralBg = "#24FFFFFF",
        badgeNeutralText = "#FFD0CEC8",
        badgePeriodBg = "#29FF6B6E",
        badgeFertileBg = "#295CC8E8",
        badgePmsBg = "#29C09BFF",
        periodColor = "#FFFF6B6E",
        fertileColor = "#FF5CC8E8",
        pmsColor = "#FFC09BFF",
        trackColor = "#2EFFFFFF",
        useShadow = false,
    )
    "amoled" -> WidgetPalette(
        cardDrawable = "@drawable/clue_bg_amoled",
        tileDrawable = "@drawable/clue_tile_amoled",
        bgSolid = "#FF000000",
        bgStroke = "#29FFFFFF",
        tileSolid = "#FF141418",
        tileStroke = "#22FFFFFF",
        titleColor = "#FFFFFFFF",
        secondaryColor = "#B8FFFFFF",
        mutedColor = "#80FFFFFF",
        badgeNeutralBg = "#24FFFFFF",
        badgeNeutralText = "#FFE0E0E0",
        badgePeriodBg = "#2EFF6B6E",
        badgeFertileBg = "#2E5CC8E8",
        badgePmsBg = "#2EC09BFF",
        periodColor = "#FFFF6B6E",
        fertileColor = "#FF5CC8E8",
        pmsColor = "#FFC09BFF",
        trackColor = "#29FFFFFF",
        useShadow = false,
    )
    "transparent" -> WidgetPalette(
        cardDrawable = "@drawable/clue_bg_transparent",
        tileDrawable = "@drawable/clue_tile_transparent",
        bgSolid = "#FF16161B",
        bgStroke = "#29FFFFFF",
        tileSolid = "#FF000000",
        tileStroke = "#26FFFFFF",
        titleColor = "#FFFFFFFF",
        secondaryColor = "#E0FFFFFF",
        mutedColor = "#B8FFFFFF",
        badgeNeutralBg = "#33000000",
        badgeNeutralText = "#FFFFFFFF",
        badgePeriodBg = "#38FF6B6E",
        badgeFertileBg = "#385CC8E8",
        badgePmsBg = "#38C09BFF",
        periodColor = "#FFFF6B6E",
        fertileColor = "#FF5CC8E8",
        pmsColor = "#FFC09BFF",
        trackColor = "#40FFFFFF",
        useShadow = true,
    )
    "material_you" -> WidgetPalette(
        cardDrawable = "@drawable/clue_bg_material_you",
        tileDrawable = "@drawable/clue_tile_material_you",
        bgSolid = "@android:color/system_neutral1_900",
        bgStroke = "@android:color/system_accent1_500",
        tileSolid = "@android:color/system_neutral1_800",
        tileStroke = "@android:color/system_neutral2_700",
        titleColor = "@android:color/system_neutral1_50",
        secondaryColor = "@android:color/system_neutral2_200",
        mutedColor = "@android:color/system_neutral2_300",
        badgeNeutralBg = "@android:color/system_accent1_700",
        badgeNeutralText = "@android:color/system_accent1_50",
        badgePeriodBg = "#2EFF6B6E",
        badgeFertileBg = "#2E5CC8E8",
        badgePmsBg = "#2EC09BFF",
        periodColor = "#FFFF6B6E",
        fertileColor = "#FF5CC8E8",
        pmsColor = "#FFC09BFF",
        trackColor = "#2EFFFFFF",
        useShadow = false,
    )
    else -> WidgetPalette(
        // Clue Native (warm cream card, soft linen tiles, charcoal ink, Clue red/teal/purple accents)
        cardDrawable = "@drawable/clue_bg_light",
        tileDrawable = "@drawable/clue_tile_light",
        bgSolid = "#FFFCFCF8",
        bgStroke = "#FFE6E4DE",
        tileSolid = "#FFF3F1EB",
        tileStroke = "#FFE6E4DE",
        titleColor = "#FF2B2B28",
        secondaryColor = "#FF6E6A65",
        mutedColor = "#FF8C8780",
        badgeNeutralBg = "#14343430",
        badgeNeutralText = "#FF5E5B56",
        badgePeriodBg = "#1AE03034",
        badgeFertileBg = "#1A1C7898",
        badgePmsBg = "#1A7E57C2",
        periodColor = "#FFE03034",
        fertileColor = "#FF1C7898",
        pmsColor = "#FF7E57C2",
        trackColor = "#FFE6E4DE",
        useShadow = false,
    )
}

private fun shadowAttrs(p: WidgetPalette): String = if (p.useShadow) {
    """
        android:shadowColor="#73000000"
        android:shadowDy="1"
        android:shadowRadius="2""""
} else {
    ""
}

private fun buildRectShapeXml(solid: String, stroke: String?, radiusDp: Int) = """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="$solid" />
    <corners android:radius="${radiusDp}dp" />${
    if (stroke != null) """
    <stroke android:width="1dp" android:color="$stroke" />""" else ""
}
</shape>
"""

private fun buildDotXml(color: String) = """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="$color" />
    <size android:width="8dp" android:height="8dp" />
</shape>
"""

private fun buildPreviewRingVectorXml(p: WidgetPalette): String {
    val dotCenter = if (p.titleColor.startsWith("#")) p.titleColor else "#FFF5F5F5"
    val halo = if (p.bgSolid.startsWith("#") && !p.bgSolid.startsWith("#00")) p.bgSolid else "#FF1B1B20"
    return """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="80dp"
    android:height="80dp"
    android:viewportWidth="100"
    android:viewportHeight="100">
    <path
        android:pathData="M50,12 A38,38 0 1,1 49.99,12 Z"
        android:strokeWidth="10"
        android:strokeColor="${p.trackColor}" />
    <path
        android:pathData="M53,12.1 A38,38 0 0,1 85.4,35.6"
        android:strokeWidth="10"
        android:strokeLineCap="round"
        android:strokeColor="${p.periodColor}" />
    <path
        android:pathData="M61.7,86.1 A38,38 0 0,1 14.2,62.9"
        android:strokeWidth="10"
        android:strokeLineCap="round"
        android:strokeColor="${p.fertileColor}" />
    <path
        android:pathData="M14.2,37.1 A38,38 0 0,1 32.0,16.5"
        android:strokeWidth="10"
        android:strokeLineCap="round"
        android:strokeColor="${p.pmsColor}" />
    <path
        android:fillColor="$halo"
        android:pathData="M24,78 m-7,0 a7,7 0 1,0 14,0 a7,7 0 1,0 -14,0" />
    <path
        android:fillColor="$dotCenter"
        android:pathData="M24,78 m-4,0 a4,4 0 1,0 8,0 a4,4 0 1,0 -8,0" />
</vector>
"""
}

private fun buildPreviewBarVectorXml(p: WidgetPalette): String {
    val dotCenter = if (p.titleColor.startsWith("#")) p.titleColor else "#FFF5F5F5"
    val halo = if (p.bgSolid.startsWith("#") && !p.bgSolid.startsWith("#00")) p.bgSolid else "#FF1B1B20"
    return """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="280dp"
    android:height="16dp"
    android:viewportWidth="280"
    android:viewportHeight="16">
    <path
        android:pathData="M8,8 L272,8"
        android:strokeWidth="7"
        android:strokeLineCap="round"
        android:strokeColor="${p.trackColor}" />
    <path
        android:pathData="M8,8 L62,8"
        android:strokeWidth="7"
        android:strokeLineCap="round"
        android:strokeColor="${p.periodColor}" />
    <path
        android:pathData="M126,8 L184,8"
        android:strokeWidth="7"
        android:strokeLineCap="round"
        android:strokeColor="${p.fertileColor}" />
    <path
        android:pathData="M236,8 L272,8"
        android:strokeWidth="7"
        android:strokeLineCap="round"
        android:strokeColor="${p.pmsColor}" />
    <path
        android:fillColor="$halo"
        android:pathData="M162,8 m-6,0 a6,6 0 1,0 12,0 a6,6 0 1,0 -12,0" />
    <path
        android:fillColor="$dotCenter"
        android:pathData="M162,8 m-3.5,0 a3.5,3.5 0 1,0 7,0 a3.5,3.5 0 1,0 -7,0" />
</vector>
"""
}

private fun buildCompactLayoutXml(p: WidgetPalette, preview: Boolean): String {
    val sh = shadowAttrs(p)
    val ringSrc = if (preview) "@drawable/clue_preview_ring" else "@drawable/ic_clue_logo_widget"
    val barSrcAttr = if (preview) """
            android:src="@drawable/clue_preview_bar"""" else ""
    val titleText = if (preview) "Period in 10 days" else "Clue"
    val subText = if (preview) "Cycle Day 14 of 24" else "Open Clue once to sync"
    val badgeBg = if (preview) "@drawable/clue_badge_fertile_bg" else "@drawable/clue_better_widget_badge_bg"
    val badgeColor = if (preview) p.fertileColor else p.badgeNeutralText
    val badgeText = if (preview) "Fertile" else ""
    val badgeVis = if (preview) "visible" else "gone"

    return """<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/clue_compact_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <ImageView
        android:id="@+id/clue_compact_bg"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:contentDescription=""
        android:scaleType="fitXY"
        android:src="${p.cardDrawable}" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:gravity="center_vertical"
        android:orientation="vertical"
        android:paddingLeft="14dp"
        android:paddingTop="10dp"
        android:paddingRight="14dp"
        android:paddingBottom="10dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <ImageView
                android:id="@+id/clue_compact_ring"
                android:layout_width="46dp"
                android:layout_height="46dp"
                android:layout_marginRight="12dp"
                android:contentDescription="Cycle ring"
                android:scaleType="fitCenter"
                android:src="$ringSrc" />

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:orientation="vertical"
                android:paddingRight="8dp">

                <TextView
                    android:id="@+id/clue_compact_title"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:ellipsize="end"
                    android:includeFontPadding="false"
                    android:maxLines="1"$sh
                    android:text="$titleText"
                    android:textColor="${p.titleColor}"
                    android:textSize="15sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/clue_compact_subtitle"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="3dp"
                    android:ellipsize="end"
                    android:includeFontPadding="false"
                    android:maxLines="1"$sh
                    android:text="$subText"
                    android:textColor="${p.secondaryColor}"
                    android:textSize="12sp" />
            </LinearLayout>

            <TextView
                android:id="@+id/clue_compact_badge"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="$badgeBg"
                android:ellipsize="end"
                android:includeFontPadding="false"
                android:maxLines="1"
                android:paddingLeft="10dp"
                android:paddingTop="5dp"
                android:paddingRight="10dp"
                android:paddingBottom="5dp"
                android:text="$badgeText"
                android:textColor="$badgeColor"
                android:textSize="11sp"
                android:textStyle="bold"
                android:visibility="$badgeVis" />
        </LinearLayout>

        <ImageView
            android:id="@+id/clue_compact_bar"
            android:layout_width="match_parent"
            android:layout_height="14dp"
            android:layout_marginTop="6dp"
            android:contentDescription="Cycle timeline"
            android:scaleType="fitCenter"$barSrcAttr />
    </LinearLayout>
</FrameLayout>
"""
}

private fun buildDiscreetLayoutXml(p: WidgetPalette, preview: Boolean): String {
    val sh = shadowAttrs(p)
    val dotSrc = if (preview) "@drawable/clue_dot_fertile" else "@drawable/clue_dot_neutral"
    val text = if (preview) "D14 · -10d" else "--"

    return """<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/clue_discreet_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <ImageView
        android:id="@+id/clue_discreet_bg"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:contentDescription=""
        android:scaleType="fitXY"
        android:src="${p.cardDrawable}" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:gravity="center"
        android:orientation="horizontal"
        android:paddingLeft="14dp"
        android:paddingTop="8dp"
        android:paddingRight="14dp"
        android:paddingBottom="8dp">

        <ImageView
            android:id="@+id/clue_discreet_dot"
            android:layout_width="8dp"
            android:layout_height="8dp"
            android:layout_marginRight="8dp"
            android:contentDescription="Phase"
            android:src="$dotSrc" />

        <TextView
            android:id="@+id/clue_discreet_text"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:ellipsize="end"
            android:includeFontPadding="false"
            android:maxLines="1"$sh
            android:text="$text"
            android:textColor="${p.titleColor}"
            android:textSize="15sp"
            android:textStyle="bold" />
    </LinearLayout>
</FrameLayout>
"""
}

private fun buildDashboardLayoutXml(p: WidgetPalette, preview: Boolean): String {
    val sh = shadowAttrs(p)
    val ringSrc = if (preview) "@drawable/clue_preview_ring" else "@drawable/ic_clue_logo_widget"
    val barSrcAttr = if (preview) """
            android:src="@drawable/clue_preview_bar"""" else ""
    val headerText = if (preview) "Period in 10 days" else "Clue"
    val badgeBg = if (preview) "@drawable/clue_badge_fertile_bg" else "@drawable/clue_better_widget_badge_bg"
    val badgeColor = if (preview) p.fertileColor else p.badgeNeutralText
    val badgeText = if (preview) "Fertile" else ""
    val badgeVis = if (preview) "visible" else "gone"
    val subText = if (preview) "Cycle Day 14 of 24 · High energy" else "Open Clue once to sync"
    val periodText = if (preview) "Apr 28 · 10d" else "Not synced"
    val fertileText = if (preview) "Apr 12–17" else "--"

    return """<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/clue_dash_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <ImageView
        android:id="@+id/clue_dash_bg"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:contentDescription=""
        android:scaleType="fitXY"
        android:src="${p.cardDrawable}" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical"
        android:paddingLeft="16dp"
        android:paddingTop="14dp"
        android:paddingRight="16dp"
        android:paddingBottom="14dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <ImageView
                android:id="@+id/clue_dash_ring"
                android:layout_width="74dp"
                android:layout_height="74dp"
                android:layout_marginRight="14dp"
                android:contentDescription="Cycle ring"
                android:scaleType="fitCenter"
                android:src="$ringSrc" />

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
                        android:id="@+id/clue_dash_header"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:ellipsize="end"
                        android:includeFontPadding="false"
                        android:maxLines="1"
                        android:paddingRight="8dp"$sh
                        android:text="$headerText"
                        android:textColor="${p.titleColor}"
                        android:textSize="17sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/clue_dash_badge"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="$badgeBg"
                        android:ellipsize="end"
                        android:includeFontPadding="false"
                        android:maxLines="1"
                        android:paddingLeft="10dp"
                        android:paddingTop="5dp"
                        android:paddingRight="10dp"
                        android:paddingBottom="5dp"
                        android:text="$badgeText"
                        android:textColor="$badgeColor"
                        android:textSize="11sp"
                        android:textStyle="bold"
                        android:visibility="$badgeVis" />
                </LinearLayout>

                <TextView
                    android:id="@+id/clue_dash_footer"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:ellipsize="end"
                    android:includeFontPadding="false"
                    android:maxLines="2"$sh
                    android:text="$subText"
                    android:textColor="${p.secondaryColor}"
                    android:textSize="12sp" />
            </LinearLayout>
        </LinearLayout>

        <ImageView
            android:id="@+id/clue_dash_bar"
            android:layout_width="match_parent"
            android:layout_height="36dp"
            android:layout_marginTop="8dp"
            android:contentDescription="Cycle timeline"
            android:scaleType="fitCenter"$barSrcAttr />

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:orientation="horizontal">

            <FrameLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginRight="5dp"
                android:layout_weight="1">

                <ImageView
                    android:id="@+id/clue_dash_tile1_bg"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:contentDescription=""
                    android:scaleType="fitXY"
                    android:src="${p.tileDrawable}" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:paddingLeft="12dp"
                    android:paddingTop="8dp"
                    android:paddingRight="12dp"
                    android:paddingBottom="8dp">

                    <TextView
                        android:id="@+id/clue_dash_period_label"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:ellipsize="end"
                        android:includeFontPadding="false"
                        android:maxLines="1"
                        android:text="NEXT PERIOD"
                        android:textColor="${p.mutedColor}"
                        android:textSize="10sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/clue_dash_period"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="3dp"
                        android:ellipsize="end"
                        android:includeFontPadding="false"
                        android:maxLines="1"$sh
                        android:text="$periodText"
                        android:textColor="${p.titleColor}"
                        android:textSize="14sp"
                        android:textStyle="bold" />
                </LinearLayout>
            </FrameLayout>

            <FrameLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginLeft="5dp"
                android:layout_weight="1">

                <ImageView
                    android:id="@+id/clue_dash_tile2_bg"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:contentDescription=""
                    android:scaleType="fitXY"
                    android:src="${p.tileDrawable}" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:paddingLeft="12dp"
                    android:paddingTop="8dp"
                    android:paddingRight="12dp"
                    android:paddingBottom="8dp">

                    <TextView
                        android:id="@+id/clue_dash_fertile_label"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:ellipsize="end"
                        android:includeFontPadding="false"
                        android:maxLines="1"
                        android:text="FERTILE &amp; CYCLE"
                        android:textColor="${p.mutedColor}"
                        android:textSize="10sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/clue_dash_fertile"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="3dp"
                        android:ellipsize="end"
                        android:includeFontPadding="false"
                        android:maxLines="1"$sh
                        android:text="$fertileText"
                        android:textColor="${p.titleColor}"
                        android:textSize="14sp"
                        android:textStyle="bold" />
                </LinearLayout>
            </FrameLayout>
        </LinearLayout>
    </LinearLayout>
</FrameLayout>
"""
}

private const val COMPACT_WIDGET_INFO_XML = """<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:configure="$WIDGET_CONFIG_ACTIVITY"
    android:initialLayout="@layout/clue_compact_widget"
    android:minHeight="68dp"
    android:minResizeHeight="56dp"
    android:minResizeWidth="180dp"
    android:minWidth="300dp"
    android:previewLayout="@layout/clue_compact_widget_preview"
    android:resizeMode="horizontal|vertical"
    android:targetCellHeight="1"
    android:targetCellWidth="5"
    android:updatePeriodMillis="1800000"
    android:widgetCategory="home_screen"
    android:widgetFeatures="reconfigurable" />
"""

private const val DISCREET_WIDGET_INFO_XML = """<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:configure="$WIDGET_CONFIG_ACTIVITY"
    android:initialLayout="@layout/clue_discreet_widget"
    android:minHeight="48dp"
    android:minResizeHeight="40dp"
    android:minResizeWidth="100dp"
    android:minWidth="120dp"
    android:previewLayout="@layout/clue_discreet_widget_preview"
    android:resizeMode="horizontal|vertical"
    android:targetCellHeight="1"
    android:targetCellWidth="2"
    android:updatePeriodMillis="1800000"
    android:widgetCategory="home_screen"
    android:widgetFeatures="reconfigurable" />
"""

private const val DASHBOARD_WIDGET_INFO_XML = """<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:configure="$WIDGET_CONFIG_ACTIVITY"
    android:initialLayout="@layout/clue_dashboard_widget"
    android:minHeight="164dp"
    android:minResizeHeight="132dp"
    android:minResizeWidth="220dp"
    android:minWidth="300dp"
    android:previewLayout="@layout/clue_dashboard_widget_preview"
    android:resizeMode="horizontal|vertical"
    android:targetCellHeight="2"
    android:targetCellWidth="5"
    android:updatePeriodMillis="1800000"
    android:widgetCategory="home_screen"
    android:widgetFeatures="reconfigurable" />
"""

/**
 * Adds three full-width Clue-styled home-screen widgets (Clue Compact, Clue Dashboard, and
 * Clue Discreet) with live previews, resize-aware graphics, and an on-device theme & opacity
 * configuration screen, while leaving Clue's built-in widgets untouched.
 */
@Suppress("unused")
val clueBetterWidgetsPatch = bytecodePatch(
    name = "Better widgets",
    description = "Adds Clue-styled home-screen widgets (Clue Compact, Clue Dashboard, and Clue Discreet) with live previews and an on-device theme & opacity configurator.",
    default = false,
) {
    compatibleWith(CLUE_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    val widgetTheme by stringOption(
        key = "widgetTheme",
        default = "auto",
        values = mapOf(
            "Auto (System Day/Night)" to "auto",
            "Clue Native" to "clue",
            "Clue Dark" to "dark",
            "AMOLED Black" to "amoled",
            "Transparent" to "transparent",
            "Material You (Android 12+)" to "material_you",
        ),
        title = "Default widget theme",
        description = "Default theme for new widgets (can be customized per widget on-device).",
        required = true,
    )

    dependsOn(
        resourcePatch {
            execute {
                val themeKey = widgetTheme ?: "auto"
                val previewPalette = paletteFor(if (themeKey == "auto") "clue" else themeKey)
                val lightPalette = paletteFor("clue")
                val darkPalette = paletteFor("dark")
                val amoledPalette = paletteFor("amoled")
                val transparentPalette = paletteFor("transparent")
                val materialPalette = paletteFor("material_you")

                // Write runtime card/tile shapes for every theme, phase badges/dots, layouts,
                // live preview layouts, and reconfigurable provider info XMLs.
                // Never write under res/values/ (ARSCLib throws XmlEncode on new values XMLs).
                val resDir = this["res", false]
                mapOf(
                    "drawable/clue_bg_light.xml" to buildRectShapeXml(lightPalette.bgSolid, lightPalette.bgStroke, 24),
                    "drawable/clue_bg_dark.xml" to buildRectShapeXml(darkPalette.bgSolid, darkPalette.bgStroke, 24),
                    "drawable/clue_bg_amoled.xml" to buildRectShapeXml(amoledPalette.bgSolid, amoledPalette.bgStroke, 24),
                    "drawable/clue_bg_transparent.xml" to buildRectShapeXml(transparentPalette.bgSolid, transparentPalette.bgStroke, 24),
                    "drawable/clue_bg_material_you.xml" to buildRectShapeXml(materialPalette.bgSolid, materialPalette.bgStroke, 24),
                    "drawable/clue_tile_light.xml" to buildRectShapeXml(lightPalette.tileSolid, lightPalette.tileStroke, 16),
                    "drawable/clue_tile_dark.xml" to buildRectShapeXml(darkPalette.tileSolid, darkPalette.tileStroke, 16),
                    "drawable/clue_tile_amoled.xml" to buildRectShapeXml(amoledPalette.tileSolid, amoledPalette.tileStroke, 16),
                    "drawable/clue_tile_transparent.xml" to buildRectShapeXml(transparentPalette.tileSolid, transparentPalette.tileStroke, 16),
                    "drawable/clue_tile_material_you.xml" to buildRectShapeXml(materialPalette.tileSolid, materialPalette.tileStroke, 16),
                    "drawable/clue_better_widget_badge_bg.xml" to buildRectShapeXml(previewPalette.badgeNeutralBg, null, 14),
                    "drawable/clue_badge_period_bg.xml" to buildRectShapeXml("#24E03034", null, 14),
                    "drawable/clue_badge_fertile_bg.xml" to buildRectShapeXml("#241C7898", null, 14),
                    "drawable/clue_badge_pms_bg.xml" to buildRectShapeXml("#247E57C2", null, 14),
                    "drawable/clue_dot_period.xml" to buildDotXml(previewPalette.periodColor),
                    "drawable/clue_dot_fertile.xml" to buildDotXml(previewPalette.fertileColor),
                    "drawable/clue_dot_pms.xml" to buildDotXml(previewPalette.pmsColor),
                    "drawable/clue_dot_neutral.xml" to buildDotXml(previewPalette.mutedColor),
                    "drawable/clue_preview_ring.xml" to buildPreviewRingVectorXml(previewPalette),
                    "drawable/clue_preview_bar.xml" to buildPreviewBarVectorXml(previewPalette),
                    "layout/clue_compact_widget.xml" to buildCompactLayoutXml(previewPalette, preview = false),
                    "layout/clue_compact_widget_preview.xml" to buildCompactLayoutXml(previewPalette, preview = true),
                    "layout/clue_discreet_widget.xml" to buildDiscreetLayoutXml(previewPalette, preview = false),
                    "layout/clue_discreet_widget_preview.xml" to buildDiscreetLayoutXml(previewPalette, preview = true),
                    "layout/clue_dashboard_widget.xml" to buildDashboardLayoutXml(previewPalette, preview = false),
                    "layout/clue_dashboard_widget_preview.xml" to buildDashboardLayoutXml(previewPalette, preview = true),
                    "xml/clue_compact_widget_info.xml" to COMPACT_WIDGET_INFO_XML,
                    "xml/clue_discreet_widget_info.xml" to DISCREET_WIDGET_INFO_XML,
                    "xml/clue_dashboard_widget_info.xml" to DASHBOARD_WIDGET_INFO_XML,
                ).forEach { (relPath, content) ->
                    val target = resDir.resolve(relPath)
                    target.parentFile?.mkdirs()
                    target.writeText(content)
                }

                // Register custom widget receivers and the on-device theme configuration activity.
                document("AndroidManifest.xml").use { doc ->
                    val appNode = doc.getElementsByTagName("application").item(0) as? Element ?: return@use

                    fun addWidgetReceiver(className: String, label: String, infoResource: String) {
                        val existing = doc.getElementsByTagName("receiver")
                        val alreadyAdded = (0 until existing.length).any { i ->
                            (existing.item(i) as? Element)?.getAttribute("android:name") == className
                        }
                        if (alreadyAdded) return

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
                        meta.setAttribute("android:resource", infoResource)
                        receiver.appendChild(meta)

                        appNode.appendChild(receiver)
                    }

                    addWidgetReceiver(
                        className = "app.template.extension.ClueCompactWidgetProvider",
                        label = "Clue Compact",
                        infoResource = "@xml/clue_compact_widget_info",
                    )
                    addWidgetReceiver(
                        className = "app.template.extension.ClueDashboardWidgetProvider",
                        label = "Clue Dashboard",
                        infoResource = "@xml/clue_dashboard_widget_info",
                    )
                    addWidgetReceiver(
                        className = "app.template.extension.ClueDiscreetWidgetProvider",
                        label = "Clue Discreet",
                        infoResource = "@xml/clue_discreet_widget_info",
                    )

                    val existingActivities = doc.getElementsByTagName("activity")
                    val configAlreadyAdded = (0 until existingActivities.length).any { i ->
                        (existingActivities.item(i) as? Element)?.getAttribute("android:name") == WIDGET_CONFIG_ACTIVITY
                    }
                    if (!configAlreadyAdded) {
                        val activity = doc.createElement("activity")
                        activity.setAttribute("android:name", WIDGET_CONFIG_ACTIVITY)
                        activity.setAttribute("android:exported", "true")
                        activity.setAttribute("android:label", "Widget Theme")
                        activity.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")

                        val filter = doc.createElement("intent-filter")
                        val action = doc.createElement("action")
                        action.setAttribute("android:name", "android.appwidget.action.APPWIDGET_CONFIGURE")
                        filter.appendChild(action)
                        activity.appendChild(filter)

                        appNode.appendChild(activity)
                    }
                }
            }
        },
    )

    execute {
        WidgetMainActivityOnCreateFingerprint.methodOrNull?.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $WIDGET_BRIDGE_CLASS->init(Landroid/content/Context;)V",
        )

        val themeKey = widgetTheme ?: "auto"
        WidgetThemeGetterFingerprint.methodOrNull?.addInstructions(
            0,
            """
                const-string v0, "$themeKey"
                return-object v0
            """.trimIndent(),
        )

        CurrentCycleResponseConstructorFingerprint.methodOrNull?.apply {
            addInstruction(
                instructions.lastIndex,
                "invoke-static/range { p0 .. p0 }, $WIDGET_BRIDGE_CLASS->onCurrentCycle(Ljava/lang/Object;)V",
            )
        }

        SymptomPredictionResponseConstructorFingerprint.methodOrNull?.apply {
            addInstruction(
                instructions.lastIndex,
                "invoke-static/range { p0 .. p0 }, $WIDGET_BRIDGE_CLASS->onSymptomPredictions(Ljava/lang/Object;)V",
            )
        }

        AnalysisConstructorFingerprint.methodOrNull?.apply {
            addInstruction(
                instructions.lastIndex,
                "invoke-static/range { p0 .. p0 }, $WIDGET_BRIDGE_CLASS->onAnalysis(Ljava/lang/Object;)V",
            )
        }
    }
}
