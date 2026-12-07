// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/SquarePlayerWidgetPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Compact 2x2 dark square home-screen player widget
// Inspired by Allvoid/arsound SquarePlayerWidgetPatch (GPL-3.0).

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SQUARE_WIDGET_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SQUARE_WIDGET_NAME
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.el
import app.zaxor.patches.soundcloud.shared.ensureMediaMetadataHooked
import app.zaxor.patches.soundcloud.shared.ensureMediaSessionPlaybackStateHooked
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import org.w3c.dom.Element

private val WIDGET_BG_XML = """
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#FF161616" />
    <corners android:radius="20dp" />
</shape>
""".trimIndent() + "\n"

private val WIDGET_SCRIM_XML = """
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient
        android:angle="90"
        android:startColor="#E6000000"
        android:centerColor="#66000000"
        android:endColor="#1A000000" />
    <corners android:radius="20dp" />
</shape>
""".trimIndent() + "\n"

private fun widgetVectorXml(pathData: String): String = """
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="$pathData" />
</vector>
""".trimIndent() + "\n"

private val WIDGET_LAYOUT_XML = """
<?xml version="1.0" encoding="utf-8"?>
<RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/zaxor_sc_widget_bg">

    <ImageView
        android:id="@+id/zaxor_sw_cover"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:scaleType="centerCrop"
        android:contentDescription="Cover" />

    <ImageView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:src="@drawable/zaxor_sc_widget_scrim"
        android:scaleType="fitXY"
        android:importantForAccessibility="no" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_alignParentBottom="true"
        android:orientation="vertical"
        android:padding="12dp">

        <TextView
            android:id="@+id/zaxor_sw_title"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:ellipsize="end"
            android:maxLines="1"
            android:text="SoundCloud X0R"
            android:textColor="#FFFFFFFF"
            android:textSize="13sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/zaxor_sw_artist"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:ellipsize="end"
            android:maxLines="1"
            android:text="Tap to open"
            android:textColor="#CCFFFFFF"
            android:textSize="11sp" />

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:gravity="center"
            android:orientation="horizontal">

            <ImageButton
                android:id="@+id/zaxor_sw_prev"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:background="@android:color/transparent"
                android:contentDescription="Previous"
                android:src="@drawable/zaxor_sc_widget_prev" />

            <ImageButton
                android:id="@+id/zaxor_sw_play"
                android:layout_width="42dp"
                android:layout_height="42dp"
                android:layout_marginStart="10dp"
                android:layout_marginEnd="10dp"
                android:background="@android:color/transparent"
                android:contentDescription="Play or Pause"
                android:src="@drawable/zaxor_sc_widget_play" />

            <ImageButton
                android:id="@+id/zaxor_sw_next"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:background="@android:color/transparent"
                android:contentDescription="Next"
                android:src="@drawable/zaxor_sc_widget_next" />
        </LinearLayout>
    </LinearLayout>
</RelativeLayout>
""".trimIndent() + "\n"

private val WIDGET_INFO_XML = """
<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:initialLayout="@layout/zaxor_sc_widget_square"
    android:minWidth="110dp"
    android:minHeight="110dp"
    android:targetCellWidth="2"
    android:targetCellHeight="2"
    android:resizeMode="horizontal|vertical"
    android:updatePeriodMillis="0"
    android:widgetCategory="home_screen" />
""".trimIndent() + "\n"

@Suppress("unused")
val squarePlayerWidgetPatch = patch(
    name = "Compact 2×2 square player widget",
    description = "Adds a compact 2×2 dark square home-screen player widget synced live with track artwork, title, artist, and media transport controls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SQUARE_PLAYER_WIDGET)
        ensureMediaMetadataHooked()
        ensureMediaSessionPlaybackStateHooked()

        val files = mapOf(
            "res/drawable/zaxor_sc_widget_bg.xml" to WIDGET_BG_XML,
            "res/drawable/zaxor_sc_widget_scrim.xml" to WIDGET_SCRIM_XML,
            "res/drawable/zaxor_sc_widget_play.xml" to widgetVectorXml("M8,5v14l11,-7z"),
            "res/drawable/zaxor_sc_widget_pause.xml" to widgetVectorXml("M6,19h4V5H6v14zm8,-14v14h4V5h-4z"),
            "res/drawable/zaxor_sc_widget_prev.xml" to widgetVectorXml("M6,6h2v12H6zm3.5,6l8.5,6V6z"),
            "res/drawable/zaxor_sc_widget_next.xml" to widgetVectorXml("M6,18l8.5,-6L6,6v12zM16,6v12h2V6h-2z"),
            "res/layout/zaxor_sc_widget_square.xml" to WIDGET_LAYOUT_XML,
            "res/xml/zaxor_sc_widget_square_info.xml" to WIDGET_INFO_XML,
        )
        files.forEach { (path, content) ->
            val f = resourceFile(path)
            f.parentFile?.mkdirs()
            f.writeText(content)
        }

        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("SoundCloud AndroidManifest.xml missing <application> element.")
            val receivers = app.getElementsByTagName("receiver")
            val exists = (0 until receivers.length).any {
                (receivers.item(it) as? Element)?.getAttribute("android:name") == SQUARE_WIDGET_NAME
            }
            if (!exists) {
                app.appendChild(
                    manifest.el(
                        "receiver",
                        "android:name" to SQUARE_WIDGET_NAME,
                        "android:exported" to "true",
                        "android:label" to "SoundCloud X0R 2×2",
                        children = listOf(
                            manifest.el(
                                "intent-filter",
                                children = listOf(
                                    manifest.el("action", "android:name" to "android.appwidget.action.APPWIDGET_UPDATE"),
                                ),
                            ),
                            manifest.el(
                                "meta-data",
                                "android:name" to "android.appwidget.provider",
                                "android:resource" to "@xml/zaxor_sc_widget_square_info",
                            ),
                        ),
                    ),
                )
            }
        }

        exactMethodOrNull(
            "${SC_ROOT}playback/widget/PlayerWidgetPresenter;",
            name = "b",
            returnType = "V",
            parameters = listOf("Landroid/widget/RemoteViews;"),
        )?.addInstruction(
            0,
            "invoke-static { p0, p1 }, $SQUARE_WIDGET_CLASS->onPlayerWidget(Ljava/lang/Object;Landroid/widget/RemoteViews;)V",
        )
    }
}
