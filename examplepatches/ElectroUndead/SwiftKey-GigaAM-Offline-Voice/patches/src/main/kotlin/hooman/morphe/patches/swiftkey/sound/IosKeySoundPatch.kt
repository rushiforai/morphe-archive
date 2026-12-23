package hooman.morphe.patches.swiftkey.sound

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import java.io.File
import java.util.zip.ZipInputStream

private val iosKeySoundResourcesPatch = resourcePatch(
    description = "Replaces the Blip profile sounds (fx_blip_*.mp3) with iOS key sounds.",
) {
    compatibleWith(swiftKeyCompatibility)

    execute {
        val cl = object {}.javaClass.classLoader
        val stream = cl.getResourceAsStream("swiftkey/ios-sound.zip")
            ?: error("Missing bundled iOS key sound archive: swiftkey/ios-sound.zip")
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
val iosKeySoundPatch = bytecodePatch(
    name = "iOS key sounds",
    description = "Replaces the Blip sound profile in Settings → Sound & vibration → Sound profile with iOS-style key press sounds (from the mihz mod on 4PDA).",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(iosKeySoundResourcesPatch)
    execute {}
}
