package semicoloncolonel.mobilestream.patches.nytcooking.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.nytcooking.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking.
//
// Third-party SDKs in NYT Cooking 2.144.0: AppsFlyer, Datadog, Iterate (in-app
// surveys), and Firebase Analytics. The shared layers cover them (see
// BlockTrackers.kt).
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block NYT Cooking analytics & tracking",
    description = "Stops the app's analytics, ad measurement, and marketing services.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute { blockTrackers() }
}
