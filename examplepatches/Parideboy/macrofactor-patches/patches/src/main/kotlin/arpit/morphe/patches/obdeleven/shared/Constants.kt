package arpit.morphe.patches.obdeleven.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * OBDeleven (`com.voltasit.obdeleven`) — the current VAG diagnostics app, subscription
     * tiers FREE / PRO / LIFETIME_PRO / ULTIMATE.
     *
     * Play distributes it as splits (base + `config.arm64_v8a` + `config.xxhdpi`), so the
     * bundle has to be patched as an APKS. This build carries no PairIP wrapper.
     */
    val COMPATIBILITY_OBDELEVEN = Compatibility(
        name = "OBDeleven",
        packageName = "com.voltasit.obdeleven",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0B1F3A,
        targets = listOf(
            AppTarget(
                // versionName of the 0.108.0 install (versionCode 10801, targetSdk 36).
                version = "0.108.0"
            )
        )
    )

}
