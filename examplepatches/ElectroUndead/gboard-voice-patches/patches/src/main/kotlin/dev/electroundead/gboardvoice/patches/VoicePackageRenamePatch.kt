package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Document

private val PACKAGE_NAME_REGEX = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")

@Suppress("unused")
val gboardStandalonePackageRenamePatch = resourcePatch(
    name = "Standalone Package Rename",
    description = "Version-independent package ID and app label override for cloning Gboard without GboardSamsung patches. " +
        "Disabled by default to avoid duplicating GboardSamsung's Package Rename.",
    default = false,
) {
    val packageNameOption = stringOption(
        key = "package_name",
        default = VoiceConstants.DEFAULT_STANDALONE_PACKAGE_NAME,
        values = linkedMapOf(
            VoiceConstants.DEFAULT_STANDALONE_PACKAGE_NAME to VoiceConstants.DEFAULT_STANDALONE_PACKAGE_NAME,
            VoiceConstants.PATCHED_PACKAGE_NAME to VoiceConstants.PATCHED_PACKAGE_NAME,
            VoiceConstants.PACKAGE_NAME to VoiceConstants.PACKAGE_NAME,
        ),
        title = "Package name / Имя пакета",
        description = "Rename the patched APK package, permissions, provider authorities, and settings intents.",
        required = true,
    ) { value ->
        isValidStandalonePackageName(value)
    }

    val appDisplayNameOption = stringOption(
        key = "app_display_name",
        default = "Gboard ASR",
        values = linkedMapOf(
            "Gboard ASR" to "Gboard ASR",
            "Gboard" to "Gboard",
            "Gboard Mod" to "Gboard Mod",
        ),
        title = "App name / Название приложения",
        description = "Override android:label on the patched application element.",
        required = false,
    )

    compatibleWith(VoiceConstants.STOCK)
    category(VoiceConstants.CATEGORY_GBOARD_ASR)
    dependsOn(voiceSignatureBypassPatch)

    finalize {
        applyStandalonePackageRename(this, packageNameOption.value, appDisplayNameOption.value)
    }
}

internal fun isValidStandalonePackageName(value: String?): Boolean {
    val trimmed = value?.trim() ?: return false
    return trimmed.length in 3..255 && PACKAGE_NAME_REGEX.matches(trimmed)
}

internal fun applyStandalonePackageRename(
    context: ResourcePatchContext,
    targetPackageRaw: String?,
    displayNameRaw: String?,
) {
    val targetPackage = targetPackageRaw?.trim()?.takeIf { it.isNotEmpty() }
    val displayName = displayNameRaw?.trim()?.takeIf { it.isNotEmpty() }
    if (targetPackage == null && displayName == null) return
    with(context) {

    var previousPackage: String? = null
    document("AndroidManifest.xml").use { manifestDoc ->
        previousPackage = manifestDoc.documentElement.getAttribute("package").trim()
        renameManifestPackage(manifestDoc, targetPackage, displayName)
    }

    val oldPkg = previousPackage
    if (targetPackage != null && !oldPkg.isNullOrEmpty() && targetPackage != oldPkg) {
        VoiceConstants.SETTINGS_XML_PATHS.forEach { path ->
            val f = this[path, false]
            if (f.isFile || runCatching { decode(path) }.isSuccess) {
                runCatching {
                    document(path).use { settingsDoc ->
                        rewriteSettingsIntentTargetPackage(settingsDoc, oldPkg, targetPackage)
                    }
                }
            }
        }
    }
    }
}

internal fun renameManifestPackage(
    document: Document,
    targetPackage: String?,
    displayName: String? = null,
) {
    val manifest = document.documentElement
    val sourcePackage = manifest.getAttribute("package").trim()
    if (targetPackage != null && targetPackage != sourcePackage) {
        require(PACKAGE_NAME_REGEX.matches(targetPackage)) {
            "Invalid target package name: '$targetPackage'"
        }
        manifest.setAttribute("package", targetPackage)
        val rewritableAttrs = mapOf(
            "permission" to setOf("name"),
            "uses-permission" to setOf("name"),
            "uses-permission-sdk-23" to setOf("name"),
            "provider" to setOf("authorities", "permission", "readPermission", "writePermission"),
            "receiver" to setOf("permission"),
            "service" to setOf("permission"),
            "activity" to setOf("permission"),
            "activity-alias" to setOf("permission"),
            "data" to setOf("host"),
            "meta-data" to setOf("name", "value"),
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

internal fun rewriteSettingsIntentTargetPackage(
    document: Document,
    sourcePackage: String,
    targetPackage: String,
) {
    document.documentElement?.getElementsByTagName("intent")?.elements()?.forEach { intent ->
        val current = intent.androidAttribute("targetPackage") ?: return@forEach
        if (current == sourcePackage) {
            intent.setAndroidAttribute("targetPackage", targetPackage)
        }
    }
}
