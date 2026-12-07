// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/QueueSwipeActionsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Left-swipe on Up Next queue rows to Play Next
// Portions derived from Allvoid/arsound QueueSwipePatch (GPL-3.0).

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.QUEUE_SWIPE_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensurePlayQueueManagerCaptured
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.insertBeforeLastReturnVoid
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val queueSwipeActionsPatch = patch(
    name = "Swipe left in Up Next to Play Next",
    description = "Adds a left-swipe gesture on Up Next play queue rows to immediately queue that track as Play Next while keeping stock right-swipe remove.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.QUEUE_SWIPE_ACTIONS)
        ensurePlayQueueManagerCaptured()

        exactMethodOrNull(
            "${SC_ROOT}nextup/TrackPlayQueueItemRenderer\$TrackPlayQueueItemViewHolder;",
            name = "bindItem",
            returnType = "V",
            parameters = listOf("Ljava/lang/Object;"),
        )?.insertBeforeLastReturnVoid(
            "invoke-static/range { p0 .. p1 }, $QUEUE_SWIPE_CLASS->onBind(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}
