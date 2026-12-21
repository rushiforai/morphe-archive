// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.misc.phoenix

@Suppress("unused")
val logPhoenixBridgePatch = phoenixFeaturePatch(
    name = "Log Phoenix bridge",
    description = "Logs Phoenix's requests, gateway events and views to logcat, for finding what a patch can " +
            "match after a Discord update. The log holds links, messages and other account data.",
    feature = "phoenix/BridgeLog;->logBridge",
    default = false
)
