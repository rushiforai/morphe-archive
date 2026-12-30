package app.template.patches.bookly.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val CUSTOMER_INFO = "Lcom/revenuecat/purchases/CustomerInfo;"

/** One of Bookly's lifetime products; the check compares the active entitlements with them. */
internal const val PREMIUM_PRODUCT = "chest_of_diamonds_3000"

/**
 * The app's premium check: a static (CustomerInfo)Z that walks the active entitlements and asks
 * whether any product id is a lifetime one. The billing client uses it to put SubscriptionManager
 * into the Active state and every Pro gate reads that state. Since 2.4.7 the product ids sit in a
 * (String)Z helper of the same class instead of in the check itself.
 */
internal object BooklyPremiumFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(CUSTOMER_INFO),
    custom = { _, classDef ->
        classDef.methods.any { method ->
            method.returnType == "Z" && method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == PREMIUM_PRODUCT
            } == true
        }
    },
)
