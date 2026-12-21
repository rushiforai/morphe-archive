package app.ezorith.patches.bing.wallpaper

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.ezorith.patches.bing.shared.Constants.COMPATIBILITY_BING

@Suppress("unused")
val removeWallpaperWatermarkPatch = patch(
    name = "Remove wallpaper watermark",
    description = "Removes the Bing logo from the bottom-right corner of the daily live wallpaper.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BING)

    execute {
        // Static method, so p0 = Context, p1 = the downloaded wallpaper Bitmap.
        // Return it untouched instead of a copy with the logo drawn on it.
        WallpaperWatermarkFingerprint.method.addInstructions(
            0,
            """
                return-object p1
            """,
        )
    }
}
