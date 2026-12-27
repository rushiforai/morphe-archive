package app.jumpjump.patches.ui

import app.jumpjump.patches.shared.recordFeature
import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private object IconResourceAnchor

private val LEGACY_DENSITIES = listOf("ldpi", "mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
private val ADAPTIVE_DENSITIES = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")

@Suppress("unused")
val customIconPatch = patch(
    name = "Custom app icon",
    description = "Use the navy J launcher icon, including round and adaptive variants.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP)

    execute {
        val loader = IconResourceAnchor::class.java.classLoader
            ?: error("Unable to resolve patch class loader for icon resources")

        fun writeIcon(resName: String, apkPath: String) {
            val bytes = loader.getResourceAsStream("icons/$resName")?.use { it.readBytes() }
                ?: error("Missing bundled icon resource: icons/$resName")
            val outFile = resourceFile(apkPath, copy = false)
            outFile.parentFile?.mkdirs()
            outFile.writeBytes(bytes)
        }

        for (density in LEGACY_DENSITIES) {
            writeIcon("ic_launcher_$density.png", "res/mipmap-$density/ic_launcher.png")
        }

        for (density in ADAPTIVE_DENSITIES) {
            writeIcon("ic_launcher_round_$density.webp", "res/mipmap-$density/ic_launcher_round.webp")
            writeIcon("ic_launcher_background_$density.webp", "res/mipmap-$density/ic_launcher_background.webp")
            writeIcon("ic_launcher_foreground_$density.webp", "res/mipmap-$density/ic_launcher_foreground.webp")
        }
        recordFeature("icon")
    }
}
