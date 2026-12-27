package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Document

internal val voiceFeatureMarkerPatch = resourcePatch(
    description = "Mark the Gboard GigaAM-Dev & Cloud Voice feature.",
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    finalize { applyFeatureMarker(this, VoiceConstants.FEATURE_MARKER) }
}

private val PACKAGE_NAME_REGEX = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")

@Suppress("unused")
val gboardVoiceInputPatch = resourcePatch(
    name = "GigaAM-Dev & Cloud Voice",
    description = "Lightweight offline GigaAM-Dev (transcribe.cpp), cloud ASR (ElevenLabs, Deepgram, Groq), dynamic dictation modal with pause/resume, and external offline YDIC dictionary for Gboard.",
    default = true,
) {
    val packageNameOption = stringOption(
        key = "package_name",
        default = null,
        title = "Package name override (optional)",
        description = "Rename the patched APK package, permissions, and provider authorities.",
        required = false,
    )
    val appDisplayNameOption = stringOption(
        key = "app_display_name",
        default = null,
        title = "App display name override (optional)",
        description = "Override android:label on the patched application element.",
        required = false,
    )
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    dependsOn(
        voiceExtensionCarrierPatch,
        voiceSignatureBypassPatch,
        voiceDictationHookPatch,
        voiceSpacebarHookPatch,
        liquidGlassKeyEffectsCompatPatch,
        yandexDictHookPatch,
        voiceManifestPatch,
        voiceNativeLibsPatch,
        voiceSettingsEntryPatch,
        voiceFeatureMarkerPatch,
    )
    execute {
        applyOptionalPackageRename(this, packageNameOption.value, appDisplayNameOption.value)
    }
}

private fun applyOptionalPackageRename(context: ResourcePatchContext, targetPackageRaw: String?, displayNameRaw: String?) {
    val targetPackage = targetPackageRaw?.trim()?.takeIf { it.isNotEmpty() }
    val displayName = displayNameRaw?.trim()?.takeIf { it.isNotEmpty() }
    if (targetPackage == null && displayName == null) return
    context.document("AndroidManifest.xml").use { renameManifestPackage(it, targetPackage, displayName) }
}

internal fun renameManifestPackage(document: Document, targetPackage: String?, displayName: String? = null) {
    val manifest = document.documentElement
    val sourcePackage = manifest.getAttribute("package").trim()
    if (targetPackage != null && targetPackage != sourcePackage) {
        require(PACKAGE_NAME_REGEX.matches(targetPackage)) { "Invalid target package name: '$targetPackage'" }
        manifest.setAttribute("package", targetPackage)
        val rewritableAttrs = mapOf(
            "permission" to setOf("name"), "uses-permission" to setOf("name"), "uses-permission-sdk-23" to setOf("name"),
            "provider" to setOf("authorities", "permission", "readPermission", "writePermission"),
            "receiver" to setOf("permission"), "service" to setOf("permission"),
            "activity" to setOf("permission"), "activity-alias" to setOf("permission"),
            "data" to setOf("host"), "meta-data" to setOf("name", "value"),
        )
        manifest.getElementsByTagName("*").elements().forEach { element ->
            val attrs = rewritableAttrs[element.tagName] ?: return@forEach
            attrs.forEach { attrName ->
                val current = element.androidAttribute(attrName) ?: return@forEach
                val updated = current.split(';').joinToString(";") { token ->
                    when {
                        token == sourcePackage -> targetPackage
                        token.startsWith("$sourcePackage.") -> "$targetPackage.${token.removePrefix("$sourcePackage.")}"
                        token == "deeplink.$sourcePackage" -> "deeplink.$targetPackage"
                        token.endsWith(":$sourcePackage") -> "${token.removeSuffix(":$sourcePackage")}:$targetPackage"
                        else -> token
                    }
                }
                if (updated != current) element.setAndroidAttribute(attrName, updated)
            }
        }
    }
    if (displayName != null) {
        manifest.childElements("application").firstOrNull()?.setAndroidAttribute("label", displayName)
    }
}
