/**
 * PixelBoard - Gboard Enhancement Mod
 *
 * Maintained and customized by Akshay Kadam (@Akshayykadam)
 * Repository: https://github.com/Akshayykadam/PixelBoard
 * Based on upstream Gboard patch framework by Jason Wu (@jasonwu1994)
 * Licensed under the GNU General Public License v3.0 (GPLv3)
 */
package com.akshaykadam.pixelboard.patches.gboard.registry

import com.akshaykadam.pixelboard.patches.shared.Patch
import com.akshaykadam.pixelboard.patches.shared.ResourcePatchBuilder
import com.akshaykadam.pixelboard.patches.shared.resourcePatch
import com.akshaykadam.pixelboard.patches.shared.stringOption
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.akshaykadam.pixelboard.patches.gboard.features.advancedvoice.gboardAdvancedVoiceFeatureMarkerPatch
import com.akshaykadam.pixelboard.patches.gboard.features.packagerename.applyGboardApplicationDisplayName
import com.akshaykadam.pixelboard.patches.gboard.features.packagerename.applyGboardApplicationDisplayNameResource
import com.akshaykadam.pixelboard.patches.gboard.features.packagerename.gboardLocalSigningCertificatePatch
import com.akshaykadam.pixelboard.patches.gboard.features.packagerename.gboardPackageRenameResourcePatch
import com.akshaykadam.pixelboard.patches.gboard.features.packagerename.isValidGboardAppDisplayName
import com.akshaykadam.pixelboard.patches.gboard.features.packagerename.isValidSigningCertificateSha256
import com.akshaykadam.pixelboard.patches.gboard.features.packagerename.SIGNING_CERTIFICATE_SHA256_OPTION
import com.akshaykadam.pixelboard.patches.gboard.features.phenotype.gboardPhenotypeBaselinePatch
import com.akshaykadam.pixelboard.patches.gboard.features.signaturebypass.gboardSignatureBypassBytecodePatch
import com.akshaykadam.pixelboard.patches.gboard.features.writingtools.gboardAiWritingToolsFeatureMarkerPatch
import com.akshaykadam.pixelboard.patches.gboard.features.writingtools.gboardAiWritingTools1803AutoFixAcceptancePatch
import com.akshaykadam.pixelboard.patches.gboard.features.writingtools.gboardAiWritingTools1803AutoFixRoutePatch
import com.akshaykadam.pixelboard.patches.gboard.features.writingtools.gboardAiWritingTools1803GenAiInitPatch
import com.akshaykadam.pixelboard.patches.gboard.features.writingtools.gboardAiWritingTools1803GenAiRefreshPatch
import com.akshaykadam.pixelboard.patches.gboard.features.writingtools.gboardAiWritingTools1803SmartEditInitPatch
import com.akshaykadam.pixelboard.patches.gboard.features.writingtools.gboardAiWritingTools1883HandlerTagPatch
import com.akshaykadam.pixelboard.patches.gboard.features.writingtools.gboardAiWritingToolsFlagValuePatch
import com.akshaykadam.pixelboard.patches.gboard.shared.gboardPatchesSettingsPatch
import com.akshaykadam.pixelboard.patches.gboard.shared.generated.GboardTargetAdmission
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD_SIGNATURE_BYPASS
import com.akshaykadam.pixelboard.patches.shared.PatchBuildInfo
import dev.mozkey.panta.patches.pantaPublishedPatches

private fun gboardPublicResourcePatch(
    featureId: String,
    name: String,
    description: String,
    default: Boolean,
    block: ResourcePatchBuilder.() -> Unit,
) = GboardTargetAdmission.admittedContributions(featureId).let { admitted ->
    resourcePatch(
        name = name.takeIf { admitted.isNotEmpty() },
        description = description,
        default = default,
    ) {
        if (admitted.isNotEmpty()) {
            block()
            GboardContributionWiring.wireAdmitted(featureId, admitted, this)
        }
    }
}

val gboardAdvancedVoiceTypingPatch = gboardPublicResourcePatch(
    featureId = "advanced_voice_typing",
    name = "Advanced Voice Typing",
    description = "自動句読点とランブラーモード付きの高度な音声入力を使えるようにします。",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAdvancedVoiceFeatureMarkerPatch,
    )
}

val gboardAiWritingToolsPatch = gboardPublicResourcePatch(
    featureId = "ai_writing_tools",
    name = "AI Writing Tools",
    description = "AI 文章ツールを、すべての言語で使えるようにします。",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAiWritingToolsFeatureMarkerPatch,
        gboardAiWritingToolsFlagValuePatch,
        gboardAiWritingTools1803AutoFixRoutePatch,
        gboardAiWritingTools1803AutoFixAcceptancePatch,
        gboardAiWritingTools1803GenAiInitPatch,
        gboardAiWritingTools1803GenAiRefreshPatch,
        gboardAiWritingTools1803SmartEditInitPatch,
        gboardAiWritingTools1883HandlerTagPatch,
    )
}

val gboardSignatureBypassPatch = gboardPublicResourcePatch(
    featureId = "add_gboard_signature_bypass",
    name = "Add Gboard Signature Bypass",
    description = "Gboard の署名チェック（許可リストの確認）を常に通るようにします。",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD_SIGNATURE_BYPASS)

    dependsOn(
        gboardSignatureBypassBytecodePatch
    )
}

val gboardPackageRenamePatch = gboardPublicResourcePatch(
    featureId = "package_rename",
    name = "Package Rename",
    description = "パッケージ名を dev.mozkey.panta.gboard に変え、アプリ名を選べるようにします。" +
        "公式 Gboard や他の Panta と並べてインストールできます。",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    val appDisplayName = stringOption(
        key = "app_display_name",
        default = if (PatchBuildInfo.DEBUG) "Panta Debug" else "Panta",
        values = linkedMapOf<String, String>().apply {
            if (PatchBuildInfo.DEBUG) {
                put("Panta Debug", "Panta Debug")
            }
            put("Panta", "Panta")
            put("PixelBoard", "PixelBoard")
            put("Gboard", "Gboard")
            put("Gboard Dev", "Gboard Dev")
            put("Gboard Patches", "Gboard Patches")
            put("Gboard Mod", "Gboard Mod")
        },
        title = "アプリ名",
        description = "",
        required = true,
    ) { value ->
        isValidGboardAppDisplayName(value)
    }
    val signingCertificate = stringOption(
        key = SIGNING_CERTIFICATE_SHA256_OPTION,
        title = "署名証明書の SHA-256",
        description = "任意。Gboard 18.6.10・18.8.3・18.8.4 向けに署名する証明書の SHA-256 ダイジェストです。",
    ) { value ->
        isValidSigningCertificateSha256(value)
    }

    dependsOn(
        gboardPackageRenameResourcePatch,
        gboardLocalSigningCertificatePatch { signingCertificate.value },
        gboardPhenotypeBaselinePatch,
    )

    finalize {
        document("AndroidManifest.xml").use { manifestDocument ->
            applyGboardApplicationDisplayName(
                manifestDocument = manifestDocument,
                displayName = checkNotNull(appDisplayName.value),
            )
        }
        applyGboardApplicationDisplayNameResource(checkNotNull(appDisplayName.value))
    }
}

object GboardPublishedPatchCatalog {
    val publishedRegistrations: Set<Patch<*>> = (linkedSetOf(
        gboardAdvancedVoiceTypingPatch,
        gboardAiWritingToolsPatch,
        gboardSignatureBypassPatch,
        gboardPackageRenamePatch,
    ) + pantaPublishedPatches).filterTo(linkedSetOf()) { patch -> patch.name != null }

    @Suppress("DEPRECATION")
    fun publishedInventory(version: String): String {
        val publishedPatches = publishedRegistrations.sortedBy { patch -> patch.name }.map { patch ->
            PublishedPatch(
                name = patch.name!!,
                description = patch.description,
                use = patch.use,
                dependencies = patch.dependencies.mapNotNull { dependency -> dependency.name }.sorted(),
                compatiblePackages = patch.compatiblePackages?.associate { (packageName, versions) ->
                    packageName to versions
                },
                options = patch.options.values.map { option ->
                    PublishedPatch.Option(
                        key = option.key,
                        title = option.title,
                        description = option.description,
                        required = option.required,
                        type = option.type.toString(),
                        default = option.default,
                        values = option.values,
                    )
                },
            )
        }
        val gson = GsonBuilder()
            .serializeNulls()
            .disableHtmlEscaping()
            .setPrettyPrinting()
            .create()
        val inventory = JsonObject().apply {
            addProperty("version", version)
            add("patches", gson.toJsonTree(publishedPatches))
        }

        return gson.toJson(inventory) + "\n"
    }

    private class PublishedPatch(
        val name: String,
        val description: String?,
        val use: Boolean,
        val dependencies: List<String>,
        val compatiblePackages: Map<String, Set<String>?>?,
        val options: List<Option>,
    ) {
        class Option(
            val key: String,
            val title: String?,
            val description: String?,
            val required: Boolean,
            val type: String,
            val default: Any?,
            val values: Map<String, Any?>?,
        )
    }
}
