package app.ezorith.patches.bing.wallpaper

import app.ezorith.patches.bing.settings.morpheSettingsExtensionPatch
import app.ezorith.patches.bing.settings.registerMorpheSetting
import app.ezorith.patches.bing.settings.skipIfDisabledSmali
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.ezorith.patches.bing.shared.Constants.COMPATIBILITY_BING

private const val KEY = "center_wallpaper"

@Suppress("unused")
val centerWallpaperPatch = patch(
    name = "Center wallpaper",
    description = "Centers the live wallpaper horizontally instead of aligning it to the left edge.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BING)

    dependsOn(morpheSettingsExtensionPatch)

    execute {
        registerMorpheSetting(KEY)

        // Static: p0 = src Bitmap, p1 = x, p2 = y, p3 = w, p4 = h. One local (v0).
        // Replaces the buggy body with a crop that honors x and y, clamped to the bitmap.
        // When switched off in Morphe Settings, the original code runs instead.
        WallpaperCropFingerprint.method.addInstructions(
            0,
            skipIfDisabledSmali(KEY, 0, "original_crop") + """
                if-lez p3, :invalid
                if-lez p4, :invalid

                if-gez p1, :x_not_negative
                const/4 p1, 0x0
                :x_not_negative
                if-gez p2, :y_not_negative
                const/4 p2, 0x0
                :y_not_negative

                invoke-virtual {p0}, Landroid/graphics/Bitmap;->getWidth()I
                move-result v0
                sub-int/2addr v0, p3
                if-ltz v0, :invalid
                if-le p1, v0, :x_in_bounds
                move p1, v0
                :x_in_bounds

                invoke-virtual {p0}, Landroid/graphics/Bitmap;->getHeight()I
                move-result v0
                sub-int/2addr v0, p4
                if-ltz v0, :invalid
                if-le p2, v0, :y_in_bounds
                move p2, v0
                :y_in_bounds

                invoke-static {p0, p1, p2, p3, p4}, Landroid/graphics/Bitmap;->createBitmap(Landroid/graphics/Bitmap;IIII)Landroid/graphics/Bitmap;
                move-result-object p0
                return-object p0

                :invalid
                const/4 p0, 0x0
                return-object p0

                :original_crop
                nop
            """,
        )
    }
}
