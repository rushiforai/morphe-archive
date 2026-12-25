package app.morphe.patches.torque.network

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.torque.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.torque.shared.Constants.COMPATIBILITY_TORQUE_PRO
import app.morphe.util.setExtensionIsPatchIncluded

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/DisableNetworkPatch;"

@Suppress("unused")
val disableNetworkPatch = bytecodePatch(
    name = "Disable network",
    description = "Blocks all network access except Wi-Fi OBD adapters and other devices on your local network. " +
            "Map tiles, theme downloads, and web upload to a server outside your local network stop working.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TORQUE_PRO)

    dependsOn(networkHookPatch)

    execute {
        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
