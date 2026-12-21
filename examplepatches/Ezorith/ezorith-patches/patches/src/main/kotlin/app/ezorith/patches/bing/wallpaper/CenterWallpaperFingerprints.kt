package app.ezorith.patches.bing.wallpaper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * The live wallpaper engine's draw method (obfuscated as `ajy.b(Bitmap)` in 34.7.441217022).
 * Only used to locate the engine class.
 */
internal object WallpaperEngineDrawFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/graphics/Bitmap;"),
    filters = listOf(
        string("wallpaper-service-draw-bitmap"),
    ),
)

/**
 * The engine's crop helper (obfuscated as `ajy.a`):
 *
 *     public static Bitmap a(Bitmap src, int x, int y, int w, int h)
 *
 * The draw method passes a centered x, but this helper overwrites x while
 * bounds-checking and then calls Bitmap.createBitmap(src, 0, y, w, h), so a
 * horizontal crop is always left-aligned.
 */
internal object WallpaperCropFingerprint : Fingerprint(
    classFingerprint = WallpaperEngineDrawFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/graphics/Bitmap;",
    parameters = listOf("Landroid/graphics/Bitmap;", "I", "I", "I", "I"),
)
