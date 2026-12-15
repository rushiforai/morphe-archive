package local.moovit

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val MOOVIT_PACKAGE_NAME = "com.tranzmate"
internal const val MOOVIT_DEFAULT_PATCHED_PACKAGE_NAME = "$MOOVIT_PACKAGE_NAME.morphe"
internal const val MOOVIT_DEFAULT_PATCHED_APP_NAME = "Moovit Patched"
internal const val MOOVIT_ORIGINAL_CERT_SHA1 = "c56abf7c6890113ed6654e381e2a1797da3e7f6a"

internal val MOOVIT_COMPATIBILITY = Compatibility(
    packageName = MOOVIT_PACKAGE_NAME,
    name = "Moovit",
    apkFileType = ApkFileType.APKM,
    targets = listOf(AppTarget(version = "5.192.0.1773")),
)
