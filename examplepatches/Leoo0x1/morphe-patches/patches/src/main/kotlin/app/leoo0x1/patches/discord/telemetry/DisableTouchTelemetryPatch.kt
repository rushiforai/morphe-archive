package app.leoo0x1.patches.discord.telemetry

import app.leoo0x1.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.leoo0x1.patches.discord.shared.mutableMethod
import app.leoo0x1.patches.discord.shared.stubVoid
import app.morphe.patcher.patch.patch

/**
 * `TouchEventAnalyticsModule` is the only thing that enables `TouchLogger`, and it is
 * enabled from JavaScript at runtime. While enabled, every tap is recorded with its
 * coordinates, the view class and identifier, and channel/DM/thread IDs inferred from
 * the view hierarchy.
 *
 * Both module methods become no-ops, so the logger is never attached and it can never
 * be turned on by the JavaScript bundle or a remote experiment.
 */
@Suppress("unused")
val disableTouchTelemetryPatch = patch(
    name = "Disable touch telemetry",
    description = "Stops Discord from recording taps and inferring which conversation " +
        "was touched, by making the touch analytics module inert in both directions."
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    execute {
        val module = "Lcom/discord/analytics/touch/TouchEventAnalyticsModule;"

        mutableMethod(module, "enableTouchLogging").stubVoid()
        mutableMethod(module, "disableTouchLogging").stubVoid()
    }
}
