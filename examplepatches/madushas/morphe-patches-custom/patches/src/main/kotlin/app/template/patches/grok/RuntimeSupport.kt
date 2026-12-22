package app.template.patches.grok

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.returnEarly

internal const val GROK_SETTINGS_STATUS = "Lapp/template/extension/phaseai/grok/GrokSettingsStatus;"

internal fun MutableMethod.markStatusTrue() = returnEarly(true)

/** Marks one selected feature in the extension registry, failing closed if it moved. */
internal fun enableGrokStatus(name: String) {
    val status = mutableClassDefBy(GROK_SETTINGS_STATUS)
    val method = status.methods.singleOrNull {
        it.name == name && it.returnType == "Z" && it.parameterTypes.isEmpty()
    } ?: throw app.morphe.patcher.patch.PatchException("Missing Grok settings status: $name")
    method.markStatusTrue()
}
