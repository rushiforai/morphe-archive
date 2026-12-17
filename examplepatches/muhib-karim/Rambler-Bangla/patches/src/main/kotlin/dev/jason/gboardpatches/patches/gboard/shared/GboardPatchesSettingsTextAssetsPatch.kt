package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import kotlin.text.Charsets.UTF_8

internal val gboardPatchesSettingsTextAssetsPatch = resourcePatch(
    description = "複製 Patches settings 二進位多語系字串表到 target APK。"
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        copyBundledSettingsTextAssets()
    }
}

context(context: ResourcePatchContext)
private fun copyBundledSettingsTextAssets() = with(context) {
    listBundledSettingsTextAssets().forEach { (relativePath, assetBytes) ->
        val targetPath = "$SETTINGS_TEXT_ASSET_TARGET_ROOT/$relativePath"
        val targetFile = this[targetPath, false]
        targetFile.parentFile?.mkdirs()
        targetFile.outputStream().use { output ->
            output.write(assetBytes)
        }
    }
}

private fun listBundledSettingsTextAssets(): List<Pair<String, ByteArray>> {
    val resourceClassLoader = object {}.javaClass.classLoader
    val indexedAssets = resourceClassLoader.getResourceAsStream(SETTINGS_TEXT_ASSET_INDEX_PATH)
        ?.bufferedReader(UTF_8)
        ?.use { reader ->
            val assets = mutableListOf<String>()
            while (true) {
                val line = reader.readLine() ?: break
                val trimmedLine = line.trim()
                if (trimmedLine.isNotEmpty() && !trimmedLine.startsWith("#")) {
                    assets += trimmedLine
                }
            }
            assets
        }
        ?: error("Settings text asset index \"$SETTINGS_TEXT_ASSET_INDEX_PATH\" not found")

    check(indexedAssets.isNotEmpty()) {
        "Settings text asset index \"$SETTINGS_TEXT_ASSET_INDEX_PATH\" does not list any assets"
    }

    val assets = mutableListOf<Pair<String, ByteArray>>()
    indexedAssets.forEach { relativePath ->
        val resourcePath = "$SETTINGS_TEXT_ASSET_RESOURCE_ROOT/$relativePath"
        val assetBytes = resourceClassLoader.getResourceAsStream(resourcePath)?.use { it.readBytes() }
            ?: error("Settings text asset resource \"$resourcePath\" not found")
        assets += relativePath to assetBytes
    }
    return assets
}

private const val SETTINGS_TEXT_ASSET_RESOURCE_ROOT = "gboard-settings-text"
private const val SETTINGS_TEXT_ASSET_INDEX_PATH = "$SETTINGS_TEXT_ASSET_RESOURCE_ROOT/index.txt"
private const val SETTINGS_TEXT_ASSET_TARGET_ROOT = "assets/gboard-settings-text"
