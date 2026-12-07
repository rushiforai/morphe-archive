// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/SleepTimerPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Circular Sleep Timer in Track Menu with 30s fade-out & end-of-track mode
// Portions derived from 2kshoka/morphe-patches (GPL-3.0).

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.addStringResourceIfMissing
import app.zaxor.patches.soundcloud.shared.ensureExoPlayerPlayHooked
import app.zaxor.patches.soundcloud.shared.ensureSleepTimerTrackMenuHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

private val SLEEP_TIMER_ICON_XML = """
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="?android:attr/textColorPrimary">
    <group
        android:pivotX="12"
        android:pivotY="12"
        android:scaleX="1.05"
        android:scaleY="1.05">
        <path
            android:pathData="M12,3.6a8.4,8.4 0,1 1,0 16.8a8.4,8.4 0,1 1,0 -16.8z"
            android:strokeWidth="1.6"
            android:strokeColor="#FFFFFFFF" />
        <path
            android:pathData="M12,7.4V12L15.3,14.1"
            android:strokeWidth="1.6"
            android:strokeLineCap="round"
            android:strokeLineJoin="round"
            android:strokeColor="#FFFFFFFF" />
    </group>
</vector>
""".trimIndent() + "\n"

@Suppress("unused")
val sleepTimerPatch = patch(
    name = "Sleep timer in track menu",
    description = "Adds a bilingual circular sleep timer to the track menu with saved presets, end-of-current-track mode, +5 min quick extend, and smooth 30-second fade-out.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SLEEP_TIMER)
        addStringResourceIfMissing("zaxor_sc_sleep_timer", "Sleep timer")

        val iconFile = resourceFile("res/drawable/zaxor_sc_sleep_timer_icon.xml")
        iconFile.parentFile?.mkdirs()
        iconFile.writeText(SLEEP_TIMER_ICON_XML)

        ensureExoPlayerPlayHooked()
        ensureSleepTimerTrackMenuHooked()
    }
}
