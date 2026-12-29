package app.zenpinball.patches.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ZENPINBALL = Compatibility(
        name = "Zen Pinball",
        packageName = "com.zenstudios.ZenPinball",
        appIconColor = 0x800000,
        targets = listOf(
            AppTarget(version = "1.49.3")
        )
    )

    val COMPATIBILITY_ALIENS_PINBALL = Compatibility(
        name = "Aliens vs. Pinball",
        packageName = "com.zenstudios.alienpinball",
        appIconColor = 0x2E5E2E,
        signatures = setOf("22cba7624179f75bf8bf2cb8fb261a22f6f56aecd6e7e03abbee05f05f509627"),
        targets = listOf(
            AppTarget(version = "1.1.9"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
