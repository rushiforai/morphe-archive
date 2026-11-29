package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablebluetoothnamechangePatch = bytecodePatch(
    name = "Disable Bluetooth Name Change",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/bluetooth/BluetoothAdapter;",
            setOf("setName"),
        )
        if (patched > 0) logger.info("Disable Bluetooth Name Change: neutralized $patched call(s)")
        else logger.warning("Disable Bluetooth Name Change: no matching calls found. No changes applied.")
    }
}
