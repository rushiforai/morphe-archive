package app.dieroboter.patches.filemanager

import app.morphe.patcher.patch.bytecodePatch
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_FILE_MANAGER

private const val LICENSE_MANAGER = "Lax/i7/d;"
private const val LICENSE_FACADE = "Lax/w7/h;"

private const val STRING = "Ljava/lang/String;"

/**
 * Unlock premium (File Manager 3.8.7).
 *
 * Premium is the developer's own license system: Play Billing purchases are
 * stored as license tokens, and the license manager (ax/i7/d, a singleton)
 * answers every entitlement question through five boolean verdict methods,
 * each taking a product category string: M (a valid license exists), O
 * (the license is the premium product - its log line reads "has premium:"),
 * P, R and s (license-kind and license-state checks). Every consumer in
 * the app reaches these through the static facade ax/w7/h: its g/i/k/b
 * delegate to M/P/R/s, while j (the premium verdict used by the main
 * UI) additionally ANDs a gate check (the facade's h()) with O.
 *
 * The patch makes the five manager verdicts answer true via [trueMethod],
 * and also forces the facade's j() to true so the premium answer does not
 * depend on its gate h(). All six are pure queries: the singleton,
 * its initialization and the entire billing/purchase flow are untouched,
 * nothing is bought or restored, and no value any caller dereferences is
 * removed - callers simply get "yes" from the app's own checks. With a
 * valid premium license reported, the app stops serving ads by its own
 * design and unlocks the premium features.
 *
 * 6 methods in total, all boolean; every target is asserted to match
 * exactly one method.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Reports a valid Premium Basic license to the app: the license manager's " +
        "verdict methods are made to answer yes, so premium features unlock and ads stop " +
        "(the app serves no ads to licensed users). The billing code itself is untouched - " +
        "nothing is purchased.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FILE_MANAGER)

    execute {
        trueMethod(LICENSE_MANAGER, "M", STRING)
        trueMethod(LICENSE_MANAGER, "O", STRING)
        trueMethod(LICENSE_MANAGER, "P", STRING)
        trueMethod(LICENSE_MANAGER, "R", STRING)
        trueMethod(LICENSE_MANAGER, "s", STRING)
        trueMethod(LICENSE_FACADE, "j")
    }
}
