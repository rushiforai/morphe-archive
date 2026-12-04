package app.sbi.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val SBI_PACKAGE_NAME = "com.sbi.lotusintouch"

    // Only the 2.30.02 (versionCode 23010004) build was decompiled/smali-verified and had both
    // fingerprints confirmed to match (see analysis/yono-sbi/notes/target-hunt.md and the
    // patch-validator run that found the earlier base-APK-only recon had misread the version as
    // 2.30.01/23010002 from a stale extraction), so this target is marked experimental.
    val COMPATIBILITY_SBI = Compatibility(
        name = "YONO SBI",
        packageName = SBI_PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(
                version = "2.30.02",
                versionCode = 23010004,
                isExperimental = true,
            ),
        ),
    )
}
