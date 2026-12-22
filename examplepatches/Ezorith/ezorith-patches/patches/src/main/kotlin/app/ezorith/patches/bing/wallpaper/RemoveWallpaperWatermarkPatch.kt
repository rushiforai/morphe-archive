package app.ezorith.patches.bing.wallpaper

import app.ezorith.patches.bing.settings.morpheSettingsExtensionPatch
import app.ezorith.patches.bing.settings.registerMorpheSetting
import app.ezorith.patches.bing.settings.skipIfDisabledSmali
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.ezorith.patches.bing.shared.Constants.COMPATIBILITY_BING

private const val KEY = "remove_wallpaper_watermark"

@Suppress("unused")
val removeWallpaperWatermarkPatch = patch(
    name = "Remove wallpaper watermark",
    description = "Removes the Bing logo from the bottom-right corner of the daily live wallpaper.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BING)

    dependsOn(morpheSettingsExtensionPatch)

    execute {
        registerMorpheSetting(KEY)

        // Static method, so p0 = Context, p1 = the downloaded wallpaper Bitmap.
        // Return it untouched instead of a copy with the logo drawn on it.
        // v0 is free at the start: the method has locals besides its 5 parameter registers.
        WallpaperWatermarkFingerprint.method.addInstructions(
            0,
            skipIfDisabledSmali(KEY, 0, "keep_watermark") + """
                return-object p1
                :keep_watermark
                nop
            """,
        )
    }
}
