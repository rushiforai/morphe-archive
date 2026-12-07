package app.fyfix.patches.hidive.telemetry

import app.fyfix.patches.hidive.shared.Constants.COMPATIBILITY_HIDIVE
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private const val CONVIVA_PLUGIN = "Lcom/diceplatform/doris/analytics/conviva/ConvivaPlugin;"

/**
 * Every method of the Doris Conviva plugin that can reach the Conviva SDK.
 * All of them return void, so each one can be skipped and the plugin object
 * stays valid for the player.
 */
private val CONVIVA_PLUGIN_METHODS = setOf(
    "initSdk",
    "startMonitoring",
    "releaseSdk",
    "onAdEvent",
    "onError",
    "onPlayWhenReadyChanged",
    "onPlaybackStateChanged",
    "onTracksChanged",
    "release",
)

/**
 * The Doris player reports quality of experience data to Conviva. The plugin
 * is created for every playback session and its constructor calls initSdk,
 * so skipping the whole plugin keeps the SDK dormant.
 */
@Suppress("unused")
val disablePlayerTelemetryPatch = patch(
    name = "Disable player telemetry",
    description = "Stops the player's Conviva analytics plugin, so playback quality, " +
        "viewer and ad measurements are no longer reported.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HIDIVE)

    execute {
        mutableClassDefBy(CONVIVA_PLUGIN).methods
            .filter { it.name in CONVIVA_PLUGIN_METHODS && it.returnType == "V" }
            .forEach { it.returnEarly() }
    }
}
