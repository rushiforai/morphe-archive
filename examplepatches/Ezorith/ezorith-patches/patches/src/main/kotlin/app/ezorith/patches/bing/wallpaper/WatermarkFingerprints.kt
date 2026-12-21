package app.ezorith.patches.bing.wallpaper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * The method that stamps the white Bing "b" logo (drawable/sapphire_logo_bing_white)
 * onto each downloaded live-wallpaper image before it is cached.
 *
 * In Bing 34.7.441217022 it is obfuscated as `siy.a`:
 *
 *     public static Bitmap a(Context ctx, Bitmap src, float scale, float dx, float dy)
 *
 * It renders the logo at size (intrinsic * 3.6f / density), copies `src` onto a new
 * bitmap, and draws the logo at (w - 3f * logoW) / scale + dx, (h - 2.4f * logoW) / scale + dy,
 * which is the bottom-right corner. Its only caller is the live wallpaper download callback.
 *
 * The 3.6f and 2.4f constants appear together nowhere else in the app.
 */
internal object WallpaperWatermarkFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/graphics/Bitmap;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroid/graphics/Bitmap;",
        "F",
        "F",
        "F",
    ),
    filters = listOf(
        // const vX, 3.6f  (0x40666666): logo scale factor
        literal(3.6f.toRawBits().toLong()),
        // const vX, 2.4f  (0x4019999a): vertical offset multiplier
        literal(2.4f.toRawBits().toLong()),
    ),
)
