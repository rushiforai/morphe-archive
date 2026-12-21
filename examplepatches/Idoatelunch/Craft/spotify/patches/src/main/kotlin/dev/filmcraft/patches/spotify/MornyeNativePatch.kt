package dev.filmcraft.patches.spotify

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val NATIVE_LIB_PATH = "native/arm64-v8a/libfilmcraft_mornye.so"
private const val APK_LIB_PATH = "lib/arm64-v8a/libfilmcraft_mornye.so"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val DOWNLOAD_SERVICE = "dev.filmcraft.extension.spotify.mornye.MornyeDownloadService"
private const val FGS_DATA_SYNC = "android.permission.FOREGROUND_SERVICE_DATA_SYNC"

/**
 * Packages the compiled ARM64 Mornye Rust download engine (libfilmcraft_mornye.so)
 * and registers MornyeDownloadService (foregroundServiceType=dataSync) in the manifest.
 */
internal val mornyeNativePatch = resourcePatch {
    execute {
        val stream = object {}.javaClass.classLoader.getResourceAsStream(NATIVE_LIB_PATH)
            ?: throw PatchException(
                "Missing embedded native engine resource '$NATIVE_LIB_PATH'. Run spotify/scripts/build-native.sh first."
            )
        val outFile = get(APK_LIB_PATH, copy = false)
        outFile.parentFile?.mkdirs()
        stream.use { input ->
            outFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
                ?: throw PatchException("AndroidManifest.xml has no root element")
            val hasFgsPerm = doc.getElementsByTagName("uses-permission").let { nodes ->
                (0 until nodes.length).any { idx ->
                    (nodes.item(idx) as? Element)?.getAttributeNS(ANDROID_NS, "name") == FGS_DATA_SYNC
                }
            }
            if (!hasFgsPerm) {
                val perm = doc.createElement("uses-permission")
                perm.setAttributeNS(ANDROID_NS, "android:name", FGS_DATA_SYNC)
                manifest.appendChild(perm)
            }
            val app = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml missing <application>")
            val hasService = doc.getElementsByTagName("service").let { nodes ->
                (0 until nodes.length).any { idx ->
                    (nodes.item(idx) as? Element)?.getAttributeNS(ANDROID_NS, "name") == DOWNLOAD_SERVICE
                }
            }
            if (!hasService) {
                val service = doc.createElement("service")
                service.setAttributeNS(ANDROID_NS, "android:name", DOWNLOAD_SERVICE)
                service.setAttributeNS(ANDROID_NS, "android:exported", "false")
                service.setAttributeNS(ANDROID_NS, "android:foregroundServiceType", "dataSync")
                app.appendChild(service)
            }
        }
    }
}
