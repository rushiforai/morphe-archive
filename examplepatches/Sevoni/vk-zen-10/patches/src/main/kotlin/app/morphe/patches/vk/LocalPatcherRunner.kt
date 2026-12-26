package app.morphe.patches.vk

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkSigner
import app.morphe.patcher.apk.ApkUtils
import app.morphe.patcher.apk.ApkUtils.applyTo
import app.morphe.patches.vk.ad.clipsAdsPatch
import app.morphe.patches.vk.ad.feedAdsPatch
import app.morphe.patches.vk.ad.videoAdsPatch
import app.morphe.patches.vk.im.imBannersPatch
import app.morphe.patches.vk.layout.hideDonutPatch
import app.morphe.patches.vk.layout.navigationPatch
import app.morphe.patches.vk.misc.cloneAppPatch
import app.morphe.patches.vk.misc.iconColorPatch
import app.morphe.patches.vk.misc.nativePatch
import app.morphe.patches.vk.misc.pushNotificationsPatch
import app.morphe.patches.vk.misc.securityPatch
import app.morphe.patches.vk.misc.telemetryPatch
import app.morphe.patches.vk.misc.vpnDetectionPatch
import app.morphe.patches.vk.music.audioAdsPatch
import app.morphe.patches.vk.music.backgroundPlaybackPatch
import app.morphe.patches.vk.music.musicCachePatch
import app.morphe.patches.vk.video.videoQualityPatch
import kotlinx.coroutines.runBlocking
import java.io.File

fun main(args: Array<String>) {
    val inputApk = File(args.getOrNull(0) ?: "vk.apk").canonicalFile
    val outputApk = File(args.getOrNull(1) ?: "vk-patched.apk").canonicalFile

    require(inputApk.exists()) { "Input APK not found: ${inputApk.absolutePath}" }
    outputApk.parentFile?.mkdirs()

    println("==================================================")
    println("VK 10 Patches (fork of VK-Zen)")
    println("Input APK:  ${inputApk.absolutePath} (${inputApk.length() / (1024 * 1024)} MB)")
    println("Output APK: ${outputApk.absolutePath}")
    println("==================================================")

    val tempWorkingDir = File("build/tmp/patcher-work").canonicalFile.apply {
        deleteRecursively()
        mkdirs()
    }

    val tempApk = File(tempWorkingDir, "vk-temp.apk")
    inputApk.copyTo(tempApk, overwrite = true)

    val keyStoreFile = listOf(
        File("patches/morphe.bks"),
        File("morphe.bks"),
        File("../patches/morphe.bks"),
        File("../morphe.bks"),
    ).firstOrNull { it.exists() }?.canonicalFile
        ?: error("morphe.bks keystore not found")

    val keyStore = ApkSigner.readKeyStore(keyStoreFile.inputStream(), "morphekeystore")
    val cert = keyStore.getCertificate("morphe") as java.security.cert.X509Certificate
    val sha1Hex = java.security.MessageDigest.getInstance("SHA-1")
        .digest(cert.encoded).joinToString("") { "%02x".format(it) }
    println("Using certificate SHA-1: $sha1Hex")

    val config = PatcherConfig(
        apkFile = tempApk,
        temporaryFilesPath = File(tempWorkingDir, "morphe-temp"),
    )

    val patcher = Patcher(config)
    try {
        println("Registering patches...")
        patcher += setOf(
            imBannersPatch,
            hideDonutPatch,
            feedAdsPatch,
            clipsAdsPatch,
            videoAdsPatch,
            videoQualityPatch,
            navigationPatch,
            backgroundPlaybackPatch,
            audioAdsPatch,
            nativePatch,
            cloneAppPatch,
            iconColorPatch,
            securityPatch,
            pushNotificationsPatch,
            vpnDetectionPatch,
            musicCachePatch,
            telemetryPatch,
        )

        val failedPatches = mutableListOf<String>()
        println("Executing patches...")
        runBlocking {
            patcher().collect { result ->
                if (result.exception != null) {
                    System.err.println("FAILED: ${result.patch.name}")
                    result.exception?.printStackTrace()
                    failedPatches += result.patch.name ?: "unknown"
                } else {
                    println("SUCCESS: ${result.patch.name}")
                }
            }
        }
        check(failedPatches.isEmpty()) {
            "Some patches failed: ${failedPatches.joinToString()}"
        }

        println("Compiling patched resources and bytecode...")
        val patcherResult = patcher.get()

        println("Applying changes to APK...")
        patcherResult.applyTo(tempApk)

        println("Signing APK...")
        val keyStoreDetails = ApkUtils.KeyStoreDetails(
            keyStore = keyStoreFile,
            keyStorePassword = "morphekeystore",
            alias = "morphe",
            password = "morphekeystore",
        )
        ApkUtils.signApk(
            inputApkFile = tempApk,
            outputApkFile = outputApk,
            signer = "Morphe",
            keyStoreDetails = keyStoreDetails,
        )

        java.util.zip.ZipFile(outputApk).use { zf ->
            val arsc = zf.getEntry("resources.arsc")
            if (arsc != null) {
                println("Output resources.arsc method: ${arsc.method} (STORED = ${java.util.zip.ZipEntry.STORED})")
                check(arsc.method == java.util.zip.ZipEntry.STORED) {
                    "resources.arsc MUST be STORED (uncompressed) for Android 11+ compatibility!"
                }
            }
        }

        println("==================================================")
        println("Patching completed successfully!")
        println("Saved to: ${outputApk.absolutePath} (${outputApk.length() / (1024 * 1024)} MB)")
        println("==================================================")
    } finally {
        patcher.close()
        // Keep temporary files on failure for debugging, clean on success.
    }
}
