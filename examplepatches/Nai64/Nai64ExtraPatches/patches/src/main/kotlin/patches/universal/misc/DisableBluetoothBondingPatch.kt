package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableBluetoothBondingPatch = bytecodePatch(
    name = "Disable Bluetooth Bonding",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/bluetooth/BluetoothDevice;",
            setOf("createBond"),
        )
        if (patched > 0) logger.info("Disable Bluetooth Bonding: neutralized $patched call(s)")
        else logger.warning("Disable Bluetooth Bonding: no matching calls found. No changes applied.")
    }
}
