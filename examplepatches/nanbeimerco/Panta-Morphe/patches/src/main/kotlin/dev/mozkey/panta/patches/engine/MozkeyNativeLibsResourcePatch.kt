package dev.mozkey.panta.patches.engine

import com.akshaykadam.pixelboard.patches.gboard.shared.childElements
import com.akshaykadam.pixelboard.patches.gboard.shared.setAndroidAttribute
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.ResourcePatch
import com.akshaykadam.pixelboard.patches.shared.resourcePatch
import java.io.File

private const val RESOURCE_LIB_MOZKEY = "panta/libs/arm64-v8a/libmozkey.so"
private const val RESOURCE_LIB_ZENZ = "panta/libs/arm64-v8a/libzenz.so"
// Sumire glide engine (KazumaProject/JapaneseKeyboard, MIT) and its models.
private const val RESOURCE_LIB_SUMIRE = "panta/libs/arm64-v8a/libsumire.so"
private val GLIDE_MODELS = listOf("sumire_glide_v1.sgm", "sumire_kana_v1.slm")
// Meltype Japanese/English detection dictionaries (GPL-3.0-or-later; data notices in
// THIRD_PARTY_NOTICES.md). Kept in git: it is small and versioned with the Java port.
private const val RESOURCE_MELTYPE_DICT = "panta/meltype/meltype_dict.zip"

internal fun mozkeyNativeLibsResourcePatch(
    mozcDataPathProvider: () -> String? = { null },
    zenzModelPathProvider: () -> String? = { null },
): ResourcePatch = resourcePatch(
    description = "Bundle libmozkey.so, libzenz.so and libsumire.so into lib/arm64-v8a/ for W^X compliance, " +
        "the glide models into assets/mozkey/glide/ and the Meltype dictionaries into assets/mozkey/meltype/.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        copyBundledResourceToApk(RESOURCE_LIB_MOZKEY, "lib/arm64-v8a/libmozkey.so")
        copyBundledResourceToApk(RESOURCE_LIB_ZENZ, "lib/arm64-v8a/libzenz.so")
        copyBundledResourceToApk(RESOURCE_LIB_SUMIRE, "lib/arm64-v8a/libsumire.so")
        for (model in GLIDE_MODELS) {
            copyBundledResourceToApk("panta/glide/$model", "assets/mozkey/glide/$model")
        }
        copyBundledResourceToApk(RESOURCE_MELTYPE_DICT, "assets/mozkey/meltype/meltype_dict.zip")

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
