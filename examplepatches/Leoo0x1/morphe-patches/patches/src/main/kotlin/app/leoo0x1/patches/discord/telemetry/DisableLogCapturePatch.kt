package app.leoo0x1.patches.discord.telemetry

import app.leoo0x1.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.leoo0x1.patches.discord.shared.mutableMethod
import app.leoo0x1.patches.discord.shared.stubVoid
import app.morphe.patcher.patch.patch

/**
 * Discord runs `/system/bin/logcat` in a loop and keeps a 50 KiB ring buffer of the
 * app's log output, which is attached to every crash report and readable from JavaScript.
 *
 * The thread that spawns logcat never starts after this patch.
 */
@Suppress("unused")
val disableLogCapturePatch = patch(
    name = "Disable logcat capture",
    description = "Stops Discord from continuously reading the app's logcat output, which " +
        "is uploaded with crash reports. Message fragments, channel IDs and URLs were " +
        "part of that buffer."
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    execute {
        mutableMethod(
            "Lcom/discord/crash_reporting/system_logs/SystemLogCapture;",
            "startThread",
            "Landroid/content/Context;"
        ).stubVoid()
    }
}
