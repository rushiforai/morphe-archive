package app.win.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Verified against `apps/win/ma.inwi.win_v3.2.1.apk` (versionCode 632), decompiled in
     * `apps/win/3.2.1_smali/`.
     *
     * That APK is the Play base split: it declares `requiredSplitTypes="base__abi,base__density"`
     * and ships no `lib/`, so it will not install alone. Declared as XAPK so Morphe Manager asks
     * for the bundle and merges the splits.
     *
     * The app is not R8-obfuscated (ma.inwi.noor.* and every SDK keep their names), so the
     * patches target SDK entry points by name.
     */
    val COMPATIBILITY_WIN = Compatibility(
        name = "WIN by inwi",
        packageName = "ma.inwi.win",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x00E696,
        targets = listOf(
            AppTarget(version = "3.2.1"),
        ),
    )

    /** Extension package holding the runtime code of the Mben patches section. */
    internal const val EXTENSION = "Lapp/template/extension/win/WinPatches;"
}
