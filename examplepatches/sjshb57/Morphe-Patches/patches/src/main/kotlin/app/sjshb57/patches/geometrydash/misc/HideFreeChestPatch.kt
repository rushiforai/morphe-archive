package app.sjshb57.patches.geometrydash.misc

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.native.patchNativePattern

@Suppress("unused")
val hideFreeChestPatch = patch(
    name = "Hide Free Chest",
    description = "Hides the chest button on the main menu.",
    default = true
) {
    compatibleWith(AppCompatibilities.GEOMETRY_DASH_SUBZERO, AppCompatibilities.GEOMETRY_DASH_MELTDOWN, AppCompatibilities.GEOMETRY_DASH_WORLD, AppCompatibilities.GEOMETRY_DASH_LITE)
    category("Misc")

    execute {
        patchNativePattern(
            "lib/arm64-v8a/libcocos2dcpp.so",
            "e1 03 00 aa c2 02 40 f9 f7 03 00 aa e0 03 16 aa 42 e4 40 f9 40 00 3f d6 e0 02 40 f9",
            "e1 03 00 aa c2 02 40 f9 f7 03 00 aa 03 00 00 14",
        )
    }
}
