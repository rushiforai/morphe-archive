package app.leoo0x1.patches.discord.hardening

import app.leoo0x1.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * `DiscordRpcService` is exported, has no permission and its `connect` call never checks
 * the calling UID, so any installed app can bind it and feed frames into the RPC pipeline.
 *
 * `IncomingCallActivity` is exported as well, so any app can launch Discord's call UI
 * with crafted extras. Discord opens it from its own notification and, for self-managed
 * calls, from its own process, so it does not need to be exported.
 */
private val UNEXPORTED_COMPONENTS = listOf(
    "service" to "com.discord.socialrpc.DiscordRpcService",
    "activity" to "com.discord.notifications.renderer.IncomingCallActivity",
)

/**
 * Removes the exported surface of components that are only ever used inside the app.
 */
@Suppress("unused")
val hardenExportedComponentsPatch = patch(
    name = "Harden exported components",
    description = "Stops other apps from binding Discord's RPC service, which accepts " +
        "connections from any caller, and from launching its incoming call screen. Both " +
        "components keep working for Discord itself."
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            UNEXPORTED_COMPONENTS.forEach { (tag, name) ->
                manifest.elements(tag)
                    .filter { it.attribute("android:name") == name }
                    .toList()
                    .forEach { it.setAttribute("android:exported", "false") }
            }
        }
    }
}
