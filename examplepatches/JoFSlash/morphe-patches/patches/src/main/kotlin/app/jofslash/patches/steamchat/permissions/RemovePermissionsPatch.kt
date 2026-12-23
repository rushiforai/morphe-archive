package app.jofslash.patches.steamchat.permissions

import app.jofslash.patches.steamchat.shared.Constants.COMPATIBILITY_STEAM_CHAT
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.shared.removePermissions
import app.morphe.patcher.patch.resourcePatch

private val UNNEEDED = setOf(
    // The phone's number, identifiers and calls. Only unused library code asks for it.
    "android.permission.READ_PHONE_STATE",
    // Changing the phone's settings. The app never asks for it.
    "android.permission.WRITE_SETTINGS",
    // Where the install came from.
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

@Suppress("unused")
val removeUnneededPermissionsPatch = resourcePatch(
    name = "Remove unneeded permissions",
    description = "Removes the permissions the chat doesn't need: the phone's state, changing system settings and " +
            "the Google Play install referrer. The camera, microphone, photos and notifications stay.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_STEAM_CHAT)

    execute {
        editManifest { it.removePermissions(UNNEEDED) }
    }
}
