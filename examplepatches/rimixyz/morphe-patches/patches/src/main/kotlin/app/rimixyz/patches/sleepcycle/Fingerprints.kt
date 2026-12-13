package app.rimixyz.patches.sleepcycle

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val ACCOUNT = "Lp4;"
private const val PREFS = "Lh71;"

/**
 * Premium arbiter (userHasAnyPremium): returns false only when the premium
 * package reads "free" or "none". Lh71;->F() resolves the debug package
 * override first, then the persisted SleepSecurePackage preference.
 * Filters follow bytecode order: F() call, then the two literals.
 */
internal object PremiumArbiterFingerprint : Fingerprint(
    definingClass = ACCOUNT,
    name = "m",
    returnType = "Z",
    parameters = emptyList(),
    isStatic = true,
    filters = listOf(
        methodCall(
            definingClass = PREFS,
            name = "F",
            returnType = "Ljava/lang/String;",
        ),
        string("free"),
        string("none"),
    ),
)

/**
 * Free-user check (isFreeUser): same free/none test, honoring the package
 * override and logging both values. Forced to false so free-user UI stays
 * hidden. Filters follow bytecode order (G() and F() calls, the override
 * log line, then the "none"/"free" literals. The arbiter's fingerprint
 * above cannot match here because this method calls G() first.
 */
internal object FreeUserFingerprint : Fingerprint(
    definingClass = ACCOUNT,
    name = "i",
    returnType = "Z",
    parameters = emptyList(),
    isStatic = true,
    filters = listOf(
        methodCall(
            definingClass = PREFS,
            name = "G",
            returnType = "Ljava/lang/String;",
        ),
        methodCall(
            definingClass = PREFS,
            name = "F",
            returnType = "Ljava/lang/String;",
        ),
        string("premiumPackageOverride: "),
        string("none"),
        string("free"),
    ),
)

/**
 * Rich feature access check over the synced rich access list (entries with
 * an expiry). The override branch and list filtering both end here, so
 * forcing true grants every feature gated by the rich list. Filters
 * follow bytecode order: the G() call precedes the "accessList" literal.
 */
internal object RichAccessFingerprint : Fingerprint(
    definingClass = ACCOUNT,
    name = "l",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    isStatic = false,
    filters = listOf(
        methodCall(
            definingClass = PREFS,
            name = "G",
            returnType = "Ljava/lang/String;",
        ),
        string("accessList"),
    ),
)

/**
 * Set-based feature check: server feature set, receipt-local accesses, or
 * the free-trial package. Forced true grants every feature gated by a set.
 * Filters follow bytecode order: trial-active check, the trial package
 * preference key, then the receipt-local access list.
 */
internal object FeatureSetFingerprint : Fingerprint(
    definingClass = ACCOUNT,
    name = "b",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/HashSet;", "Z"),
    isStatic = true,
    filters = listOf(
        methodCall(
            definingClass = ACCOUNT,
            name = "h",
            returnType = "Z",
        ),
        string("PREFS_FREE_TRIAL_PACKAGE"),
        methodCall(
            definingClass = ACCOUNT,
            name = "d",
            returnType = "Ljava/util/LinkedHashSet;",
        ),
    ),
)
