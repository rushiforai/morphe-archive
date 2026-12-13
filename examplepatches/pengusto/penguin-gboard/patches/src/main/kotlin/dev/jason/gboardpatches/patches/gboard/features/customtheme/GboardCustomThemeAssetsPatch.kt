package dev.jason.gboardpatches.patches.gboard.features.customtheme

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardCustomThemeAssetsPatch = resourcePatch(
    description = "複製 Custom Theme catalog 到 target APK。"
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { copyCustomThemeAssets() }
}

context(context: ResourcePatchContext)
private fun copyCustomThemeAssets() = with(context) {
    val loader = object {}.javaClass.classLoader
    fun readResource(relativePath: String): ByteArray? =
        loader.getResourceAsStream("$RESOURCE_ROOT/$relativePath")?.use { it.readBytes() }
    fun writeAsset(relativePath: String, bytes: ByteArray) {
        val target = this["assets/gboard-custom-themes/$relativePath", false]
        target.parentFile?.mkdirs()
        target.outputStream().use { it.write(bytes) }
    }

    val catalogBytes = readResource("catalog.json") ?: error("Custom Theme catalog not found")
    val catalog = JsonParser.parseString(catalogBytes.toString(Charsets.UTF_8)).asJsonObject
    val packs = catalog.getAsJsonArray("packs")
    // A bundled pack ships inside the APK. Private packs are only present in local builds;
    // without their archive the pack is left out of the catalog instead of failing.
    val bundledPacks = packs.map { it.asJsonObject }.filter { pack -> bundledAsset(pack) != null }
    for (pack in bundledPacks) {
        val relativePath = checkNotNull(bundledAsset(pack)).removePrefix(BUNDLED_ASSET_PREFIX)
        val bytes = readResource(relativePath)
        if (bytes == null) packs.remove(pack) else writeAsset(relativePath, bytes)
    }
    val catalogJson = GsonBuilder().disableHtmlEscaping().create().toJson(catalog)
    writeAsset("catalog.json", catalogJson.toByteArray(Charsets.UTF_8))
}

private fun bundledAsset(pack: JsonObject): String? {
    val asset = pack.get("asset")?.asString ?: return null
    check(asset.startsWith("${BUNDLED_ASSET_PREFIX}packs/") && asset.endsWith(".zip") && ".." !in asset) {
        "Unsafe bundled theme pack asset: $asset"
    }
    return asset
}

private const val RESOURCE_ROOT = "custom-theme-assets"
private const val BUNDLED_ASSET_PREFIX = "gboard-custom-themes/"
