package io.github.kubkain.patches.rutube.branding

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import io.github.kubkain.patches.rutube.shared.Constants.COMPATIBILITY_RUTUBE
import java.io.File

/**
 * Folder inside this bundle that holds the replacement icons.
 *
 * The `<resource>-<density>.png` naming is just how we find them in here; they get
 * written back out under the app's own resource names.
 */
private const val ICON_RESOURCES = "/rutube/branding"

private val DENSITIES = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")

/**
 * Handle used to load the bundled icons off the classpath.
 *
 * The read has to resolve against a class from *this* bundle. Inside `execute` the
 * receiver is the patcher's `ResourcePatchContext`, so calling `javaClass` from there
 * looks inside the patcher's own jar and quietly turns up nothing.
 */
private object BundledIcons

/**
 * The three launcher resources and the pixel size each density should have.
 *
 * Sizes are checked before anything gets overwritten. Because the app stores its
 * resource *files* under scrambled names (`res/asb.png`), a resource that was moved or
 * resized in a newer version could otherwise end up replaced by a wrong-sized icon,
 * and all you would notice is a launcher icon that looks slightly off.
 */
private val LAUNCHER_ICONS = mapOf(
    "ic_launcher" to listOf(48, 72, 96, 144, 192),
    "ic_launcher_foreground" to listOf(108, 162, 216, 324, 432),
    "ic_launcher_round" to listOf(48, 72, 96, 144, 192),
)

@Suppress("unused")
val customBrandingIconPatch = resourcePatch(
    name = "Custom branding icon",
    description = "Marks the launcher icon with a badge so a patched install is easy " +
        "to tell apart from a stock one.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_RUTUBE)

    execute {
        val res = get("res")
        if (!res.isDirectory) throw PatchException("No decoded res directory to patch.")

        // The API qualifier on density folders is not stable between builds
        // (mipmap-xxxhdpi vs mipmap-xxxhdpi-v4), so key off the density itself instead
        // of a literal directory name.
        val mipmapDirs = res.listFiles()
            ?.filter { it.isDirectory && it.name.startsWith("mipmap-") }
            .orEmpty()

        var replaced = 0

        LAUNCHER_ICONS.forEach { (icon, sizes) ->
            DENSITIES.zip(sizes).forEach { (density, expectedSize) ->
                val target = mipmapDirs
                    .filter { it.name.substringAfter("mipmap-").substringBefore("-") == density }
                    .map { File(it, "$icon.png") }
                    .firstOrNull(File::exists)
                    ?: return@forEach

                val actualSize = target.pngWidth()
                if (actualSize != expectedSize) {
                    throw PatchException(
                        "Expected $icon at $density to be ${expectedSize}px, " +
                            "but it is ${actualSize}px. The launcher icons have changed " +
                            "shape in this version and the replacements no longer fit.",
                    )
                }

                val replacement = BundledIcons.javaClass
                    .getResourceAsStream("$ICON_RESOURCES/$icon-$density.png")
                    ?: throw PatchException("Missing bundled icon $icon-$density.png.")

                replacement.use { input -> target.outputStream().use(input::copyTo) }
                replaced++
            }
        }

        // If not one icon was found, the resource names are not what we assumed, which
        // would otherwise slip through looking like a clean no-op.
        if (replaced == 0) {
            throw PatchException(
                "Found none of the expected launcher icons under res/mipmap-*. " +
                    "The app's icon resources have been renamed.",
            )
        }
    }
}

/**
 * Pulls the width out of a PNG's IHDR chunk.
 *
 * Parsed by hand instead of with an image library, since patches can also run on a
 * device, where `javax.imageio` is not available.
 */
private fun File.pngWidth(): Int = inputStream().use { stream ->
    val header = ByteArray(24)
    if (stream.readNBytes(header, 0, 24) != 24) throw PatchException("$name is not a PNG.")
    header.copyOfRange(16, 20).fold(0) { acc, byte -> (acc shl 8) or (byte.toInt() and 0xFF) }
}
