/**
 * Applies the "Cast to Chromecast" patch to an APK and verifies the DEX files with the Android SDK
 * tools, without Morphe Manager or the CLI.
 *
 * `./gradlew :patches:patchApk -PpatchApkInput=/abs/in.apk [-PpatchApkOutput=/abs/out-unsigned.apk]`
 *
 * Works on the stand-in in testing/stremio-stand-in and on Stremio itself, as an APK or as the
 * APKMirror bundle (.apkm, .apks or .xapk), which is merged into one APK first, as Morphe does.
 * Successful patching and verification do not establish device behavior.
 */
package app.streamiocast.patches.cast

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkMerger
import app.morphe.patcher.apk.ApkUtils.applyTo
import app.morphe.patcher.dex.SdkDexVerifier
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

fun main(arguments: Array<String>) {
    require(arguments.size in 1..2) { "Usage: PatchApkKt <input-apk> [output-apk]" }
    val argument = File(arguments[0]).canonicalFile
    require(argument.isFile) { "Input APK does not exist: $argument" }
    val output = arguments.getOrNull(1)?.let(::File)?.canonicalFile

    val sdk = System.getenv("ANDROID_HOME") ?: System.getenv("ANDROID_SDK_ROOT")
        ?: error("Set ANDROID_HOME for DEX verification")
    val workspace = Files.createTempDirectory("streamio-cast-patch").toFile()

    val input = if (argument.extension.lowercase() in setOf("apkm", "apks", "xapk")) {
        ApkMerger().mergeBundle(argument, Files.createTempDirectory("streamio-cast-merged").toFile()).apk
            .also { println("Merged the bundle into $it") }
    } else {
        argument
    }

    Patcher(PatcherConfig(input, workspace, verifier = SdkDexVerifier(File(sdk)), validate = true)).use { patcher ->
        patcher += setOf(castPatch)
        runBlocking {
            patcher().collect { result ->
                result.exception?.let { throw it }
                println("Applied: ${result.patch.name ?: "(internal patch)"}")
            }
        }
        val patched = patcher.get()
        if (output != null) {
            output.parentFile?.mkdirs()
            Files.copy(input.toPath(), output.toPath(), StandardCopyOption.REPLACE_EXISTING)
            patched.applyTo(output)
            println("Unsigned patched APK: $output")
        } else {
            println("Patched and DEX verified (no output written)")
        }
    }
}
