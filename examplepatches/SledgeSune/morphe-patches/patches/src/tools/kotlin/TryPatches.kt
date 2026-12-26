import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.loadPatchesFromJar
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.system.exitProcess

/**
 * Applies this bundle's patches to a real APK and reports which ones fail. The app is never run.
 * `./gradlew tryPatches -Papk=<file.apk> -Ppkg=<package> [-Pout=<folder for the patched dex files>]`
 */
fun main(args: Array<String>) {
    val (apk, packageName, out) = args
    val bundle = File("build/libs").listFiles { file ->
        file.extension == "mpp" && !file.name.contains("sources") && !file.name.contains("javadoc")
    }!!.maxBy { it.lastModified() }
    val patches = loadPatchesFromJar(setOf(bundle)).filter { patch ->
        patch.compatibility?.any { it.packageName == packageName } == true
    }.toSet()
    println("${bundle.name}: ${patches.size} patches for $packageName")

    val outDir = File(out).apply { deleteRecursively(); mkdirs() }
    var failed = 0
    Patcher(PatcherConfig(File(apk), outDir.resolve("tmp"))).use { patcher ->
        patcher += patches
        runBlocking {
            patcher().collect { result ->
                val error = result.exception
                if (error != null) failed++
                println((if (error == null) "OK   " else "FAIL ") + (result.patch.name ?: "(internal)") +
                    (error?.let { "\n" + it.stackTraceToString().lines().take(12).joinToString("\n") } ?: ""))
            }
        }
        patcher.get().dexFiles.forEach { dex ->
            outDir.resolve(dex.name).outputStream().use { dex.stream.copyTo(it) }
        }
    }
    exitProcess(if (failed == 0) 0 else 1)
}
