/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 */
package app.fyfix.patches.quitzilla.premium

import app.morphe.patcher.Fingerprint

// Reads the local premium flag from SharedPreferences ("localPremiumStatus").
internal object LocalPremiumStatusFingerprint : Fingerprint(
    strings = listOf("localPremiumStatus"),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)
