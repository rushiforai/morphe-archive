package app.sjshb57.patches.geometrydash.misc

import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.native.patchNativePattern

@Suppress("unused")
val unlockIconsPatch = patch(
    name = "Unlock Icons",
    description = "Unlocks locally available player icons and colors.",
    default = true
) {
    compatibleWith(AppCompatibilities.GEOMETRY_DASH_SUBZERO, AppCompatibilities.GEOMETRY_DASH_MELTDOWN, AppCompatibilities.GEOMETRY_DASH_WORLD, AppCompatibilities.GEOMETRY_DASH_LITE)
    category("Misc")

    execute {
        val path = "lib/arm64-v8a/libcocos2dcpp.so"
        val iconPattern = when (packageMetadata.packageName) {
            "com.robtopx.geometrydashsubzero" -> "fd 7b b9 a9 fd 03 00 91 f3 53 01 a9 d3 70 00 90 f7 63 03 a9 f7 03 00 aa"
            "com.robtopx.geometrydashmeltdown", "com.robtopx.geometryjumplite" -> "fd 7b b9 a9 fd 03 00 91 f3 53 01 a9 d3 70 00 d0 f7 63 03 a9 f7 03 00 aa"
            "com.robtopx.geometrydashworld" -> "fd 7b b9 a9 fd 03 00 91 f3 53 01 a9 f3 70 00 90 f7 63 03 a9 f7 03 00 aa"
            else -> error("Unsupported Geometry Dash package")
        }
        val replacement = "20 00 80 52 c0 03 5f d6"
        patchNativePattern(path, iconPattern, replacement)
        patchNativePattern(path, "fd 7b ba a9 3f 0c 00 71 fd 03 00 91", replacement)
    }
}
