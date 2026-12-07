// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/HorizontalSwipeSeekPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / MX-Player-style horizontal drag-to-seek gesture

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val horizontalSwipeSeekPatch = bytecodePatch(
    name = "Horizontal swipe-to-seek gesture",
    description = "Drag horizontally anywhere on PlayerActivity to scrub forward or backward with a live timestamp delta HUD (MX Player style). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch, playerSwipeGesturesPatch, playerABLoopPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.HORIZONTAL_SWIPE_SEEK)
    }
}
