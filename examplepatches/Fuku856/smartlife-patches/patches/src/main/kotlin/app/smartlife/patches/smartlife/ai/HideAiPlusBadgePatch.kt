package app.smartlife.patches.smartlife.ai

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.smartlife.patches.smartlife.misc.fix.signature.spoofSignaturePatch
import app.smartlife.patches.smartlife.shared.Constants.COMPATIBILITY_SMARTLIFE
import app.smartlife.patches.smartlife.shared.localRegisterCount
import app.smartlife.patches.smartlife.shared.logWarning
import app.smartlife.patches.smartlife.shared.matchAllLogged
import app.smartlife.patches.smartlife.shared.settings.PATCH_HIDE_AI_PLUS_BADGE
import app.smartlife.patches.smartlife.shared.settings.appliedPatchesPatch
import app.smartlife.patches.smartlife.shared.settings.markPatchApplied
import app.smartlife.patches.smartlife.shared.signature

private const val EXTENSION_CLASS = "Lapp/smartlife/extension/SmartLifeSettings;"

@Suppress("unused")
val hideAiPlusBadgePatch = bytecodePatch(
    name = "Hide AI Plus badge",
    description = "Hides the AI \"Plus\" badge (the AI subscription trial entry) next to the " +
        "\"+\" button at the top of the home tab, while keeping the AI assistant itself. The " +
        "badge is always hidden while \"Hide AI assistant\" hides the AI assistant. This is a " +
        "runtime toggle in the in-app \"SmartLife Patches\" settings screen. Hidden by default.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SMARTLIFE)

    // Provides the extension and the captured app context.
    dependsOn(spoofSignaturePatch, appliedPatchesPatch)

    execute {
        // The badge's home menu item (home_menu_ai_plus) asks this check for its visibility and
        // nothing else calls it, so answering false hides only the badge.
        var gated = 0
        matchAllLogged(AiPlusBadgeCheckFingerprint, "AI Plus badge check", expectUnique = true)
            .forEach { match ->
                val method = match.method
                if (localRegisterCount(method) < 1) {
                    logWarning("AI Plus badge check ${method.signature}: no free register, not gated")
                    return@forEach
                }
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $EXTENSION_CLASS->hideAiPlusBadge()Z
                        move-result v0
                        if-eqz v0, :show_plus
                        const/4 v0, 0x0
                        return v0
                        :show_plus
                        nop
                    """,
                )
                gated++
            }

        if (gated == 0) {
            throw PatchException(
                "Hide AI Plus badge: the AI Plus badge check was not found, so the badge cannot " +
                    "be hidden on this app version"
            )
        }
        markPatchApplied(PATCH_HIDE_AI_PLUS_BADGE)
    }
}
