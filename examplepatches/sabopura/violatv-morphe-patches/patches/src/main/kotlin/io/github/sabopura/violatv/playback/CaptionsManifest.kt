package io.github.sabopura.violatv.playback

import app.morphe.patcher.patch.resourcePatch
import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.hooks.Injection
import io.github.sabopura.violatv.hooks.Ledger
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.registry.Registry
import org.w3c.dom.Element

private const val LOCAL_ASR_SERVICE = "io.github.sabopura.violatv.playback.LocalAsrService"
private const val ASR_LIB_NAME = "libviolatv_asr.so"
private val SUPPORTED_ABIS = listOf("arm64-v8a", "x86_64")

private object CaptionsNativeResources

private fun nativeLibBytes(abi: String): ByteArray =
    CaptionsNativeResources::class.java.getResourceAsStream("jni/$abi/$ASR_LIB_NAME")?.use { it.readBytes() }
        ?: throw IllegalStateException("the patches file lacks jni/$abi/$ASR_LIB_NAME")

/**
 * Bundles the on-device speech recognition native library (transcribe.cpp for Cohere Transcribe 2.0 Nano)
 * into each matching ABI directory of the patched APK, and declares the isolated :asr process service in
 * AndroidManifest.xml so native speech inference never risks crashing or bloating Twitch's main process.
 */
internal val captionsManifestPatch = resourcePatch {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch)

    execute {
        val entries = listApkEntries("lib")
        val addedLibs = mutableListOf<String>()
        for (abi in SUPPORTED_ABIS) {
            val prefix = "lib/$abi/"
            if (entries.any { it.startsWith(prefix) }) {
                val rel = "$prefix$ASR_LIB_NAME"
                val target = get(rel, copy = false)
                target.parentFile?.mkdirs()
                target.writeBytes(nativeLibBytes(abi))
                addedLibs += rel
                Ledger.record(Injection(Registry.liveCaptions.id, "Resource", rel))
            }
        }
        if (addedLibs.isNotEmpty()) {
            // Keep injected .so files STORED (uncompressed) and 16KB page-aligned alongside Twitch's own .so files.
            val searchRoots = listOfNotNull(fileWorkspace, fileWorkspace.parentFile)
            val uf = searchRoots.flatMap { it.walkTopDown().maxDepth(3).toList() }
                .firstOrNull { it.isFile && it.name == "uncompressed-files.json" }
            if (uf != null) {
                val text = uf.readText()
                val updated = when {
                    text.contains("\"extensions\"") && !text.contains("\".so\"") -> {
                        val b = text.indexOf('[', text.indexOf("\"extensions\""))
                        if (b >= 0) text.substring(0, b + 1) + "\".so\"," + text.substring(b + 1) else text
                    }
                    text.contains("\"paths\"") -> {
                        val b = text.indexOf('[', text.indexOf("\"paths\""))
                        val insert = addedLibs.joinToString(",") { "\"$it\"" } + ","
                        if (b >= 0) text.substring(0, b + 1) + insert + text.substring(b + 1) else text
                    }
                    else -> text
                }
                uf.writeText(updated)
            }
        }
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val service = manifest.createElement("service")
            service.setAttribute("android:name", LOCAL_ASR_SERVICE)
            service.setAttribute("android:exported", "false")
            service.setAttribute("android:process", ":asr")
            application.appendChild(service)
            Ledger.record(Injection(Registry.liveCaptions.id, "Manifest", "+service: $LOCAL_ASR_SERVICE"))
        }
    }
}
