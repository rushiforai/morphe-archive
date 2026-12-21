package app.ezorith.patches.bing.wallpaper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Called when the live wallpaper has loaded Bing's recent images
 * (obfuscated as `hox.a(pzv)` in 34.7.441217022). Its parameter holds:
 * - the images as an ArrayList, oldest first and today's image last
 * - a signature of that list
 *
 * It picks the image to show as follows:
 * - When the wallpaper is first set (preview), it takes the head of a queue, which is today's image.
 * - On later refreshes, it rotates the queue so the last shown image is at the back, then takes
 *   the next one, which is the previous day's image. So the wallpaper walks back through the week.
 *
 * Both paths then save the chosen image's hash as "LastWallpaperHash" and download it.
 */
/**
 * Constructor of one Bing image (obfuscated as `jiy(JSONObject)`). It stores the JSON "wp" flag,
 * which says whether the image may be used as a wallpaper, in a boolean field.
 */
internal object WallpaperImageConstructorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Lorg/json/JSONObject;"),
    filters = listOf(
        string("urlbase"),
        string("hsh"),
        string("wp"),
    ),
)

internal object WallpaperImageChosenFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        string("LastWallpaperListSignature"),
        string("LastWallpaperHash"),
        string("https://www.bing.com/%s_%s.jpg"),
    ),
)
