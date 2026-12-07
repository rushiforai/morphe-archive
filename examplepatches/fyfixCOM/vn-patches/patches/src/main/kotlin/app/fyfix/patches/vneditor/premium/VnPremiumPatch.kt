package app.fyfix.patches.vneditor.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.vneditor.shared.Constants.COMPATIBILITY_VN

/**
 * Spoofs the VN Pro entitlement everywhere it is checked client-side.
 *
 * Everything gated behind the VN Pro entitlement is client-side checked
 * through the gates hooked below: premium filters, effects, transitions,
 * templates, fonts, stickers and graphics, custom LUT (`.cube`) import,
 * chroma key and mask tools, project folders, the 100-project cap, the
 * one-share-per-day limit and export presets.
 *
 * The Pro tab and upgrade prompts are handled by [hideProUiPatch] so they
 * can be hidden without unlocking anything.
 *
 * Cloud-side features (AI credits, VN Cloud sync, account-bound purchases)
 * stay locked because they are verified server-side.
 *
 * Every gate that can be found is patched and the patch only fails when no
 * gate matches at all, so app updates that rename one gate do not break the
 * others (see issue #2: the PremiumServiceImpl facade was renamed in 2.26.2
 * while the FORCE_PRO gate kept working).
 */
@Suppress("unused")
val vnPremiumPatch = bytecodePatch(
    name = "Unlock VN Premium",
    description = "Spoofs the VN Pro entitlement check. Unlocks premium filters, effects, " +
        "transitions, templates, fonts and stickers, custom LUT import, chroma key and masks, " +
        "project folders, removes the project and sharing limits, and unlocks export presets. " +
        "Server-side features (AI credits, cloud sync) stay locked.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VN)

    execute {
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """

        var gatesPatched = 0

        // Core entitlement gate (PremiumManage.isPro, the FORCE_PRO reader).
        val coreGatePatched = PremiumManageIsProFingerprint.matchOrNull()?.let {
            it.method.addInstructions(0, returnTrue)
            true
        } == true
        if (coreGatePatched) gatesPatched++

        // Facades that re-expose the entitlement to call sites. Found by
        // their call into PremiumManage instead of by method name, because
        // the name changed across releases. Patch every facade that is
        // present; if two strategies match the same method the extra return
        // is dead code and harmless.
        val facades = buildList {
            if (coreGatePatched) {
                // Structural match through the core gate. Only valid once
                // the core gate has matched, so the lambda can resolve.
                add(PremiumServiceIsProFingerprint)
            }
            add(PremiumServiceIsProByNameFingerprint)
            add(PremiumServiceLegacyNameFingerprint)
            add(IsPremiumFingerprint)
        }

        facades.forEach { fingerprint ->
            fingerprint.matchOrNull()?.let {
                it.method.addInstructions(0, returnTrue)
                gatesPatched++
            }
        }

        // Only fail when no gate at all could be found: the app moved the
        // entitlement check and these patches need an update.
        if (gatesPatched == 0) throw PremiumManageIsProFingerprint.patchException()
    }
}
