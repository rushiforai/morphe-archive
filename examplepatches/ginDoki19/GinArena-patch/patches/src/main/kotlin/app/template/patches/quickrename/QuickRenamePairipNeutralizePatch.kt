package app.template.patches.quickrename

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Quick Rename 7.3 (73) — Pairip license-check neuter.
 *
 * This app carries the Pairip LICENSE-CHECK tier only (issue #68, reporter-
 * confirmed: "The app works by disabling the Pairip license check"):
 * NO SignatureCheck, NO VMRunner, NO StartupLauncher, NO VM blobs and NO
 * libpairipcore.so. The sole Java trigger is
 * `com.pairip.application.Application.attachBaseContext` (the manifest has
 * no LicenseContentProvider), so a re-signed build dies on launch with the
 * Play paywall/license failure.
 *
 * Guard set = the full audited Lightroom 12.0.11 surface (v6) minus the
 * integrity/VM entries that do not exist here — 30 return-void heads + the
 * LicenseActivity.onStart super/finish chassis:
 *
 *   attachBaseContext:  checkLicense(Context)                    -> return-void
 *   client surface:     initializeLicenseCheck                   -> return-void
 *                       checkLicenseInternal / processResponse   -> return-void
 *                       bindToLicensingService (x1 init)         -> return-void
 *                       initiateFreshLicensingServiceConnection  -> return-void
 *                       reportSuccessfulLicenseCheck             -> return-void
 *                       scheduleRepeatedLicenseCheck             -> return-void
 *                       scheduleAppShutdown (30 s exit)          -> return-void
 *                       stopTrial / handleTrialEnd / handleError -> return-void
 *                       lambda$…$0 (the two startActivity doors) -> return-void
 *                       LicenseClient$2.verifyLicense (AIDL)     -> return-void
 *                       LicenseClient$1.run (System.exit)        -> return-void
 *   response helper:    validateResponse                         -> return-void
 *   trial client:       TrialClient.stopTrial                    -> return-void
 *   verdict activity:   onStart = super + finish (nothing renders)
 *                       showPaywallAndCloseApp / send-lambda     -> return-void
 *                       showErrorDialog / both dialog lambdas    -> return-void
 *                       logAndShowErrorDialog (both overloads)   -> return-void
 *                       closeApp / exitApp / closeAllTasks       -> return-void
 *
 * Every head is prepended once and verified (idempotent re-patch). No
 * manifest edits, no native additions; the app boots stock.
 */
@Suppress("unused")
val quickRenamePairipNeutralizePatch = bytecodePatch(
    name = "Neutralize Quick Rename Pairip license check",
    description = "No-ops the Pairip Play licence check and kills every exit path " +
        "(paywall/error doors, System.exit action, 30-scheduled shutdown) so the " +
        "re-signed build boots and runs. Mirrors the audited community PairIP bypass.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_QUICKRENAME)

    execute {
        for ((fingerprint, label) in VOID_STUBS) {
            val method = fingerprint.methodOrNull ?: throw PatchException(
                "$label not found — Pairip SDK layout drifted; refusing to patch a " +
                    "half-understood surface"
            )
            stubReturnVoid(method, label)
        }

        // LicenseActivity.onStart — launcher-agnostic verdict chassis (12.0.11-style
        // anatomy verified identical in 7.3): super.onStart(), then finish().
        val onStart = PairipLicenseActivityOnStart.methodOrNull ?: throw PatchException(
            "LicenseActivity.onStart not found — Pairip SDK layout drifted"
        )
        val onStartInsns = onStart.implementation?.instructions?.toList()
            ?: throw PatchException("LicenseActivity.onStart has no code")

        val alreadyNeutralized = onStartInsns.size >= 3 &&
            onStartInsns[0].isInvokeInto("$LICENSE_ACTIVITY_SUPER;->onStart()V") &&
            onStartInsns[1].isInvokeInto("$LICENSE_ACTIVITY_SUPER;->finish()V")

        if (!alreadyNeutralized) {
            onStart.addInstructions(
                0,
                """
                invoke-super {p0}, Landroid/app/Activity;->onStart()V
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
                """.trimIndent(),
            )

            val after = onStart.implementation?.instructions?.toList()
                ?: throw PatchException("LicenseActivity.onStart lost its implementation after writing")
            if (after.size < 3 ||
                !after[0].isInvokeInto("$LICENSE_ACTIVITY_SUPER;->onStart()V") ||
                after[2].opcode != Opcode.RETURN_VOID
            ) {
                throw PatchException("LicenseActivity.onStart post-write verification failed")
            }
        }
    }
}

private const val LICENSE_ACTIVITY_SUPER = "Landroid/app/Activity"

/** The return-void guard set, in patch order. */
private val VOID_STUBS = listOf(
    PairipCheckLicense to "LicenseClient->checkLicense (attachBaseContext trigger)",
    PairipInitializeLicenseCheck to "LicenseClient->initializeLicenseCheck",
    PairipExitAction to "LicenseClient\$1->run (System.exit)",
    PairipScheduleAppShutdown to "LicenseClient->scheduleAppShutdown (30 s exit)",
    PairipLicenseActivityExitApp to "LicenseActivity->exitApp",
    PairipLicenseActivityCloseAllTasks to "LicenseActivity->closeAllTasks",
    PairipStartPaywallActivity to "LicenseClient->startPaywallActivity (Play verdict door)",
    PairipStartErrorDialogActivity to "LicenseClient->startErrorDialogActivity",
    PairipCheckLicenseInternal to "LicenseClient->checkLicenseInternal",
    PairipProcessResponse to "LicenseClient->processResponse",
    PairipBindToLicensingService to "LicenseClient->bindToLicensingService",
    PairipInitiateFreshConnection to "LicenseClient->initiateFreshLicensingServiceConnection",
    PairipReportSuccessfulLicenseCheck to "LicenseClient->reportSuccessfulLicenseCheck",
    PairipScheduleRepeatedLicenseCheck to "LicenseClient->scheduleRepeatedLicenseCheck (delayed re-check)",
    PairipStopTrial to "LicenseClient->stopTrial",
    PairipHandleTrialEnd to "LicenseClient->handleTrialEnd (JNI-reachable state poker)",
    PairipHandleError to "LicenseClient->handleError (dialog trigger)",
    PairipPaywallLambda to "LicenseClient->lambda\$startPaywallActivity\$0 (actual startActivity)",
    PairipErrorDialogLambda to "LicenseClient->lambda\$startErrorDialogActivity\$0",
    PairipVerifyLicenseListener to "LicenseClient\$2->verifyLicense (AIDL response entry)",
    PairipTrialClientStopTrial to "TrialClient->stopTrial",
    PairipValidateResponse to "LicenseResponseHelper->validateResponse",
    PairipShowPaywallAndCloseApp to "LicenseActivity->showPaywallAndCloseApp",
    PairipPaywallSendLambda to "LicenseActivity->lambda\$showPaywallAndCloseApp\$0 (PendingIntent.send)",
    PairipShowErrorDialog to "LicenseActivity->showErrorDialog",
    PairipErrorDialogBuilderLambda to "LicenseActivity->lambda\$showErrorDialog\$0",
    PairipErrorDialogButtonLambda to "LicenseActivity->lambda\$showErrorDialog\$1 (Play-listing button)",
    PairipLogAndShowErrorDialogMsg to "LicenseActivity->logAndShowErrorDialog(String)",
    PairipLogAndShowErrorDialogEx to "LicenseActivity->logAndShowErrorDialog(String,Exception)",
    PairipLicenseActivityCloseApp to "LicenseActivity->closeApp",
)

/** Prepend `return-void` once (re-patch guard) and verify the write. */
private fun stubReturnVoid(method: MutableMethod, label: String) {
    val insns = method.implementation?.instructions?.toList()
        ?: throw PatchException("$label has no code")
    if (insns.firstOrNull()?.opcode == Opcode.RETURN_VOID) return
    method.addInstructions(0, "return-void")
    val after = method.implementation?.instructions?.toList()
        ?: throw PatchException("$label lost its implementation after writing")
    if (after.firstOrNull()?.opcode != Opcode.RETURN_VOID) {
        throw PatchException("$label post-write verification failed")
    }
}

private fun Instruction.isInvokeInto(target: String): Boolean {
    if (this !is ReferenceInstruction) return false
    val ref = reference as? MethodReference ?: return false
    return ref.toString() == target
}
