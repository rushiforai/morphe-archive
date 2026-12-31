package arpit.morphe.patches.dayone.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Day One Diary (`com.dayoneapp.dayone`) by Bloom Built / Automattic.
     *
     * APKPure ships the app as an XAPK v2 split container: the base APK (which holds
     * all 8 DEX files) plus `config.arm64_v8a` (all 12 native libraries, ~57 MB) and
     * `config.xxxhdpi` (high-density resources). Both config splits declare
     * `hasCode=false`, and the base manifest declares
     * `android:requiredSplitTypes="base__abi,base__density"` with
     * `com.android.vending.splits.required=true` and no `lib/` directory of its own,
     * so a bare base APK can neither be installed nor launched. The complete XAPK
     * container is the patch input.
     */
    val COMPATIBILITY_DAYONE = Compatibility(
        name = "Day One",
        packageName = "com.dayoneapp.dayone",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        // Background blue of the adaptive launcher icon (`#44c0ff`).
        appIconColor = 0x44C0FF,
        targets = listOf(
            AppTarget(
                // Version and versionCode as reported by the XAPK manifest.json
                // and the base APK manifest.
                version = "2026.25",
                versionCode = 730,
                // The APK declares `minSdkVersion 29`.
                minSdk = 29,
            )
        )
    )
}
