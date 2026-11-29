package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablebluetoothheadsetconnectPatch = bytecodePatch(
    name = "Disable Bluetooth Headset Connect",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/bluetooth/BluetoothHeadset;",
            setOf("connect", "connectHeadset"),
        )
        if (patched > 0) logger.info("Disable Bluetooth Headset Connect: neutralized $patched call(s)")
        else logger.warning("Disable Bluetooth Headset Connect: no matching calls found. No changes applied.")
    }
}
