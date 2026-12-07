// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/PlayModeNotificationPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Notification rate-limit pacing & 5-mode Play Mode controller
// Portions derived from Allvoid/arsound PlayModePatch (GPL-3.0).

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.EXTENSION_PREFIX
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.PLAY_MODE_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureMediaSessionPlaybackStateHooked
import app.zaxor.patches.soundcloud.shared.ensurePlayQueueManagerCaptured
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.localRegisterCount
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.stringConstants

private val MODE_ICONS = mapOf(
    "zaxor_sc_mode_order" to "M3,7h13l-2.5,-2.5L15,3l5,5 -5,5 -1.5,-1.5L16,9H3V7zM3,15h13l-2.5,-2.5L15,11l5,5 -5,5 -1.5,-1.5L16,17H3v-2z",
    "zaxor_sc_mode_repeat_all" to "M7,7h10v3l4,-4 -4,-4v3H5v6h2V7zM17,17H7v-3l-4,4 4,4v-3h12v-6h-2v4z",
    "zaxor_sc_mode_repeat_one" to "M7,7h10v3l4,-4 -4,-4v3H5v6h2V7zM17,17H7v-3l-4,4 4,4v-3h12v-6h-2v4zM13,15V9h-1l-2,1v1h1.5v4H13z",
    "zaxor_sc_mode_shuffle" to "M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41zM14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5V4h-5.5zM14.83,13.41l-1.41,1.41 3.13,3.13L14.5,20H20v-5.5l-2.04,2.04 -3.13,-3.13z",
    "zaxor_sc_mode_shuffle_repeat" to "M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41zM14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5V4h-5.5zM17,17v-2h2v4h-4v-2h2z",
)

private fun vectorIconXml(pathData: String): String = """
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

@Suppress("unused")
val playModeNotificationPatch = patch(
    name = "Notification pacing & Play Mode control",
    description = "Paces media notification updates under Android's 5/sec drop limit when skipping rapidly and adds a live 1-tap 5-mode Repeat/Shuffle button directly on the media notification, lock screen, and SoundCloud X0R.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.PLAY_MODE_NOTIFICATION)
        ensurePlayQueueManagerCaptured()

        // 1. Write the 5 dynamic Play Mode vector icons for MediaSession custom action.
        MODE_ICONS.forEach { (name, pathData) ->
            val f = resourceFile("res/drawable/$name.xml")
            f.parentFile?.mkdirs()
            f.writeText(vectorIconXml(pathData))
        }

        val notifManager = "${SC_ROOT}playback/players/MediaNotificationManager;"

        // 2. MediaNotificationManager.d() rebuilds & posts the notification; pace under Android's 5/sec cap.
        exactMethodOrNull(
            notifManager,
            name = "d",
            returnType = "V",
            parameters = emptyList(),
        )?.let { method ->
            if (method.localRegisterCount() >= 1) {
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $PLAY_MODE_CLASS->shouldDeferNotification(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :zaxor_sc_post_notif_now
                        return-void
                        :zaxor_sc_post_notif_now
                        nop
                    """.trimIndent(),
                )
            }
        }

        // 3. MediaNotificationManager.b() starts foreground notification; c() stops it.
        exactMethodOrNull(
            notifManager,
            name = "b",
            returnType = "V",
            parameters = emptyList(),
        )?.addInstruction(0, "invoke-static {}, $PLAY_MODE_CLASS->onNotificationStart()V")

        exactMethodOrNull(
            notifManager,
            name = "c",
            returnType = "V",
            parameters = emptyList(),
        )?.addInstruction(0, "invoke-static {}, $PLAY_MODE_CLASS->onNotificationStop()V")

        // 4. MediaService.p(PlaybackStateCompat): idempotent shared hook (coexists safely with Android Auto).
        ensureMediaSessionPlaybackStateHooked()

        // 5. Intercept ACTION_CYCLE_PLAY_MODE in SoundCloud's MediaSession custom-action handler.
        var customActionTarget: Pair<String, String>? = null
        classDefForEach { cls ->
            if (customActionTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation != null && m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
                ) {
                    val strings = m.stringConstants()
                    if ("com.soundcloud.android.playback.action.ACTION_LIKE_TRACK" in strings &&
                        "com.soundcloud.android.playback.action.ACTION_STOP_CAST" in strings
                    ) {
                        customActionTarget = cls.type to m.name
                        return@classDefForEach
                    }
                }
            }
        }
        customActionTarget?.let { (owner, mName) ->
            mutableClassDefBy(owner).methods.firstOrNull {
                it.name == mName && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            }?.let { method ->
                if (method.localRegisterCount() >= 1) {
                    method.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { p1 .. p1 }, $PLAY_MODE_CLASS->onCustomAction(Ljava/lang/String;)Z
                            move-result v0
                            if-eqz v0, :zaxor_sc_custom_action_pass
                            return-void
                            :zaxor_sc_custom_action_pass
                            nop
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}
