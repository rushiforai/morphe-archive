package app.morphe.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val BROBUDDY_PACKAGE_NAME = "com.brobuddy.game"
    const val BROBUDDY_TARGET_VERSION = "1.0.3"

    val COMPATIBILITY_BROBUDDY = Compatibility(
        name = "BroBuddy",
        packageName = BROBUDDY_PACKAGE_NAME,
        description = "BroBuddy game patch",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF6B35,
        targets = listOf(
            AppTarget(
                version = BROBUDDY_TARGET_VERSION,
                isExperimental = false,
                description = "BroBuddy: Ragdoll Game v1.0.3",
            )
        )
    )

    const val ON_RAFT_PACKAGE_NAME = "com.on.raft"
    const val ON_RAFT_TARGET_VERSION = "1.0.2"

    val COMPATIBILITY_ON_RAFT = Compatibility(
        name = "On Raft",
        packageName = ON_RAFT_PACKAGE_NAME,
        description = "On Raft game patch",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x00A8FF,
        targets = listOf(
            AppTarget(
                version = ON_RAFT_TARGET_VERSION,
                isExperimental = false,
                description = "On Raft v1.0.2",
            )
        )
    )

    const val MURDERHILL_PACKAGE_NAME = "com.murder.hill"
    const val MURDERHILL_TARGET_VERSION = "1.0.5"

    val COMPATIBILITY_MURDERHILL = Compatibility(
        name = "Murderhill",
        packageName = MURDERHILL_PACKAGE_NAME,
        description = "Murderhill game patch",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xE53935,
        targets = listOf(
            AppTarget(
                version = MURDERHILL_TARGET_VERSION,
                isExperimental = false,
                description = "Murderhill v1.0.5",
            )
        )
    )
}
