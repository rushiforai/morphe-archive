// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/KeepScreenAwakePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Keep screen awake + Sleep Timer lifecycle

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

internal object PlayerActivityFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/mediaclient/ui/player/PlayerActivity;",
    name = "onCreate",
)

@Suppress("unused")
val keepScreenAwakePatch = bytecodePatch(
    name = "Keep screen awake & Sleep timer",
    description = "Applies FLAG_KEEP_SCREEN_ON during playback and connects the in-app Sleep Timer to PlayerActivity. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.KEEP_SCREEN_AWAKE)
        // Verify PlayerActivity exists in target APK; NetflixLifecycleController already dispatches
        // onPlayerResume/onPlayerDestroy cleanly via Application.ActivityLifecycleCallbacks (zero double-calls).
        PlayerActivityFingerprint.methodOrNull
            ?: throw PatchException("Netflix PlayerActivity not found")
    }
}
