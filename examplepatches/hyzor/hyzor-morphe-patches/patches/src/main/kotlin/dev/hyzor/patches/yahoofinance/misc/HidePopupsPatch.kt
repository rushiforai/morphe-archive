/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0.
 */

package dev.hyzor.patches.yahoofinance.misc

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.yahoofinance.shared.Constants.FINANCE_FLAGS
import dev.hyzor.patches.yahoofinance.shared.Constants.STEP
import dev.hyzor.patches.yahoofinance.shared.Constants.STEP_ID
import dev.hyzor.patches.yahoofinance.shared.isOptionOn
import dev.hyzor.patches.yahoofinance.shared.offFlags
import dev.hyzor.patches.yahoofinance.shared.prependGate
import dev.hyzor.patches.yahoofinance.shared.yahoofinanceExtensionPatch

// Yahoo Finance 26.25.1 — Hide pop-ups.
//
// Rating requests, announcements, tours, and coach marks are steps that register with one
// arbiter (onboarding/arbiter/c), which shows at most one at a time and skips any step that is
// not registered. Its register method now drops every step except FORCE_UPGRADE,
// PRIVACY_TRAPS (privacy and consent), and ATT (tracking permission). Dropped steps include
// the "Enjoying Yahoo Finance?" drawer, the store review request, the AlphaSpace promo
// banner, the announcement sheets, and the coach marks.
//
// The flags for the launch-feedback prompts, the widget prompt, the beta program dialog, the
// in-app update prompt, and tooltips also read as off (FinanceFlags.POPUPS).

// Part of hidePromptsAndPopupsPatch: runs only when its "popUps" option is on.
internal val hidePopupsPatch: Patch = patch {
    dependsOn(yahoofinanceExtensionPatch)

    execute {
        if (!isOptionOn(hidePromptsAndPopupsPatch, "popUps")) return@execute
        RegisterStepFingerprint.method.prependGate(
            """
                iget-object v0, p1, $STEP->a:$STEP_ID
                invoke-static { v0 }, $FINANCE_FLAGS->keepStep(Ljava/lang/Object;)Z
                move-result v0
                if-nez v0, :msp_orig
                return-void
            """,
        )
        offFlags("popupOff")
    }
}
