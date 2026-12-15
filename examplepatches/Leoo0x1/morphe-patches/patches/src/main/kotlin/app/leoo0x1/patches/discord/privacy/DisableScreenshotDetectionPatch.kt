package app.leoo0x1.patches.discord.privacy

import app.leoo0x1.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.leoo0x1.patches.discord.shared.mutableMethod
import app.leoo0x1.patches.discord.shared.stubVoid
import app.morphe.patcher.patch.patch

/**
 * Discord registers a `ContentObserver` on `MediaStore.Images` to notice screenshots.
 * Once registered, the app reads the name, path and date of images in shared storage
 * whenever a new one appears.
 *
 * `ScreenshotContentObserver.connect()` is the actual `registerContentObserver` call;
 * `ScreenshotDetector` only calls it. The "share your screenshot?" prompt disappears.
 */
@Suppress("unused")
val disableScreenshotDetectionPatch = patch(
    name = "Disable screenshot detection",
    description = "Stops Discord from watching MediaStore for screenshots, so it no longer " +
        "reads the names, paths and dates of images in shared storage."
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    execute {
        mutableMethod(
            "Lcom/discord/bug_reporter/ScreenshotContentObserver;",
            "connect"
        ).stubVoid()
    }
}
