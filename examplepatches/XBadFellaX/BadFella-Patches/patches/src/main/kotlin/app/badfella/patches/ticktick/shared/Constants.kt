package app.badfella.patches.ticktick.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val TICKTICK_PACKAGE = "com.ticktick.task"
    /** Original signing certificate SHA-1 (CN=Jun Yuan / Dayup.org) used for microG identity. */
    const val TICKTICK_SIGNATURE = "6711de2604b48fc736cbb9e29b8eb834651605b3"

    val COMPATIBILITY_TICKTICK = Compatibility(
        name = "TickTick",
        packageName = TICKTICK_PACKAGE,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4870F8,
        targets = listOf(
            AppTarget(version = "8.3.1.1", versionCode = 8311, description = "Version 8.3.1.1, build 8311."),
            AppTarget(version = "8.3.2.0", versionCode = 8320, description = "Version 8.3.2.0, build 8320."),
            AppTarget(version = "8.3.3.1", versionCode = 8331, description = "Version 8.3.3.1, build 8331."),
        ),
    )
}
