package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablebluetoothdiscoverycancelPatch = bytecodePatch(
    name = "Disable Bluetooth Discovery Cancel",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/bluetooth/BluetoothAdapter;",
            setOf("cancelDiscovery"),
        )
        if (patched > 0) logger.info("Disable Bluetooth Discovery Cancel: neutralized $patched call(s)")
        else logger.warning("Disable Bluetooth Discovery Cancel: no matching calls found. No changes applied.")
    }
}
