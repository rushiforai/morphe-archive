package dev.mozkey.panta.patches.engine

import com.akshaykadam.pixelboard.patches.gboard.shared.childElements
import com.akshaykadam.pixelboard.patches.gboard.shared.setAndroidAttribute
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.ResourcePatch
import com.akshaykadam.pixelboard.patches.shared.resourcePatch
import java.io.File

private const val RESOURCE_LIB_MOZKEY = "panta/libs/arm64-v8a/libmozkey.so"
private const val RESOURCE_LIB_ZENZ = "panta/libs/arm64-v8a/libzenz.so"

internal fun mozkeyNativeLibsResourcePatch(
    mozcDataPathProvider: () -> String? = { null },
    zenzModelPathProvider: () -> String? = { null },
): ResourcePatch = resourcePatch(
    description = "Bundle libmozkey.so and libzenz.so into lib/arm64-v8a/ for W^X compliance.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        copyBundledResourceToApk(RESOURCE_LIB_MOZKEY, "lib/arm64-v8a/libmozkey.so")
        copyBundledResourceToApk(RESOURCE_LIB_ZENZ, "lib/arm64-v8a/libzenz.so")

        // Ensure Android extracts libmozkey.so / libzenz.so into nativeLibraryDir so dlopen() works
        // cleanly under Android 10-16 SELinux W^X enforcement.
        document("AndroidManifest.xml").use { manifestDocument ->
            val application = manifestDocument.documentElement
                .childElements("application")
                .firstOrNull()
                ?: error("Could not find <application> in AndroidManifest.xml")
            application.setAndroidAttribute("extractNativeLibs", "true")
        }

        // Optional: allow CLI / advanced users to embed mozc.data or zenz.gguf at patch time.
        mozcDataPathProvider()?.trim()?.takeIf { it.isNotEmpty() }?.let { rawPath ->
            val src = File(rawPath)
            require(src.isFile) { "Specified mozc.data file does not exist: $rawPath" }
            val dst = get("assets/mozkey/mozc.data", false)
            dst.parentFile?.mkdirs()
            src.copyTo(dst, overwrite = true)
        }
        zenzModelPathProvider()?.trim()?.takeIf { it.isNotEmpty() }?.let { rawPath ->
            val src = File(rawPath)
            require(src.isFile) { "Specified zenz.gguf file does not exist: $rawPath" }
            val dst = get("assets/mozkey/zenz.gguf", false)
            dst.parentFile?.mkdirs()
            src.copyTo(dst, overwrite = true)
        }
    }
}

context(context: com.akshaykadam.pixelboard.patches.shared.ResourcePatchContext)
private fun copyBundledResourceToApk(resourcePath: String, apkPath: String) = with(context) {
    val stream = object {}.javaClass.classLoader.getResourceAsStream(resourcePath)
        ?: error("Missing bundled native library resource: $resourcePath")
    val target = get(apkPath, false)
    target.parentFile?.mkdirs()
    stream.use { input ->
        target.outputStream().use { output ->
            input.copyTo(output)
        }
    }
}
