import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.loadPatchesFromJar
import kotlinx.coroutines.runBlocking
import java.io.File

fun main(args: Array<String>) {
    val patches = loadPatchesFromJar(setOf(File(args[1])))
    check(patches.size == 1) { "Expected exactly one patch, found ${patches.size}" }
    Patcher(PatcherConfig(apkFile = File(args[0]))).use { patcher ->
        patcher += patches
        var succeeded = 0
        runBlocking {
            patcher().collect { result ->
                result.exception?.let { throw it }
                println("PATCH SUCCESS: ${result.patch}")
                succeeded++
            }
        }
        check(succeeded == 1)
        val output = patcher.get()
        check(output.dexFiles.isNotEmpty())
        val dir = File(args[2]).apply { mkdirs() }
        output.dexFiles.forEach { dex ->
            println("DEX: ${dex.name}")
            dex.stream.use { input -> File(dir, dex.name).outputStream().use { input.copyTo(it) } }
        }
    }
}
