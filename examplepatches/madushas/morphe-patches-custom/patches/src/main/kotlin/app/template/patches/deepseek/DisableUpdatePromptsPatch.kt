package app.template.patches.deepseek

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.DEEPSEEK_COMPATIBILITY
import app.template.patches.shared.conditionalReturnUnit
import app.template.patches.shared.kotlinUnitInstanceField
import app.template.patches.shared.enablePhaseAiStatus
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * hxreborn-inspired "Disable update prompts": the class that owns DeepSeek's
 * `check_update` endpoint has one automatic check method (public final, returning
 * `Object` for its coroutine continuation) at the launch/in-chat seam. Returning
 * Kotlin Unit there skips the automatic check and its dialog while leaving the
 * Settings "Check for updates" action and the Update Required dialog intact.
 */
private val deepSeekUpdateChecker = Fingerprint(
    strings = listOf("check_update"),
)

internal val deepSeekAutomaticUpdateCheck = Fingerprint(
    classFingerprint = deepSeekUpdateChecker,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "J", "L"),
)

@Suppress("unused")
val deepSeekDisableUpdatePromptsPatch = patch(
    name = "Disable update prompts",
    description = "Skips the automatic update check and its dialog at launch and during " +
        "chats; switchable from Morphe settings. Leaves Check for updates in Settings " +
        "and the Update required dialog working.",
    default = true,
) {
    compatibleWith(DEEPSEEK_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus(
            "Lapp/template/extension/phaseai/deepseek/DeepSeekSettingsStatus;",
            "updatePrompts",
        )
        deepSeekAutomaticUpdateCheck.method.conditionalReturnUnit(
            "Lapp/template/extension/phaseai/deepseek/DeepSeekHooks;",
            "updatePromptsDisabled",
            kotlinUnitInstanceField(),
        )
    }
}
