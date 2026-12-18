package app.v4n1x.patches.abrp.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

private fun abrpCompatibility(
    isExperimental: Boolean,
    description: String,
) = Compatibility(
    name = "ABRP",
    packageName = "com.iternio.abrpapp",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xB41C1C,
    targets = listOf(
        AppTarget(
            version = Constants.ABRP_8_0_3,
            versionCode = 6151,
            minSdk = 32,
            isExperimental = isExperimental,
            description = description,
        ),
    ),
)

object Constants {
    const val ABRP_8_0_3 = "8.0.3"
    const val ABRP_8_0_3_VERSION_CODE = "6151"

    val COMPATIBILITY_ABRP = abrpCompatibility(
        isExperimental = false,
        description = "Patched and verified on Android 16.",
    )

    val COMPATIBILITY_ABRP_EXPERIMENTAL = abrpCompatibility(
        isExperimental = true,
        description = "New Developer/Role selector UI; on-device validation pending.",
    )
}
