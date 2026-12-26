// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /** X (Twitter). Hooks target Media3/Compose structure, so new versions usually keep working. */
    val COMPATIBILITY_X = Compatibility(
        name = "X",
        packageName = "com.twitter.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(version = "12.53.0-prod.01", minSdk = 28),
            AppTarget(version = "12.50.0-prod.01", minSdk = 28),
            AppTarget(version = null, isExperimental = true),
        ),
    )

    const val X_EXTENSION = "extensions/x.mpe"
}
