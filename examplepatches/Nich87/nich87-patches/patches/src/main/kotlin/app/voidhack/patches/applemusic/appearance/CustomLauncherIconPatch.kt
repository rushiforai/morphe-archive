package app.voidhack.patches.applemusic.appearance

import app.morphe.patcher.patch.ImageSize
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.imageOption
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicResourcePatch
import org.w3c.dom.Element
import java.io.File
import java.nio.ByteBuffer
import java.util.zip.CRC32

@Suppress("unused")
val customLauncherIconPatch = appleMusicResourcePatch(
    name = "Custom launcher icon",
    description = "Recreates the classic white music note on a pink-to-red gradient, or uses your own PNG launcher icon.",
    default = false,
) {
    category("Appearance")

    compatibleWith(appleMusicCompatibility)
    val customIcon by imageOption(
        key = "customIcon",
        title = "Custom icon",
        description = "Choose a square PNG from local storage, or leave empty for the classic icon. " +
            "Keep important details near the center for round launchers. Transparent areas appear white.",
        allowedExtensions = listOf("png"),
        recommendedSize = ImageSize(512, 512),
    )
    val monochromeIcon by imageOption(
        key = "monochromeIcon",
        title = "Themed icon",
        description = "Optional square PNG with a transparent background for themed icons. " +
            "Launchers tint the opaque shape. Leave empty to use a music note.",
        allowedExtensions = listOf("png"),
        recommendedSize = ImageSize(512, 512),
    )
    execute {
        val artwork = readLauncherPng(customIcon, "Custom icon")
        val silhouette = readLauncherPng(monochromeIcon, "Themed icon")
        val adaptive = listDecodableFiles("res/mipmap-anydpi*/ic_launcher.xml").single()

        if (artwork == null) {
            copyLauncherResource("drawable/classic_background.xml", "drawable/voidhack_launcher_background.xml")
            copyLauncherResource("drawable/voidhack_launcher_art.xml")
        } else {
            copyLauncherResource("drawable/custom_background.xml", "drawable/voidhack_launcher_background.xml")
            launcherResourceFile("drawable-nodpi/voidhack_launcher_art.png").writeBytes(artwork)
        }
        copyLauncherResource("drawable/voidhack_launcher_foreground.xml")
        copyLauncherResource("drawable-anydpi/ic_launcher.xml")
        copyLauncherResource("mipmap/ic_launcher.xml")
        if (silhouette != null) {
            launcherResourceFile("drawable-nodpi/voidhack_launcher_silhouette.png").writeBytes(silhouette)
            copyLauncherResource("drawable/voidhack_launcher_monochrome.xml")
        }
        document(adaptive).use { icon ->
            fun layer(name: String, drawable: String) {
                val element = icon.documentElement.getElementsByTagName(name).item(0) as Element
                element.setAttribute("android:drawable", drawable)
            }
            layer("background", "@drawable/voidhack_launcher_background")
            layer("foreground", "@drawable/voidhack_launcher_foreground")
            if (silhouette != null) layer("monochrome", "@drawable/voidhack_launcher_monochrome")
            else if (artwork == null) layer("monochrome", "@drawable/voidhack_launcher_foreground")
        }
    }
}

private object LauncherIconResources

private fun ResourcePatchContext.launcherResourceFile(path: String): File =
    get("res/$path", false).also { it.parentFile.mkdirs() }

private fun ResourcePatchContext.copyLauncherResource(source: String, target: String = source) {
    val destination = launcherResourceFile(target)
    checkNotNull(LauncherIconResources::class.java.getResourceAsStream("/applemusic/launchericon/$source"))
        .use { input -> destination.outputStream().use { input.copyTo(it) } }
}

private fun readLauncherPng(path: String?, title: String): ByteArray? {
    if (path.isNullOrBlank()) return null
    val file = File(path)
    require(file.isFile && file.canRead()) { "$title must be a readable local PNG. Try selecting a file in Downloads." }
    require(file.length() in 45..8L * 1024 * 1024) { "$title must be a PNG no larger than 8 MiB." }
    val bytes = file.readBytes()
    val png = ByteBuffer.wrap(bytes)
    require(png.long == 0x89504E470D0A1A0AuL.toLong() && png.getInt(8) == 13 && png.getInt(12) == 0x49484452) {
        "$title is not a PNG image."
    }
    require(png.getInt(16) in 1..2048 && png.getInt(16) == png.getInt(20)) {
        "$title must be square, up to 2048 × 2048 pixels."
    }
    val invalid = "$title is a damaged PNG. Export it again and retry."
    var hasImageData = false
    while (png.remaining() >= 12) {
        val size = png.int
        require(size in 0..png.remaining() - 8) { invalid }
        val typeOffset = png.position()
        val type = png.int
        val crc = CRC32().apply { update(bytes, typeOffset, 4 + size) }
        png.position(png.position() + size)
        require(png.int == crc.value.toInt()) { invalid }
        when (type) {
            0x49444154 -> if (size > 0) hasImageData = true // IDAT
            0x49454E44 -> { // IEND
                require(size == 0 && hasImageData && !png.hasRemaining()) { invalid }
                return bytes
            }
        }
    }
    throw IllegalArgumentException(invalid)
}
