package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableBluetoothTogglePatch = bytecodePatch(
    name = "Disable Bluetooth Toggle",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/bluetooth/BluetoothAdapter;",
            setOf("enable", "disable"),
        )
        if (patched > 0) logger.info("Disable Bluetooth Toggle: neutralized $patched call(s)")
        else logger.warning("Disable Bluetooth Toggle: no matching calls found. No changes applied.")
    }
}
