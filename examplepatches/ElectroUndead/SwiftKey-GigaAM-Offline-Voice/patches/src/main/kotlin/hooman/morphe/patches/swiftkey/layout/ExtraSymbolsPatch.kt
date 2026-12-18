package hooman.morphe.patches.swiftkey.layout

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import java.io.File
import java.util.zip.ZipInputStream

private val extraSymbolsResourcesPatch = resourcePatch(
    description = "Заменяет стандартные раскладки и правила пунктуации из бандла extra-symbols.zip.",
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
    name = "Дополнительные символы на раскладках",
    description = "Добавляет дополнительные символы по долгому нажатию на стандартных раскладках, чтобы не приходилось переключаться на цифро-символьную панель. Русская: С — «», П — — –, Б — /, Ю — …, М — апостроф и ударение, К — © ®, Г и Ш — стрелки, Р — ±, Й — °, О — ≈ ≠, А — • ✓. Английская (US): C — «», G — — –, V — апостроф и ударение, R — © ®, U и I — стрелки, H — ±, Q — °, J — ≈ ≠, F — • ✓.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(extraSymbolsResourcesPatch)
    execute {}
}
