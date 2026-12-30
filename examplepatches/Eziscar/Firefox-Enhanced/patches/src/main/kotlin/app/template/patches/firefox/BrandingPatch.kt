package app.template.patches.firefox

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private val NIGHTLY = Compatibility(
    name = "Firefox Nightly",
    packageName = "org.mozilla.fenix",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF7139,
    targets = listOf(AppTarget(version = null, isExperimental = true)),
)

private object Brand

private fun brandFile(path: String): ByteArray =
    Brand::class.java.classLoader!!.getResourceAsStream("firefoxbrand/$path")?.use { it.readBytes() }
        ?: throw PatchException("Missing branding file: $path")

@Suppress("unused")
val brandingPatch = patch(
    name = "Regular Firefox name and icon",
    description = "Makes Nightly look like regular Firefox.",
    default = true,
) {
    compatibleWith(NIGHTLY)

    execute {
        val files = listDecodableFiles("res/**")

        // Name, in every language.
        files.filter { it.startsWith("res/values") && it.substringAfterLast('/').contains("string") }
            .forEach { path ->
                val file = resourceFile(path)
                val text = file.readText()
                if ("Firefox Nightly" in text) file.writeText(text.replace("Firefox Nightly", "Firefox"))
            }

        // Icon background.
        val colors = resourceFile("res/values/colors.xml")
        colors.writeText(
            colors.readText().replace(
                Regex("(<color name=\"ic_launcher_background\">)[^<]*(</color>)"),
                "$1#15141A$2",
            ),
        )

        // Icons and home screen logo.
        var replaced = 0
        String(brandFile("files.txt")).lines().filter { it.isNotBlank() }.forEach { path ->
            val folder = path.substringBefore('/')
            val name = path.substringAfter('/')
            if (folder == "color") {
                val added = resourceFile("res/$path", false)
                added.parentFile!!.mkdirs()
                added.writeBytes(brandFile(path))
                return@forEach
            }
            // The decoded app may add a version ending to folder names, such as -v4.
            files.filter {
                val target = it.removePrefix("res/").substringBefore('/')
                (target == folder || target.startsWith("$folder-v")) && it.substringAfterLast('/') == name
            }.forEach { target ->
                resourceFile(target).writeBytes(brandFile(path))
                replaced++
            }
        }
        if (replaced == 0) throw PatchException("No Nightly icons found to replace.")
    }
}
