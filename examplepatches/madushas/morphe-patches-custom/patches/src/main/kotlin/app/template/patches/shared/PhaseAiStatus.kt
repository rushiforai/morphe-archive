package app.template.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy

/**
 * Marks one selected feature in the extension's per-app Phase AI patch registry.
 * The public boolean getter on the status class is rewritten to return true, so
 * hooks and the settings UI can distinguish "patch not selected" from "switch off".
 * Fails closed if the status method moved.
 */
internal fun enablePhaseAiStatus(statusClass: String, name: String) {
    val status = mutableClassDefBy(statusClass)
    val method = status.methods.singleOrNull {
        it.name == name && it.returnType == "Z" && it.parameterTypes.isEmpty()
    } ?: throw PatchException("Missing Phase AI settings status: $statusClass->$name()Z")
    method.returnEarly(true)
}
