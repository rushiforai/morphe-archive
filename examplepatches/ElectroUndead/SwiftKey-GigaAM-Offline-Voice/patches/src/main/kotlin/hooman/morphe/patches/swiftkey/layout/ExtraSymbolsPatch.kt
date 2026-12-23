package hooman.morphe.patches.swiftkey.layout

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import java.io.File
import java.util.zip.ZipInputStream

private val extraSymbolsResourcesPatch = resourcePatch(
    description = "Replaces the stock layouts and punctuation rules from the extra-symbols.zip bundle.",
) {
    compatibleWith(swiftKeyCompatibility)

    execute {
        val cl = object {}.javaClass.classLoader
        val stream = cl.getResourceAsStream("swiftkey/extra-symbols.zip")
            ?: error("Missing bundled extra symbols archive: swiftkey/extra-symbols.zip")
        ZipInputStream(stream).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val name = entry.name
                if (!entry.isDirectory) {
                    val outFile: File = get(name, copy = false)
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
val extraSymbolsPatch = bytecodePatch(
    name = "Extra symbols on layouts",
    description = "Adds extra long-press symbols to the standard layouts so you do not have to switch to the number/symbol panel. Russian: С — «», П — — –, Б — /, Ю — …, М — apostrophe and stress mark, К — © ®, Г and Ш — arrows, Р — ±, Й — °, О — ≈ ≠, А — • ✓. English (US): C — «», G — — –, V — apostrophe and stress mark, R — © ®, U and I — arrows, H — ±, Q — °, J — ≈ ≠, F — • ✓.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(extraSymbolsResourcesPatch)
    execute {}
}
