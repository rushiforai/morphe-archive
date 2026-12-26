package app.roundsalmon4.patches.seriesguide

import app.morphe.patcher.Fingerprint

// Access flags differ across versions: public final virtual through 2026.5.3,
// public static from 2026.6.0. Match on class, name, return type and parameters.
object HasAccessToPaidFeaturesFingerprint : Fingerprint(
    definingClass = "Lcom/battlelancer/seriesguide/billing/BillingTools;",
    name = "hasAccessToPaidFeatures",
    returnType = "Z",
    parameters = emptyList<CharSequence>(),
)
