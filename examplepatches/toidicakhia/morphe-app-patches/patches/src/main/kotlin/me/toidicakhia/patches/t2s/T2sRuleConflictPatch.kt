package me.toidicakhia.patches.t2s

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.T2S_COMPATIBILITY

private const val T2S_RULE_ENGINE = "Lme/toidicakhia/extension/t2s/T2sRuleEngine;"
private const val T2S_RULE_CONFLICT_UI = "Lme/toidicakhia/extension/t2s/T2sRuleConflictUi;"

/**
 * Replaces the stock custom-rule dispatch loop with the single-pass
 * conflict-free engine in T2sRuleEngine.
 */
private fun patchRuleDispatch() {
    val method = T2sRuleContainerDispatchFingerprint.matchSingle().method
    val implementation = method.implementation
        ?: throw PatchException("Ll/sx5;->l has no implementation.")
    val count = implementation.instructions.count()
    if (count == 0) {
        throw PatchException("Ll/sx5;->l has an empty implementation.")
    }
    repeat(count) { method.removeInstruction(0) }
    method.addInstructions(
        0,
        """
            invoke-static {p0, p1}, $T2S_RULE_ENGINE->applyContainer(Ljava/lang/Object;Ljava/lang/Object;)V
            return-void
        """.trimIndent(),
    )
}

/**
 * Surfaces conflict detection and rule preview in the T2S rule screens:
 * - TextProcessSettingsActivity.onCreate captures the context;
 * - the Speaking text process list lambda (rw5.M) reports conflicts among the
 *   enabled custom rules with a toast;
 * - the rule edit Test action (TextProcessEditVMImpl.J1) writes a preview of
 *   the saved rules plus the rule being edited into the test output area.
 */
private fun patchConflictUi() {
    val createMethod = T2sTextProcessSettingsCreateFingerprint.matchSingle().method
    createMethod.addInstructions(
        1,
        "invoke-static {p0}, $T2S_RULE_CONFLICT_UI->onActivityCreate(Landroid/app/Activity;)V",
    )

    val listMethod = T2sRuleListFingerprint.matchSingle().method
    listMethod.addInstructions(
        0,
        "invoke-static {p0}, $T2S_RULE_CONFLICT_UI->reportUiConflicts(Ljava/lang/Object;)V",
    )

    val testMethod = T2sRuleEditTestFingerprint.matchSingle().method
    testMethod.addInstructions(
        0,
        "invoke-static {p0, p1}, $T2S_RULE_CONFLICT_UI->previewInEdit(Ljava/lang/Object;Ljava/lang/String;)V",
    )
}

@Suppress("unused")
val t2sFixRuleConflictsPatch = patch(
    name = "Fix text rule conflicts",
    description = "Applies overlapping custom text rules in a single independent pass: the most specific match wins " +
        "(longer match first, literal rules before regex rules on equal spans, earlier rule breaks remaining ties), " +
        "replacements are not re-scanned, duplicate rules run once. Reports conflicting rules and previews the result " +
        "in the rule edit test area.",
    default = true,
) {
    compatibleWith(T2S_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        patchRuleDispatch()
        patchConflictUi()
    }
}
