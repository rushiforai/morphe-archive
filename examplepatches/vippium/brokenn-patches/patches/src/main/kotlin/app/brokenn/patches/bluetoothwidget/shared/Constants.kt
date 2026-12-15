package app.brokenn.patches.bluetoothwidget.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BLUETOOTH_WIDGET = Compatibility(
        name = "Bluetooth Audio Widget",
        packageName = "com.tom.bluetoothDevicesWidget",
        targets = listOf(
            AppTarget(version = "9.6.4"),
        ),
    )
}
