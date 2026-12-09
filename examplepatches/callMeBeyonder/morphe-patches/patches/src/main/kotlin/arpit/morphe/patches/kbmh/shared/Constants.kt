package arpit.morphe.patches.kbmh.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * KBMH+ - Kettlebell Workouts (`com.palmatech.kettlebells_client`) — Flutter (Dart AOT)
     * on top of an R8-obfuscated Android shell.
     *
     * Distribution is a split-required XAPK from APKPure
     * (base + `config.arm64_v8a` + `config.en` + `config.hdpi`). The base manifest declares
     * `android:requiredSplitTypes="base__abi,base__density"` and
     * `com.android.vending.splits.required=true`, and the only native libraries (including
     * `libapp.so`, which holds all app logic) live in the arm64-v8a split, so a bare
     * store `base.apk` can neither run nor be patched. The complete XAPK is the input.
     */
    val COMPATIBILITY_KBMH = Compatibility(
        name = "KBMH+ - Kettlebell Workouts",
        packageName = "com.palmatech.kettlebells_client",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        // Dominant colour of the adaptive launcher icon (`ic_launcher.png`).
        appIconColor = 0xB0F040,
        targets = listOf(
            AppTarget(
                // Version and versionCode as reported by the APK manifest.
                version = "5.2.1",
                versionCode = 239,
            )
        )
    )
}
