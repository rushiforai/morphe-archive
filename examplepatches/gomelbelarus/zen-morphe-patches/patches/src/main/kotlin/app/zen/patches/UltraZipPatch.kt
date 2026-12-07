package app.zen.patches

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import org.w3c.dom.Element
import java.util.logging.Logger

@Suppress("unused")
val ultraZipPatch = patch(
    name = "Ultra zip",
    description = "Уменьшает размер готового APK: нативные библиотеки (.so) сжимаются, а не хранятся " +
        "несжатыми (android:extractNativeLibs=true, при установке Android распакует их сам). " +
        "resources.arsc сжать нельзя — Android 11+ не установит такой APK.",
    default = true,
) {
    compatibleWith(ZEN_COMPATIBILITY)

    execute {
        val logger = Logger.getLogger("ZenUltraZip")

        // 1. Разрешаем сжатые библиотеки. Патчер замечает смену extractNativeLibs
        //    и заново добавляет библиотеки в APK через «other files».
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.setAttribute("android:extractNativeLibs", "true")
        }

        // 2. Но список «не сжимать» (uncompressed-files.json в рабочей папке патчера) по-прежнему
        //    содержит lib/*.so из исходного APK, и без правки библиотеки остались бы STORED.
        //    Убираем оттуда lib/ — resources.arsc, медиа и прочее остаются как были.
        val json = resourceFile("AndroidManifest.xml").parentFile.resolve("uncompressed-files.json")
        if (!json.isFile) {
            logger.warning("Ultra zip: uncompressed-files.json not found, native libraries may stay uncompressed")
            return@execute
        }
        val pathsArray = Regex(""""paths"\s*:\s*\[(.*?)]""", RegexOption.DOT_MATCHES_ALL)
        val text = json.readText()
        val match = pathsArray.find(text) ?: return@execute
        val entries = Regex(""""((?:[^"\\]|\\.)*)"""").findAll(match.groupValues[1]).map { it.groupValues[1] }.toList()
        val kept = entries.filterNot { it.startsWith("lib/") || it.endsWith(".so") }
        val newArray = "\"paths\":[" + kept.joinToString(",") { "\"$it\"" } + "]"
        json.writeText(text.replaceRange(match.range, newArray).replace(Regex(""""\.?so"\s*,?"""), ""))
        logger.info("Ultra zip: ${entries.size - kept.size} native libraries will be compressed")
    }
}
