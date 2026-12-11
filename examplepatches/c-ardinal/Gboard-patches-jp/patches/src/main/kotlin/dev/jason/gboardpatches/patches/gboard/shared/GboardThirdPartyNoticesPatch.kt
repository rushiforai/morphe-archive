package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

/**
 * Copies the third-party notices and license texts (NOTICE, licenses/ and this project's LICENSE,
 * bundled by the generateThirdPartyNotices Gradle task) into the target APK, so every APK that
 * carries bundled third-party code or models also carries their notices.
 */
internal val gboardThirdPartyNoticesPatch = resourcePatch(
    description = "複製第三方授權聲明到 target APK 的 assets。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        copyThirdPartyNotices()
    }
}

context(context: ResourcePatchContext)
private fun copyThirdPartyNotices() = with(context) {
    val stream = object {}.javaClass.classLoader.getResourceAsStream(THIRD_PARTY_NOTICES_RESOURCE_PATH)
        ?: error("Third-party notices \"$THIRD_PARTY_NOTICES_RESOURCE_PATH\" are not bundled")
    val target = this[THIRD_PARTY_NOTICES_ASSET_PATH, false]
    target.parentFile?.mkdirs()
    stream.use { input -> target.outputStream().use { output -> input.copyTo(output) } }
}

internal const val THIRD_PARTY_NOTICES_RESOURCE_PATH = "third-party-notices/THIRD_PARTY_NOTICES.txt"
internal const val THIRD_PARTY_NOTICES_ASSET_PATH = "assets/gboard_patches/THIRD_PARTY_NOTICES.txt"
