package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablebluetootha2DPconnectPatch = bytecodePatch(
    name = "Disable Bluetooth A2DP Connect",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/bluetooth/BluetoothA2dp;",
            setOf("connect"),
        )
        if (patched > 0) logger.info("Disable Bluetooth A2DP Connect: neutralized $patched call(s)")
        else logger.warning("Disable Bluetooth A2DP Connect: no matching calls found. No changes applied.")
    }
}
