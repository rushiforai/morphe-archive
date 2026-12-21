import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.loadPatchesFromJar
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.runBlocking

/** Local only. Expects the original base APK, an MPP and optional exact patch names. */
fun main(args: Array<String>) {
    require(args.size >= 2)
    val requested = args.drop(2).toSet()
    val patches = loadPatchesFromJar(setOf(File(args[1]))).filter {
        requested.isEmpty() || it.name in requested
    }.toSet()
    require(patches.isNotEmpty() && (requested.isEmpty() || requested.size == patches.size))
    val work = Files.createTempDirectory("nql-smoke").toFile()
    try {
        Patcher(PatcherConfig(File(args[0]), work)).use { patcher ->
            patcher += patches
            var failures = 0
            runBlocking {
                patcher().collect { result ->
                    println("${result.patch.name}: ${result.exception?.message ?: "OK"}")
                    result.exception?.let { failures++; it.printStackTrace() }
                }
            }
            check(failures == 0) { "$failures failed patches" }
            patcher.writeApk(work.resolve("test.apk"))
            check(work.resolve("test.apk").length() > 0)
            println("Rebuilt APK with ${patches.size} selected patches")
        }
    } finally {
        work.deleteRecursively()
    }
}
