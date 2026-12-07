// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/SyncedLyricsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Synced LRCLIB lyrics viewer & real MediaMetadata capture
// Inspired by Allvoid/arsound LyricsPatch (GPL-3.0).

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.LYRICS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureExoPlayerPlayHooked
import app.zaxor.patches.soundcloud.shared.ensureMediaMetadataHooked
import app.zaxor.patches.soundcloud.shared.ensurePlayerPageBindHooked
import app.zaxor.patches.soundcloud.shared.ensureProgressChangedHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

private val LYRICS_ICON_XML = """
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M4,6h12v2H4V6zM4,10h12v2H4v-2zM4,14h8v2H4v-2zM18,6v8.18c-0.31,-0.11 -0.65,-0.18 -1,-0.18 -1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3V8h3V6h-5z" />
</vector>
""".trimIndent() + "\n"

@Suppress("unused")
val syncedLyricsPatch = patch(
    name = "Synced Lyrics (LRCLIB) & real track metadata",
    description = "Adds a 1-tap Lyrics button directly on the full-screen player, fetches synced LRC and plain lyrics from open LRCLIB with live line highlight & tap-to-seek, and feeds real track titles into Listening Stats.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SYNCED_LYRICS)
        ensureExoPlayerPlayHooked()
        ensureProgressChangedHooked()
        ensureMediaMetadataHooked()

        val iconFile = resourceFile("res/drawable/zaxor_sc_lyrics.xml")
        iconFile.parentFile?.mkdirs()
        iconFile.writeText(LYRICS_ICON_XML)

        val topBarLayout = "res/layout/player_vertical_top_bar.xml"
        if (resourceFile(topBarLayout).isFile) {
            document(topBarLayout).use { doc ->
                val root = doc.documentElement
                val existing = (0 until root.childNodes.length).any {
                    val attrs = root.childNodes.item(it).attributes
                    attrs?.getNamedItem("android:id")?.nodeValue?.endsWith("zaxor_lyrics_btn") == true
                }
                if (!existing) {
                    val btn = doc.createElement("ImageButton").apply {
                        setAttribute("android:id", "@+id/zaxor_lyrics_btn")
                        setAttribute("android:visibility", "gone")
                        setAttribute("android:layout_marginTop", "@dimen/top_margin_icon")
                        setAttribute("app:layout_goneMarginTop", "@dimen/top_margin_icon")
                        setAttribute("app:layout_constraintEnd_toEndOf", "parent")
                        setAttribute("app:layout_constraintStart_toStartOf", "parent")
                        setAttribute("app:layout_constraintTop_toBottomOf", "@id/media_route_button")
                        setAttribute("app:srcCompat", "@drawable/zaxor_sc_lyrics")
                        setAttribute("app:tint", "@color/black")
                        setAttribute("style", "@style/PlayerTopActionIcon")
                    }
                    root.appendChild(btn)
                }
            }
        }

        // TrackPagePresenter.i(View, PlayerItem): bind & wire the 1-tap in-player Lyrics button (shared idempotent hook).
        ensurePlayerPageBindHooked()
    }
}
