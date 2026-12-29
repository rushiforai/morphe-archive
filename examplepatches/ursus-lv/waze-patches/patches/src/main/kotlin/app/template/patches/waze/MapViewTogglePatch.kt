package app.template.patches.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

private val COMPATIBILITY_WAZE = Compatibility(
    name = "Waze",
    packageName = "com.waze",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x34CCFF,
    // The class names used here are minified, so other versions need to be checked first.
    targets = listOf(AppTarget(version = "5.29.5.0"))
)

@Suppress("unused")
val mapViewTogglePatch = patch(
    name = "2D/3D map button",
    description = "Adds a switch for the map view under the compass. A tap goes on to the next one: " +
        "3D, Auto or 2D.",
    default = true
) {
    category("Map controls")

    compatibleWith(COMPATIBILITY_WAZE)

    dependsOn(mapControlsPatch)

    execute {
        HasMapViewFingerprint.method.addInstructions(0, RETURN_TRUE)
    }
}
