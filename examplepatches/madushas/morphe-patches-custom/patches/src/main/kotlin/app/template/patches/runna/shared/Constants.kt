package app.template.patches.runna.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi



object Constants {
    val COMPATIBILITY_RUNNA = Compatibility(
        name = "Runna",
        packageName = "com.runbuddy.prod",
        // APKCUBE distributes Runna as an APKS split container (base APK plus ABI
        // and density splits); the base APK alone is not installable.
        apkFileType = ApkFileType.APKS,
        // Charcoal of the launcher icon background.
        appIconColor = 0x1B1B1B,
        signatures = setOf(
            "fad6269b06c93a481d23b166a53648af5c204f1648af3c8b69f77bfb52a15ab9",
            "3eaaa88532e8fba9a423c6b0bfe9cbc3f943ddd242df2ccbf86e06a0dc4e7864",
        ),
        targets = listOf(
            AppTarget(
                version = "8.63.0",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 2090),
                minSdk = 29,
            )
        )
    )
}
