/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5927
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.shared.misc.assistant

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.ResourceGroup
import app.morphe.util.Utils.printWarn
import app.morphe.util.asSequence
import app.morphe.util.copyResources
import app.morphe.util.copyXmlNode
import app.morphe.util.findMethodOrThrow
import app.morphe.util.inputStreamFromBundledResourceOrThrow
import app.morphe.util.updatePatchStatus
import org.w3c.dom.Element

internal const val SETTINGS_ASSISTANT_TITLE = "Settings assistant"
internal const val SETTINGS_ASSISTANT_DESCRIPTION =
    "Adds optional on-device AI to settings search using Gemini Nano or a downloadable model."

private const val AI_SEARCH_TYPE_KEY = "morphe_settings_ai_search_type"
private const val AI_SEARCH_PREFERENCE = "app.morphe.extension.assistant.AiSearchTypePreference"
private const val AI_SEARCH_ICON = "morphe_settings_ai_search_type_icon"
private const val AICORE_PACKAGE = "com.google.android.aicore"

private const val SEARCH_PACKAGE = "Lapp/morphe/extension/shared/settings/search"
private const val ASSISTANT_BRIDGE = "$SEARCH_PACKAGE/SettingsAssistantBridge;"
private const val ASSISTANT = "Lapp/morphe/extension/assistant/SettingsAssistant;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val SEARCH_CONTROLLER = "$SEARCH_PACKAGE/BaseSearchViewController;"

internal val settingsAssistantExtension = bytecodePatch(description = "Optional Settings assistant extension") {
    extendWith("extensions/assistant.mpe")

    val loader = object {}.javaClass.classLoader
    val continuations = generateSequence(2) { it + 1 }
        .map { "extensions/assistant$it.mpe" }
        .takeWhile { loader.getResource(it) != null }
        .map { resource ->
            bytecodePatch(description = "Settings assistant extension: $resource") {
                extendWith(resource)
            }
        }
        .toList()

    dependsOn(*continuations.toTypedArray())
}

internal fun BytecodePatchContext.supportsSettingsAssistant(compatibility: Compatibility): Boolean {
    val version = packageMetadata.versionName
    if (packageMetadata.packageName == compatibility.packageName &&
        compatibility.targets.orEmpty().any { it.version == version }
    ) return true

    printWarn("Settings assistant: ${compatibility.name} $version is not supported; keeping ordinary search.")
    return false
}

internal fun BytecodePatchContext.installSettingsAssistantHook(patchStatusClass: String) {
    findMethodOrThrow(ASSISTANT_BRIDGE) {
        name == "attach" && parameterTypes == listOf(ACTIVITY, SEARCH_CONTROLLER) && returnType == "V"
    }.addInstruction(
        0,
        "invoke-static/range { p0 .. p1 }, $ASSISTANT->attach($ACTIVITY$SEARCH_CONTROLLER)V",
    )
    updatePatchStatus(patchStatusClass, "SettingsAssistant")
}

internal fun Element.addSettingsAssistantPreference() {
    appendChild(ownerDocument.createElement(AI_SEARCH_PREFERENCE).apply {
        setAttribute("android:key", AI_SEARCH_TYPE_KEY)
        setAttribute("android:title", "@string/${AI_SEARCH_TYPE_KEY}_title")
        setAttribute("android:summary", "@string/${AI_SEARCH_TYPE_KEY}_summary")
        setAttribute("android:icon", "@drawable/$AI_SEARCH_ICON")
        setAttribute("android:persistent", "false")
    })
}

internal fun ResourcePatchContext.installSettingsAssistantResources(app: String) {
    copyXmlNode("shared/assistant", "values/strings.xml", "resources")
    copyXmlNode("$app/assistant", "values/strings.xml", "resources")
    copyResources("shared/assistant", ResourceGroup("drawable", "$AI_SEARCH_ICON.xml"))

    val license = "rvx-assistant-apache-2.0.txt"
    val asset = get("assets/$license")
    asset.parentFile.mkdirs()
    inputStreamFromBundledResourceOrThrow("assistant", license).use { source ->
        asset.outputStream().use { source.copyTo(it) }
    }

    document("AndroidManifest.xml").use { manifest ->
        val root = manifest.documentElement
        for (permission in listOf(
            "com.google.android.apps.aicore.service.BIND_SERVICE",
            "android.permission.ACCESS_NETWORK_STATE",
        )) {
            if (root.getElementsByTagName("uses-permission").asSequence().filterIsInstance<Element>()
                    .none { it.getAttribute("android:name") == permission }
            ) {
                root.appendChild(manifest.createElement("uses-permission").apply {
                    setAttribute("android:name", permission)
                })
            }
        }

        val queries = root.getElementsByTagName("queries").item(0) as? Element
            ?: manifest.createElement("queries").also(root::appendChild)
        if (queries.getElementsByTagName("package").asSequence().filterIsInstance<Element>()
                .none { it.getAttribute("android:name") == AICORE_PACKAGE }
        ) {
            queries.appendChild(manifest.createElement("package").apply {
                setAttribute("android:name", AICORE_PACKAGE)
            })
        }
    }
}
