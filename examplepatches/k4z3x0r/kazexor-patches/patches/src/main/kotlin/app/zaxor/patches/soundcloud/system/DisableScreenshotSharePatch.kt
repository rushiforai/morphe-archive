// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/DisableScreenshotSharePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Disable intrusive 'Share screenshot' popup & Android 14+ detection
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.FiresOn
import app.zaxor.patches.soundcloud.shared.GuardExit
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.RUNTIME_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethod
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.insertGuard
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val disableScreenshotSharePatch = patch(
    name = "Disable screenshot share sheet",
    description = "Disables Android 14+ screenshot capture callbacks and the pop-up 'Share screenshot' sheet.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.DISABLE_SCREENSHOT_SHARE)

        val controller = "${SC_ROOT}architecture/screenshots/ScreenshotsController;"
        exactMethod(
            controller,
            name = "e",
            parameters = listOf(
                "Landroid/view/Window;",
                "${SC_ROOT}architecture/screenshots/ScreenToCapture;",
                "${SC_ROOT}architecture/screenshots/ScreenshotCapturedEvent;",
            ),
        ).insertGuard(
            call = "invoke-static {}, $RUNTIME_CLASS->shouldShareScreenshot()Z",
            exit = GuardExit.ReturnVoid,
            fires = FiresOn.FALSE,
        )

        listOf("d", "f").forEach { name ->
            exactMethodOrNull(
                controller,
                name = name,
                parameters = listOf("Landroidx/fragment/app/FragmentActivity;", "Landroid/app/Activity\$ScreenCaptureCallback;"),
            )?.insertGuard(
                call = "invoke-static { p1 }, $RUNTIME_CLASS->allowScreenshotCallback(Ljava/lang/Object;)Z",
                exit = GuardExit.ReturnVoid,
                fires = FiresOn.FALSE,
            )
        }
    }
}
