package arpit.morphe.patches.hybridcalisthenics.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `Lll5;->t0(Lqw2;)Ljava/util/Map;` — the RevenueCat native
 * `CustomerInfo -> java.util.Map` converter that feeds `react-native-purchases`
 * (`RNPurchasesModule`) JavaScript.
 *
 * Every `CustomerInfo` delivered to JS goes through this single serializer
 * (`smali/classes/ll5.smali:43111-45441`): it builds the `entitlements`, `active`,
 * `all`, `verification`, `activeSubscriptions`, `allPurchasedProductIdentifiers`, date
 * maps, `nonSubscriptionTransactions` and `subscriptionsByProductIdentifier` fields.
 *
 * The class (`Lll5;`) and method (`t0`) names are R8-renamed, so the fingerprint pins
 * the shape (`public static final`, return `Ljava/util/Map;`, one obfuscated object
 * parameter `"L"`) plus the ordered schema strings exactly as they occur in the method:
 * `"all"` (line 43300), `"active"` (43451), `"verification"` (43475),
 * `"entitlements"` (43503), `"activeSubscriptions"` (43543),
 * `"allPurchasedProductIdentifiers"` (43583).
 *
 * Verified against smali: `.method public static final t0(Lqw2;)Ljava/util/Map;`
 * with `.registers 49`; `allPurchasedProductIdentifiers` occurs only in this method
 * across all three DEX trees.
 */
object CustomerInfoToJsMapFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/util/Map;",
    parameters = listOf("L"),
    filters = listOf(
        string("all"),
        string("active"),
        string("verification"),
        string("entitlements"),
        string("activeSubscriptions"),
        string("allPurchasedProductIdentifiers"),
    ),
)
