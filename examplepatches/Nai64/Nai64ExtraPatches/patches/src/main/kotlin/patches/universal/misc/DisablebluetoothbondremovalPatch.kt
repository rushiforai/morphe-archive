package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablebluetoothbondremovalPatch = bytecodePatch(
    name = "Disable Bluetooth Bond Removal",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/bluetooth/BluetoothDevice;",
            setOf("removeBond"),
        )
        if (patched > 0) logger.info("Disable Bluetooth Bond Removal: neutralized $patched call(s)")
        else logger.warning("Disable Bluetooth Bond Removal: no matching calls found. No changes applied.")
    }
}
