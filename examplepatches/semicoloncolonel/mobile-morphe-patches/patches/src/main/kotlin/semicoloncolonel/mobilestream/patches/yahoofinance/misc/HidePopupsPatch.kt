package semicoloncolonel.mobilestream.patches.yahoofinance.misc

import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.shared.misc.prependGate
import semicoloncolonel.mobilestream.patches.yahoofinance.shared.FINANCE_FLAGS
import semicoloncolonel.mobilestream.patches.yahoofinance.shared.offFlags

// ─────────────────────────────────────────────────────────────────────────────
// Yahoo Finance 26.22.2 — Hide pop-ups.
//
// Rating requests, announcements, tours, and coach marks are steps that
// register with one arbiter (onboarding/arbiter/c), which shows at most one at
// a time and skips any step that is not registered. Its register method (m(b)
// in 26.23.0, o(b) in 26.24.0, found as the method that takes a step and puts
// it in the arbiter's map) now drops every step except FORCE_UPGRADE, PRIVACY_TRAPS (privacy and
// consent), and ATT (tracking permission). Dropped steps include the
// "Enjoying Yahoo Finance?" drawer, the store review request, the AlphaSpace
// promo banner, the announcement sheets, and the coach marks.
//
// The flags for the launch-feedback prompts, the widget prompt, the beta
// program dialog, the in-app update prompt, and tooltips also read as off
// (FinanceFlags.POPUPS).
// ─────────────────────────────────────────────────────────────────────────────

private const val ARBITER = "Lcom/yahoo/mobile/client/android/finance/onboarding/arbiter/c;"
private const val STEP = "Lcom/yahoo/mobile/client/android/finance/onboarding/arbiter/b;"
private const val STEP_ID = "Lcom/yahoo/mobile/client/android/finance/onboarding/arbiter/CampaignStepId;"

internal object RegisterStepFingerprint : Fingerprint(
    definingClass = ARBITER,
    parameters = listOf(STEP),
    returnType = "V",
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.opcode == Opcode.INVOKE_INTERFACE &&
                ((it as ReferenceInstruction).reference as MethodReference).let { reference ->
                    reference.definingClass == "Ljava/util/Map;" && reference.name == "put"
                }
        } == true
    },
)

// Part of hidePromptsAndPopupsPatch: runs only when its "popUps" option is on.
internal val hidePopupsPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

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
