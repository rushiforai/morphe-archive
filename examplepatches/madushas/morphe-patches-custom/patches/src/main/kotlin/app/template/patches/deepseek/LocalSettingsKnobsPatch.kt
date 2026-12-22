package app.template.patches.deepseek

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.DEEPSEEK_COMPATIBILITY
import app.template.patches.shared.returnEarly

internal const val DEEPSEEK_SETTINGS_STATUS =
    "Lapp/template/extension/phaseai/deepseek/DeepSeekSettingsStatus;"

/** Marks the installed knob patch in the extension registry, failing closed if it moved. */
internal fun enableDeepSeekStatus(name: String) {
    val status = mutableClassDefBy(DEEPSEEK_SETTINGS_STATUS)
    val method = status.methods.singleOrNull {
        it.name == name && it.returnType == "Z" && it.parameterTypes.isEmpty()
    } ?: throw PatchException("Missing DeepSeek settings status: $name")
    method.returnEarly(true)
}

/**
 * Applies Morphe's local settings layer to DeepSeek at app start.
 *
 * DeepSeek reads every client-side knob through `Lm03;` (the "main" remote-settings
 * scope): each getter checks `kv_settings_<name>` in the default MMKV store FIRST,
 * before any cache and before the server-pushed value, so a local MMKV write
 * unconditionally wins and is not cached — the values take effect immediately and
 * survive remote-settings refreshes. The extension writes those keys from the
 * Morphe settings screen and re-applies them here on every app start, so no smali
 * edit of the settings class is needed.
 *
 * Scope and honesty: these knobs are client-side only. Raising the upload size or
 * file count changes the local file-picker and upload validation; DeepSeek's chat
 * server still enforces its own limits (an oversize upload gets a server error,
 * not extra allowance).
 */
@Suppress("unused")
val deepSeekLocalSettingsKnobsPatch = patch(
    name = "Local settings knobs",
    description = "Lets Morphe settings adjust DeepSeek's client-side knobs: upload size " +
        "and file-count limits, `$...$` markdown handling, plain-text copy, in-app " +
        "web-content reporting, server alert/banner suppression, and files-with-search. " +
        "Client-side validation only — DeepSeek's servers still enforce their own limits.",
    default = true,
) {
    compatibleWith(DEEPSEEK_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Publish the "installed" flag that makes the knobs visible in Morphe settings.
        enableDeepSeekStatus("knobs")
        deepSeekApplicationOnCreate.method.addInstructions(
            0,
            """
            invoke-static/range {p0 .. p0}, Lapp/template/extension/phaseai/deepseek/DeepSeekHooks;->applyLocalSettings(Landroid/content/Context;)V
            """.trimIndent(),
        )
    }
}