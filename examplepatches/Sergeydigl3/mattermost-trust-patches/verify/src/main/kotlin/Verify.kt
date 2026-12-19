import app.morphe.patcher.Patcher
import app.morphe.patcher.patch.loadPatchesFromJar
import app.morphe.patcher.PatcherConfig
import kotlinx.coroutines.runBlocking
import java.io.File

fun main() {
    val apk = File(System.getenv("APK") ?: error("Установите переменную окружения APK (путь к APK приложения)"))
    // Всегда берём самый свежий основной mpp (без sources/javadoc)
    val mpp = (System.getenv("MPP")?.let { File(it) }
        ?: File("patches/build/libs")
            .listFiles { f -> f.name.endsWith(".mpp") && !f.name.contains("sources") && !f.name.contains("javadoc") }
            ?.maxByOrNull { it.lastModified() }
        ?: error("mpp не найден"))
    println("mpp: ${mpp.name}")
    val patches = loadPatchesFromJar(setOf(mpp))
    println("Загружено патчей: ${patches.size}")
    var failed = false
    Patcher(PatcherConfig(apkFile = apk)).use { patcher ->
        patcher += patches
        runBlocking {
            patcher().collect { res ->
                if (res.exception != null) {
                    failed = true
                    println("[FAIL] ${res.patch.name}: ${res.exception}")
                } else {
                    println("[OK]   ${res.patch.name}")
                }
            }
        }
        val result = patcher.get()
        // Дамп патченых dex для разбора
        val dumpDir = java.io.File("build/verify-dex")
        dumpDir.mkdirs()
        var found = false
        for (dex in result.dexFiles) {
            val bytes = dex.stream.use { it.readBytes() }
            java.io.File(dumpDir, dex.name.replace('/', '_')).writeBytes(bytes)
            if (String(bytes, Charsets.ISO_8859_1).contains("patch_isTrustedByEmbeddedRoot")) found = true
        }
        println("Метод патча в dex: $found")
        if (!found) failed = true
    }
    if (failed) {
        println("VERIFY FAILED")
        System.exit(1)
    }
    println("VERIFY PASSED")
}
