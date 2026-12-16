import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkMerger
import app.morphe.patcher.apk.ApkUtils
import app.morphe.patcher.apk.ApkUtils.applyTo
import app.morphe.patcher.patch.PatchLoader
import kotlinx.coroutines.runBlocking
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.system.exitProcess

/**
 * Applies the built patches to an extracted APK bundle, for testing with adb.
 *
 * Arguments: patches file, folder with base.apk and its splits, output folder, keystore.
 */
fun main(args: Array<String>) {
    val (patchesFile, bundle, output, keyStore) = args.map(::File)
    output.deleteRecursively()
    output.mkdirs()

    val work = output.resolve("work")
    val patchedBase = work.resolve("base.apk")
    var failed = false

    // The splits have to be merged first, like Morphe Manager does, because they all need the same package name.
    val archive = work.resolve("bundle.apkm")
    work.mkdirs()
    ZipOutputStream(archive.outputStream()).use { zip ->
        zip.setLevel(0)
        bundle.listFiles { file -> file.extension == "apk" }!!.forEach { file ->
            zip.putNextEntry(ZipEntry(file.name))
            file.inputStream().use { it.copyTo(zip) }
            zip.closeEntry()
        }
    }
    val merged = ApkMerger().mergeBundle(archive, work.resolve("merged").apply { mkdirs() }).apk

    Patcher(PatcherConfig(merged, work.resolve("patcher"))).use { patcher ->
        patcher += PatchLoader.Jar(setOf(patchesFile))

        runBlocking {
            patcher().collect { result ->
                val error = result.exception
                println("${if (error == null) "OK    " else "FAILED"} ${result.patch.name}")
                if (error != null) {
                    failed = true
                    error.printStackTrace()
                }
            }
        }
        if (failed) exitProcess(1)

        merged.copyTo(patchedBase)
        patcher.get().applyTo(patchedBase)
    }

    val key = ApkUtils.KeyStoreDetails(keyStore, alias = "debug", password = "")
    val signed = output.resolve("patched.apk")
    ApkUtils.signApk(patchedBase, signed, "tekel-silen", key)

    work.deleteRecursively()
    println("Signed $signed")
}
