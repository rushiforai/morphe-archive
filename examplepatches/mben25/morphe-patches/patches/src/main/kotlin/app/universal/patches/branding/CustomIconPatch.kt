package app.universal.patches.branding

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.folderOption
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import java.io.File
import java.util.logging.Logger

// Same folder layout as the YouTube "Custom branding" customIcon option, so one icon folder works for both.
private val mipmapDirectories = mapOf(
    "mipmap-mdpi" to "108x108 px",
    "mipmap-hdpi" to "162x162 px",
    "mipmap-xhdpi" to "216x216 px",
    "mipmap-xxhdpi" to "324x324 px",
    "mipmap-xxxhdpi" to "432x432 px",
)

private const val BACKGROUND = "morphe_adaptive_background_custom"
private const val FOREGROUND = "morphe_adaptive_foreground_custom"
private val layerFiles = listOf("$BACKGROUND.png", "$FOREGROUND.png")

// Must be named in the 'app.morphe' namespace, otherwise the Manager does not show the log.
private val logger = Logger.getLogger(Patch::class.java.name)

/**
 * The icon layers of the folder at [path], or null when it has none or a density lacks one of
 * the two layers. The reason is logged, as a failed option validation does not say what is wrong.
 */
private fun customIconFiles(path: String): List<File>? {
    val folder = File(path.trim())
    if (!folder.isDirectory) {
        logger.warning("Custom icon path is not a folder: ${folder.absolutePath}")
        return null
    }

    val files = mipmapDirectories.keys.flatMap { density ->
        val layers = layerFiles.map { folder.resolve("$density/$it") }.filter(File::isFile)
        if (layers.isNotEmpty() && layers.size != layerFiles.size) {
            logger.warning("Custom icon folder $density must contain both ${layerFiles.joinToString()}")
            return null
        }
        layers
    }

    return files.ifEmpty {
        logger.warning("Custom icon folder has none of the expected icon files: ${folder.absolutePath}")
        null
    }
}

@Suppress("unused")
val customIconPatch = resourcePatch(
    name = "Custom icon",
    description = "Replaces the app's launcher icon with icons from a folder.",
    default = false,
) {

    val customIcon by folderOption(
        key = "customIcon",
        title = "Custom icon",
        description = """
            Folder with images to use as the launcher icon.

            The folder must contain one or more of the following folders:
            ${mipmapDirectories.keys.joinToString("\n") { "- $it" }}

            Each of the folders must contain both of the following files:
            ${layerFiles.joinToString("\n")}

            The image dimensions must be as follows:
            ${mipmapDirectories.map { (dpi, dim) -> "- $dpi: $dim" }.joinToString("\n")}
        """.trimIndent(),
        required = true,
    ) {
        it == null || customIconFiles(it) != null
    }

    execute {
        // Reading the option already checked the folder.
        customIconFiles(customIcon!!)!!.forEach { file ->
            file.copyTo(get("res/${file.parentFile.name}/${file.name}").apply { parentFile.mkdirs() }, overwrite = true)
        }

        // The icons the launcher shows: the application's, plus any enabled launcher activity's own.
        // Disabled aliases (in-app alternative icons) are left as they are.
        val iconRefs = document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val launchers = listOf("activity", "activity-alias").flatMap { tag ->
                document.getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }
            }.filter {
                it.getAttribute("android:enabled") != "false" &&
                    it.getElementsByTagName("category").let { c ->
                        (0 until c.length).any { i -> (c.item(i) as Element).getAttribute("android:name") == "android.intent.category.LAUNCHER" }
                    }
            }
            (launchers + application).flatMap { listOf(it.getAttribute("android:icon"), it.getAttribute("android:roundIcon")) }
                .filter { it.startsWith("@mipmap/") || it.startsWith("@drawable/") }
                .toSet()
        }
        if (iconRefs.isEmpty()) throw PatchException("Could not find the launcher icon in the manifest")

        val resDirs = get("res").listFiles().orEmpty().filter(File::isDirectory)
        iconRefs.forEach { ref ->
            val (type, name) = ref.removePrefix("@").split('/', limit = 2)
            val adaptive = resDirs.filter { it.name.startsWith("$type-anydpi") }
                .map { it.resolve("$name.xml") }
                .filter { it.isFile && "<adaptive-icon" in it.readText() }

            if (adaptive.isEmpty()) {
                // Legacy PNG-only icon: add an adaptive one under the same name for API 26+.
                get("res/$type-anydpi-v26/$name.xml").apply { parentFile.mkdirs() }.writeText(
                    """
                    <?xml version="1.0" encoding="utf-8"?>
                    <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
                        <background android:drawable="@mipmap/$BACKGROUND" />
                        <foreground android:drawable="@mipmap/$FOREGROUND" />
                    </adaptive-icon>
                    """.trimIndent(),
                )
            }

            // Swap only the two layers; a themed (monochrome) layer stays.
            adaptive.forEach { icon ->
                icon.writeText(
                    icon.readText()
                        .replace(Regex("""(<background[^>]*android:drawable=")[^"]*"""), "$1@mipmap/$BACKGROUND")
                        .replace(Regex("""(<foreground[^>]*android:drawable=")[^"]*"""), "$1@mipmap/$FOREGROUND"),
                )
            }
        }
    }
}
