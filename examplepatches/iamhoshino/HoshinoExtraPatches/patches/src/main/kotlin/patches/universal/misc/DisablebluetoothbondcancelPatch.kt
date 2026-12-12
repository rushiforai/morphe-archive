package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablebluetoothbondcancelPatch = bytecodePatch(
    name = "Disable Bluetooth Bond Cancel",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/bluetooth/BluetoothDevice;",
            setOf("cancelBondProcess"),
        )
        if (patched > 0) logger.info("Disable Bluetooth Bond Cancel: neutralized $patched call(s)")
        else logger.warning("Disable Bluetooth Bond Cancel: no matching calls found. No changes applied.")
    }
}
