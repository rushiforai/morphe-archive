package util

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkUtils
import app.morphe.patcher.dex.DexVerifier
import app.morphe.patcher.dex.NoOpDexVerifier
import app.morphe.patcher.dex.SdkDexVerifier
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.loadPatchesFromJar
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.system.exitProcess

/**
 * Applies the patches to an APK the same way as Morphe Manager, but with the validation of the patcher turned on,
 * and with each DEX file verified. Used by the Gradle task `patchApk`.
 *
 * Without names it applies the patches that are selected by default, or every one if it applies them separately.
 */
fun main(args: Array<String>) {
    val (bundle, apk, output, keyStore) = args.take(4).map(::File)
    val names = args[4].split(',').map { it.trim() }.filter { it.isNotEmpty() }
    val separately = args[5].toBooleanStrict()

    require(apk.isFile) { "The APK does not exist: $apk" }

    val allPatches = loadPatchesFromJar(setOf(bundle))
    val unknown = names - allPatches.map { it.name }.toSet()
    require(unknown.isEmpty()) {
        "Unknown patches: $unknown. Use one or more of: ${allPatches.map { it.name }.sortedBy { it }}"
    }
    val patches = allPatches
        .filter { if (names.isEmpty()) it.default || separately else it.name in names }
        .sortedBy { it.name }.toSet()
    output.mkdirs()

    val failed = if (separately) {
        // Finds patches that only work because another patch is also applied.
        patches.filterNot { patchApk(setOf(it), apk, output.resolve("temporary"), NoOpDexVerifier, null) }
    } else {
        val patched = output.resolve("${apk.nameWithoutExtension}-patched.apk")
        val verifier = sdkVerifier()
        val success = patchApk(patches, apk, output.resolve("temporary"), verifier, patched)
        if (success) {
            keyStore.absoluteFile.parentFile.mkdirs()
            ApkUtils.signApk(
                patched,
                patched,
                "Low Mist",
                ApkUtils.KeyStoreDetails(keyStore, alias = "Low Mist", password = "low-mist")
            )
            verifier.verifyApkFile(patched)
            println("\nPatched APK: $patched")
        }
        if (success) emptyList() else patches.toList()
    }

    if (failed.isNotEmpty()) {
        System.err.println("\nPatching failed${if (separately) " for ${failed.map { it.name }}" else ""}")
        exitProcess(1)
    }
}

private fun sdkVerifier(): DexVerifier {
    val sdk = (System.getenv("ANDROID_HOME") ?: System.getenv("ANDROID_SDK_ROOT"))?.let(::File)
    if (sdk?.resolve("build-tools")?.isDirectory == true) return SdkDexVerifier(sdk)

    System.err.println("ANDROID_HOME has no build-tools, so the patched APK is not verified")
    return NoOpDexVerifier
}

/**
 * @return If all patches were applied.
 */
private fun patchApk(
    patches: Set<Patch>,
    apk: File,
    temporaryFiles: File,
    verifier: DexVerifier,
    patchedApk: File?
): Boolean {
    var success = true
    val config = PatcherConfig(apk, temporaryFiles, verifier = verifier, validate = true)

    Patcher(config).use { patcher ->
        patcher += patches

        runBlocking {
            patcher().collect { result ->
                val name = result.patch.name ?: return@collect
                val exception = result.exception
                if (exception == null) {
                    println("  applied  $name")
                } else {
                    success = false
                    println("  FAILED   $name\n${exception.stackTraceToString().prependIndent("    ")}")
                }
            }
        }

        if (success && patchedApk != null) patcher.writeApk(patchedApk)
    }
    temporaryFiles.deleteRecursively()

    return success
}
