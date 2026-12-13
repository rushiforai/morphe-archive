package app.template.patches.lumenate

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Lumenate 7.4.0 (com.lumenate.lumenateaa, versionCode 415) entitlement fingerprints.
 *
 * Central gate (from decompiled sources):
 * - SubscriptionManager companion `H0$a.a(CustomerInfo, SharedPreferences)`
 *   checks RevenueCat entitlement `"unlocked"` and returns `ProcessedCustomerInfo` (`o0`)
 * - `Lumenate$a.g(boolean, Boolean)` writes the app-wide `Lumenate.t` premium flag
 * - `ProcessedCustomerInfo.b()` exposes `subscribed`
 * - `Lumenate.u()` seeds LiveData with `Boolean.FALSE` (`androidx.lifecycle.J` in this build)
 *
 * Class names `H0` / `o0` are R8-obfuscated for this build only — fingerprints are
 * version-pinned via unique string literals so mismatches fail loudly.
 */
object IsSubscriberFingerprint : Fingerprint(
    definingClass = "Lcom/lumenate/lumenate/subscription/H0\$a;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/lumenate/lumenate/subscription/o0;",
    parameters = listOf(
        "Lcom/revenuecat/purchases/CustomerInfo;",
        "Landroid/content/SharedPreferences;",
    ),
    // Use `strings` (unordered). `filters`/`string()` match sequentially in bytecode
    // order; Status appears before Boolean in H0$a.a so ordered filters failed.
    strings = listOf(
        "unlocked",
        "errorRetrievalBoolean",
        "errorRetrievalStatus",
        "isSubscriber? customer info: ",
    ),
)

object SetFullAppAccessFingerprint : Fingerprint(
    definingClass = "Lcom/lumenate/lumenate/Lumenate\$a;",
    name = "g",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z", "Ljava/lang/Boolean;"),
)

object ProcessedCustomerInfoSubscribedFingerprint : Fingerprint(
    // R8 name `o0` is build-specific; full class path + empty-arg `b()Z` is unique in 7.4.0.
    definingClass = "Lcom/lumenate/lumenate/subscription/o0;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
)

/**
 * Lazy LiveData factory for the premium flag (`Lumenate.u()` → `new J(Boolean.FALSE)`).
 * Forcing TRUE avoids a free-tier flash before SubscriptionManager callbacks run.
 */
object PremiumLiveDataInitFingerprint : Fingerprint(
    definingClass = "Lcom/lumenate/lumenate/Lumenate;",
    name = "u",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Landroidx/lifecycle/J;",
    parameters = listOf(),
)

/**
 * Application onCreate — force `Lumenate.t = true` before any Activity snapshots it
 * (Guide Begin lock, landing favourite overlays).
 */
object LumenateOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/lumenate/lumenate/Lumenate;",
    name = "onCreate",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(),
)

/**
 * Guide Begin click: `OpenAIWelcomeActivity.a0(premium, activity, view)`.
 * When premium is false → Paywall ("Deepen Your Journey" lives on the paywall path).
 */
object GuideBeginClickFingerprint : Fingerprint(
    definingClass = "Lcom/lumenate/lumenate/chatgpt/OpenAIWelcomeActivity;",
    name = "a0",
    // Kotlin synthetic: PRIVATE in DEX (jadx shows "Access modifiers changed from: private")
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z", "Lcom/lumenate/lumenate/chatgpt/OpenAIWelcomeActivity;", "Landroid/view/View;"),
)

/**
 * Session landing free-tier favourite/download wiring (`H1`). Redirect to premium
 * wiring (`K1`) so favourites work even if a screen still took the free branch.
 */
object SessionLandingLockFavoritesFingerprint : Fingerprint(
    definingClass = "Lcom/lumenate/lumenate/landing/LandingActivity;",
    name = "H1",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
)

/**
 * Free-tier favourite/download click shows the "unlock to download" snackbar
 * and opens the paywall. Skipping it covers a click that still took the free path.
 */
object UnlockDownloadSnackbarFingerprint : Fingerprint(
    definingClass = "Lcom/lumenate/lumenate/landing/LandingActivity;",
    name = "W1",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
)
