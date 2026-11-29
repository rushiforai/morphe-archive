package arpit.morphe.patches.radarbot.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Radarbot (`com.vialsoft.radarbot_free`), free flavour with in-app premium.
     *
     * Only 9.35.9 (versionCode 428) is supported, and only because it predates the Play
     * PairIP shield that 9.35.29 introduced. A patched 9.35.9 build is re-signed and
     * installed normally; 9.35.29 cannot be patched at all — `libpairipcore.so` kills any
     * build whose bytes differ from the Play-signed install (native SIGSEGV at
     * `libpairipcore.so+0x4a844`), and its `libheresdk.so` needs PairIP's `ExecuteProgram`
     * to even load, so the shield cannot be stripped either.
     */
    val COMPATIBILITY_RADARBOT = Compatibility(
        name = "Radarbot",
        packageName = "com.vialsoft.radarbot_free",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1B5E20,
        targets = listOf(
            AppTarget(
                version = "9.35.9"
            )
        )
    )
}
