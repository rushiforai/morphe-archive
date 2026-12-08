package app.morphe.patches.jambus.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_JAM_BUS = Compatibility(
        name = "Jam Bus Sandfall",
        packageName = "bus.sand.fall.jam.loop.traffic.flow",
        // Play installs the game as a split bundle.
        apkFileType = ApkFileType.APKM,
        targets = listOf(
            AppTarget(version = "41.0"),
        ),
    )
}
