package app.morphe.patches.moovit

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.util.inputStreamFromBundledResource
import app.morphe.patches.shared.Constants.COMPATIBILITY_MOOVIT

val changeMoovitName = patch(
    name = "Change app name",
    description = "Customize the launcher label. Defaults to Moovit Morphe.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    val label by stringOption(
        key = "appName", default = "Moovit Morphe", title = "App name", description = "Name shown by the launcher.",
    )
    execute {
        val name = label.orEmpty().trim()
        require(name.isNotEmpty()) { "App name cannot be empty" }
        resourceXml("AndroidManifest.xml").use {
            it.elements("application").single().setAttribute("android:label", name)
        }
    }
}

val changeMoovitIcon = patch(
    name = "Change app icon",
    description = "Use a blue and teal smiling pin on black for the adaptive, round and standard launcher icons.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    execute {
        for ((density, scale) in mapOf("mdpi" to 2, "hdpi" to 3, "xhdpi" to 4, "xxhdpi" to 6, "xxxhdpi" to 8)) {
            val variants = mapOf(
                "" to "square-${24 * scale}", "_round" to "round-${24 * scale}",
                "_foreground" to "adaptive-${54 * scale}", "_background" to "background-${54 * scale}",
            )
            for ((suffix, asset) in variants) {
                val file = resourceFile("res/mipmap-$density-v4/ic_launcher$suffix.png", copy = false)
                file.parentFile.mkdirs()
                checkNotNull(inputStreamFromBundledResource("moovit/launcher", "$asset.png")).use { input ->
                    file.outputStream().use(input::copyTo)
                }
            }
        }
    }
}
