package app.template.patches.mp3tagger.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// Automatic Tag Editor is R8-obfuscated; every anchor below is a string or a method shape.
// The purchase state lives in the AutomaTag.db "setting" table, key "map_api_key_" + sku.

// The root lookup (Context, sku): true when the sku row exists and its orderId is null or starts
// with "GPA". The catch block logs "getSpecialSetting:", which is only in this method.
internal object PurchaseRowFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    strings = listOf("getSpecialSetting:"),
    custom = { method, _ -> !AccessFlags.STATIC.isSet(method.accessFlags) },
)

// The sku gate the app asks (16 callers): "premium" and "fingerprint" also read as bought when
// "adsfree" or "pro" is, otherwise it falls back to the root lookup. The only (Context, String)Z
// holding all four sku names.
internal object SkuGateFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    strings = listOf("premium", "fingerprint", "adsfree", "pro"),
    custom = { method, _ -> !AccessFlags.STATIC.isSet(method.accessFlags) },
)

// The stored purchase token reader (Context): static, returns the first of the server-accepted skus
// (fingerprint, pro, adsfree) with a stored row and a real "purchaseToken", or null. It only reads
// AutomaTag.db; the server decides what the token is worth.
internal object PurchaseTokenFingerprint : Fingerprint(
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("AutomaTag.db", "map_api_key_", "purchaseToken"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) && !method.returnType.startsWith("Ljava/lang/") },
)
