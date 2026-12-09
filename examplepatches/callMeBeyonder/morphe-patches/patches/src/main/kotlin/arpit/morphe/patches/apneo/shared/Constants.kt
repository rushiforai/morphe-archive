package arpit.morphe.patches.apneo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Apneo — Breath hold STA Trainer (`com.vmi.apneo.android`) — Capacitor hybrid:
     * an empty native `BridgeActivity` shell hosting a Vite-built web app in
     * `assets/public/`.
     *
     * Distribution is an APKPure XAPK (base APK plus `config.arm64_v8a`,
     * `config.xxxhdpi` and 17 locale splits). The base manifest declares
     * `android:requiredSplitTypes="base__abi,base__density"`, so a bare base APK is
     * neither installable nor runnable on its own. The complete XAPK is the input.
     */
    val COMPATIBILITY_APNEO = Compatibility(
        name = "Apneo",
        packageName = "com.vmi.apneo.android",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        // Primary blue of the web UI stylesheet (#0014C1 in the shipped CSS).
        appIconColor = 0x0014C1,
        targets = listOf(
            AppTarget(
                // Version and versionCode as reported by the XAPK manifest.json
                // and the base APK manifest.
                version = "1.5.13827",
                versionCode = 13827,
            )
        )
    )
}
