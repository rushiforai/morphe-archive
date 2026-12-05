package app.hagiahaya.patches.jakdojade.premium

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_JAKDOJADE
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks the premium features, such as hiding ads, offline timetables and " +
        "departure notifications, without a subscription. Also turns on the hidden test premium " +
        "developer flag so the account screen and billing report premium as active.",
    default = true
) {
    compatibleWith(COMPATIBILITY_JAKDOJADE)

    execute {
        listOf(PremiumActiveFingerprint, ForcedTestPremiumFingerprint).forEach { fingerprint ->
            fingerprint.method.returnEarly(true)
        }
    }
}
