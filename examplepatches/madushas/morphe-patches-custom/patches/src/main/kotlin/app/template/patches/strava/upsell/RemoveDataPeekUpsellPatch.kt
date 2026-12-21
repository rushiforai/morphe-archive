package app.template.patches.strava.upsell


import app.template.patches.shared.patchLog
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.strava.shared.*

/**
 * Public entry point for Strava's upsell and promo removal.
 *
 * The implementation is intentionally split into focused modules:
 * - server-driven modular UI
 * - subscription sheets/screens
 * - celebrations
 * - Settings subscriptions section
 * - module logging guard
 * - SuperUser console
 * - performance predictions
 *
 * Keeping one public patch preserves the existing Manager surface while making
 * each bytecode target independently auditable.
 */
@Suppress("unused")
val removeDataPeekUpsellPatch = bytecodePatch(
    name = "Remove upsells & promos",
    description = "Hides subscription banners, upgrade pop-ups, promo cards and feed " +
        "clutter. Covers Strava's server-driven modular promos (matched by shape so " +
        "new server types stay covered), the subscription bottom-sheet upsells and the " +
        "dedicated upsell screens (Year in Sport 2026, Best Efforts Data Peek, Device " +
        "Connect). Runtime toggles in Morphe Settings; the Settings Subscriptions " +
        "section is stripped.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STRAVA)

    execute {
        applyStravaModularUpsellGates()
        applyStravaUpsellSheetGate()
        applyStravaUpsellScreenGates()
        applyStravaCelebrationGates()
        applyStravaSettingsSubscriptionsGate()
        applyStravaSuperUserUnlock()
        applyStravaModuleLoggingGuard()
        applyStravaPredictionsGates()

        patchLog("Morphe settings: module gates wired, Settings Subscriptions section disabled")
    }
}
