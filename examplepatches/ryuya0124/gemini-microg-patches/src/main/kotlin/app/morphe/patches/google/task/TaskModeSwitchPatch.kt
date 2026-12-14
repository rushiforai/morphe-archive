package app.morphe.patches.google.task

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import app.morphe.patches.google.ui.enableGeminiFlag

val taskModeSwitchPatch = bytecodePatch(
    name = "Show Chat / Task switch",
    description = "Lets Gemini render the native Chat / Task switch when Task mode is available for the account.",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox", hook = HookId.GEMINI_TASK_SWITCH))
    execute {
        val spec = VersionHookRegistry.target(HookId.GEMINI_TASK_SWITCH, packageMetadata)
        val owner = mutableClassDefBy(classDefBy(requireNotNull(spec.className)))
        // The renderer, suggestions, settings and model picker share this provider.
        val method = owner.methods.single { spec.matches(it) }
        enableGeminiFlag(method, spec.anchorStrings.single(), spec.int("namespace"))
        VersionHookRegistry.logHook(HookId.GEMINI_TASK_SWITCH, "ui", "native Task mode initialized")
    }
}
