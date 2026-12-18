package arpit.morphe.patches.gravl.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches the RevenueCat subscription-state refresh helper:
 * `public static a(Lcom/revenuecat/purchases/CustomerInfo;)Z` in the
 * obfuscated paywall state holder (`Lne7;` in 1.55.6).
 *
 * **Version-pinned to Gravl 1.55.6 (155600).** The app is DexGuard/R8-obfuscated,
 * so the class and method names change every release. The ordered filters below
 * are the durable anchor: the `Pro` entitlement check, the `macros-pro`
 * entitlement check, the SharedPreferences key and the log message.
 *
 * Verified against `smali/classes/ne7.smali:120`:
 *
 * ```
 * .method public static a(Lcom/revenuecat/purchases/CustomerInfo;)Z
 *     .registers 3
 *     invoke-virtual {p0}, Lcom/revenuecat/purchases/CustomerInfo;->getEntitlements()...
 *     const-string v1, "Pro"
 *     invoke-interface {v0, v1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z
 *     move-result v0
 *     ...
 *     const-string v1, "macros-pro"
 *     invoke-interface {p0, v1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z
 *     move-result p0
 *     ...
 *     const-string v1, "gravl.native.paywall.subscribed"
 *     ...
 *     const-string v1, "event=subscription_refresh outcome=ok subscribed="
 * ```
 */
object SubscriptionStateRefreshFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Lcom/revenuecat/purchases/CustomerInfo;"),
    filters = listOf(
        string("Pro"),
        methodCall(definingClass = "Ljava/util/Map;", name = "containsKey"),
        string("macros-pro"),
        methodCall(definingClass = "Ljava/util/Map;", name = "containsKey"),
        string("gravl.native.paywall.subscribed"),
        string("event=subscription_refresh outcome=ok subscribed="),
    ),
)

/**
 * Matches the Pro gate reader `public static d()Z` in the same obfuscated
 * class (`Lne7;` in 1.55.6): it returns the current value of the paywall
 * `StateFlow<Boolean>` and is called from the UI / feature gates.
 *
 * Verified against `smali/classes/ne7.smali:344`:
 *
 * ```
 * .method public static d()Z
 *     .registers 1
 *     sget-object v0, Lne7;->b:Lp97;
 *     invoke-virtual {v0}, Lp97;->getValue()Ljava/lang/Object;
 *     move-result-object v0
 *     check-cast v0, Ljava/lang/Boolean;
 *     invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
 *     move-result v0
 *     return v0
 * ```
 *
 * Chained to the class found by [SubscriptionStateRefreshFingerprint], so the
 * obfuscated class name is not hard-coded. `getValue` on the paywall state
 * holder is used only by this method in 1.55.6.
 */
object ProGateFingerprint : Fingerprint(
    classFingerprint = SubscriptionStateRefreshFingerprint,
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(
        methodCall(name = "getValue", returnType = "Ljava/lang/Object;"),
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "booleanValue",
            returnType = "Z",
        ),
    ),
)

/**
 * Matches `GravlApp.onCreate()` at the point where the cached paywall flag is
 * read from SharedPreferences to seed the paywall StateFlow on startup.
 *
 * `ai.gravl.nativeport.GravlApp` is declared as the Application class in the
 * manifest, so its name is stable across releases (not obfuscated).
 *
 * Verified against `smali/classes/ai/gravl/nativeport/GravlApp.smali:117`:
 *
 * ```
 * .method public final onCreate()V
 *     ...
 *     const-string v3, "gravl.native.paywall.subscribed"
 *     const/4 v6, 0x0
 *     invoke-interface {v0, v3, v6}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
 *     move-result v0
 *     ...
 *     const-string v5, "goog_WBibeuhTQSsMfdcydLDZAzVrbNS"
 * ```
 */
object StartupPaywallFlagFingerprint : Fingerprint(
    definingClass = "Lai/gravl/nativeport/GravlApp;",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("gravl.native.paywall.subscribed"),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences;",
            name = "getBoolean",
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        string("goog_WBibeuhTQSsMfdcydLDZAzVrbNS"),
    ),
)
