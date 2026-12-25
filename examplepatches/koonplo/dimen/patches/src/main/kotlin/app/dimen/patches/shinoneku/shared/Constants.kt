package app.dimen.patches.shinoneku.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SHINONEKU = Compatibility(
        name = "シノネク", // Launcher label (@string/app_name_launcher).
        packageName = "jp.hpgames.Nexus",
        targets = listOf(
            // Any version; relies on AArch64 instruction matching (tested on 1.1.0–1.2.0, Unity 6000.3.23f1).
            AppTarget(
                version = null,
                versionCodes = null,
                description = "Tested on 1.1.0–1.2.0 (Unity 6000.3.23f1).",
            ),
        ),
    )
}
