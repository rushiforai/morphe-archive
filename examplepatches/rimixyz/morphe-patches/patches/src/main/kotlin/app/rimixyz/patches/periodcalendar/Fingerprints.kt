package app.rimixyz.patches.periodcalendar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val PREFS_HELPER = "Lgw7;"

/**
 * Premium subscription arbiter: returns true when either subscription flag is
 * set in the "Global" SharedPreferences. Filters follow bytecode order
 * (yearly flag checked before the monthly flag).
 */
internal object PremiumArbiterFingerprint : Fingerprint(
    definingClass = PREFS_HELPER,
    name = "A",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    isStatic = true,
    filters = listOf(
        string("subs_yearly"),
        string("subs_monthly"),
    ),
)

/**
 * Remove-ads arbiter for the paid one-time `remove_ads` upgrade: returns the
 * "remove_ads" preference from the "Global" SharedPreferences, backed by an
 * in-memory cache. The preferences lookup call precedes the preference key
 * literal. The void setters for the same key differ by name and return type.
 */
internal object RemoveAdsFingerprint : Fingerprint(
    definingClass = PREFS_HELPER,
    name = "z",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    isStatic = true,
    filters = listOf(
        methodCall(
            definingClass = PREFS_HELPER,
            name = "l",
            returnType = "Landroid/content/SharedPreferences;",
        ),
        string("remove_ads"),
    ),
)
