package dev.jason.gboardpatches.patches.gboard.features.japaneseconversion

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardThirdPartyNoticesPatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import java.util.logging.Logger

/**
 * Copies the zenz engine into the APK's assets/zenz: the arm64-v8a JNI library and the
 * zenz-v3.2-xsmall model (CC BY-SA 4.0). tools/zenz-native/build.sh prepares both before the patch
 * bundle is built; a build without them still patches, and Zenz reranking stays unavailable.
 */
internal val gboardJapaneseConversionAssetsPatch = resourcePatch(
    description = "複製 Zenz（日文變換 AI）函式庫與模型到 target APK 的 assets。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    // The zenz model (CC BY-SA 4.0) and llama.cpp (MIT) need their notices in the APK.
    dependsOn(gboardThirdPartyNoticesPatch)

    finalize {
        copyZenzAssets()
    }
}

context(context: ResourcePatchContext)
private fun copyZenzAssets() = with(context) {
    ZENZ_ASSETS.forEach { relativePath ->
        val resourcePath = "$ZENZ_ASSET_RESOURCE_ROOT/$relativePath"
        val stream = object {}.javaClass.classLoader.getResourceAsStream(resourcePath)
        if (stream == null) {
            Logger.getLogger("GboardJapaneseConversion")
                .warning("Zenz asset \"$resourcePath\" is not bundled; Zenz reranking will be unavailable")
            return@forEach
        }
        val target = this["$ZENZ_ASSET_TARGET_ROOT/$relativePath", false]
        target.parentFile?.mkdirs()
        stream.use { input -> target.outputStream().use { output -> input.copyTo(output) } }
    }
}

internal val ZENZ_ASSETS = listOf(
    "arm64-v8a/libgboardpatches_zenz.so",
    "zenz-v3.2-xsmall-q5_k_m.gguf",
)
private const val ZENZ_ASSET_RESOURCE_ROOT = "zenz-assets"
private const val ZENZ_ASSET_TARGET_ROOT = "assets/zenz"
