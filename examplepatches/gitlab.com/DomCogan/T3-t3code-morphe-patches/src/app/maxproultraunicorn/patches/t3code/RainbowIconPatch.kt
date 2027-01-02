package app.maxproultraunicorn.patches.t3code

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private val DENSITIES = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
private val ICONS = listOf("ic_launcher_foreground", "ic_launcher", "ic_launcher_round")

/**
 * The home screen icon in rainbow, like the desktop app. The app cannot change its own icon, so the
 * switch is this patch: leave it out to keep the original icon. Only the pictures change
 * (scripts/make-icons.py makes them); themed icons keep the phone's own colours.
 */
@Suppress("unused")
val rainbowIconPatch = patch(
    name = "Rainbow app icon",
    description = "Makes the home screen icon rainbow. Turn it off to keep the original black icon.",
    default = true,
) {
    compatibleWith(T3_CODE)

    execute {
        val entries = listApkEntries("res/").toSet()
        for (density in DENSITIES) {
            for (icon in ICONS) {
                val path = "res/mipmap-$density-v4/$icon.webp"
                if (path !in entries) throw PatchException("This T3 Code release has no icon at $path.")
                val picture = object {}.javaClass.classLoader.getResourceAsStream("t3code/icons/$density/$icon.png")
                    ?: throw PatchException("The patch file is missing the $density $icon picture.")
                picture.use { input -> resourceFile(path).outputStream().use { input.copyTo(it) } }
            }
        }
    }
}
