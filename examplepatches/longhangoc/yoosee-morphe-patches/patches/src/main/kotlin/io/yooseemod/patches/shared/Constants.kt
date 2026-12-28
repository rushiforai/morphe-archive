package io.yooseemod.patches.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    internal const val EXTENSION_CLASS = "Lio/yooseemod/extension/YooseeModSettings;"

    val COMPATIBILITY_YOOSEE = Compatibility(
        name = "Yoosee",
        packageName = "com.yoosee",
        appIconColor = 0x1677FF,
        targets = listOf(
            AppTarget(version = "6.48.1")
        )
    )
}
