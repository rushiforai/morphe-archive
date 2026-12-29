package app.template.patches.cricfy

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_CRICFY_TV

@Suppress("unused")
val cricfyNativeIntegrityPatch = bytecodePatch(
    name = "Bypass native integrity check",
    description = "Allows Live Events and playlist data to work in modified builds. No native libraries are removed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRICFY_TV)
    dependsOn(nativeIntegrityAndDebloatPatch)

    execute {
        check(
            packageMetadata.packageName == "com.cricfytv.sports" &&
                packageMetadata.versionName == "7.6" && packageMetadata.versionCode == "56",
        ) { "This patch only supports CRICFy TV 7.6 (versionCode 56)." }
    }
}
