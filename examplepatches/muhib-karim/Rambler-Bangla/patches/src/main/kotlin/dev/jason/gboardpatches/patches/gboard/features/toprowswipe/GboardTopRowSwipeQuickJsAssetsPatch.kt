package dev.jason.gboardpatches.patches.gboard.features.toprowswipe

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardTopRowSwipeQuickJsAssetsPatch = resourcePatch(
    description = "複製 QuickJS-NG 原生引擎資產到 target APK。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { copyQuickJsNativeAssets() }
}

context(context: ResourcePatchContext)
private fun copyQuickJsNativeAssets() = with(context) {
    val loader = object {}.javaClass.classLoader
    val bytes = loader.getResourceAsStream(QUICKJS_RESOURCE_PATH)?.use { it.readBytes() }
        ?: error("QuickJS native asset \"$QUICKJS_RESOURCE_PATH\" not found")
    val target = this[QUICKJS_TARGET_ASSET_PATH, false]
    target.parentFile?.mkdirs()
    target.outputStream().use { it.write(bytes) }
}

private const val QUICKJS_RESOURCE_PATH = "quickjs-native/libgboardpatches_quickjs.so.gz"
private const val QUICKJS_TARGET_ASSET_PATH = "assets/gboardpatches/libgboardpatches_quickjs.so.gz"
