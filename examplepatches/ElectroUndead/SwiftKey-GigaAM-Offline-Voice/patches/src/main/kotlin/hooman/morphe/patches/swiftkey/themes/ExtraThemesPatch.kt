package hooman.morphe.patches.swiftkey.themes

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import java.io.File
import java.util.zip.ZipInputStream

private val extraThemesResourcesPatch = resourcePatch(
    description = "Adds extra SwiftKey keyboard themes from the themes.zip bundle.",
) {
    compatibleWith(swiftKeyCompatibility)

    execute {
        val cl = object {}.javaClass.classLoader
        val stream = cl.getResourceAsStream("swiftkey/themes.zip")
            ?: error("Missing bundled themes archive: swiftkey/themes.zip")
        ZipInputStream(stream).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val name = entry.name
                if (!entry.isDirectory) {
                    val outFile: File = get("assets/$name", copy = false)
                    outFile.parentFile?.mkdirs()
                    outFile.outputStream().use { out -> zip.copyTo(out) }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
    }
}

@Suppress("unused")
val extraThemesPatch = bytecodePatch(
    name = "Extra keyboard themes",
    description = "Adds full SwiftKey theme packs (66 extra themes, including Black Glossy Tight) and refreshes the theme list.",
    default = true,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(extraThemesResourcesPatch)
    execute {}
}
