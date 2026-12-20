/*
 * Patches for VidHub.
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.vidhub.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object VidhubConstants {
    /**
     * The TV build published as `com.oumi.utility.media.hub`.
     *
     * The app is a split APK distributed as an XAPK. The real application is hidden behind a
     * NetEase NIS shell, so every release is matched by structure: the shell classes have stable
     * names, and the premium state is written through `SharedPreferences` keys that the real
     * code reads once the shell has unpacked it.
     */
    val VIDHUB = Compatibility(
        name = "VidHub",
        packageName = "com.oumi.utility.media.hub",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x1565C0,
        targets = listOf(AppTarget(version = null)),
    )

    /** The mobile build, which uses the same internal `com.mac.utility.media.hub` classes. */
    val VIDHUB_MOBILE = Compatibility(
        name = "VidHub (mobile)",
        packageName = "com.mac.utility.media.hub",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x1565C0,
        targets = listOf(AppTarget(version = null)),
    )
}
