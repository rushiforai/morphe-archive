package app.akkay.patches.batteryguru

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object BillingProviderClassFingerprint : Fingerprint(
    strings = listOf(
        "one_year_subscription",
        "one_month_subscription",
        "one_week_subscription"
    ),
    custom = { _, classDef ->
        // Community 2.5.1.5 has two boolean state fields (the previous
        // Play Store build exposed three). Keep the product-id anchors above
        // so this remains scoped to the entitlement provider.
        classDef.fields.count { it.type == "Z" } >= 2
    }
)

internal object BillingWrapperClassFingerprint : Fingerprint(
    strings = listOf(
        "BillingClient already connected, running queries."
    )
)

object SubscriptionCheckFingerprint : Fingerprint(
    classFingerprint = BillingProviderClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf(
        "one_year_subscription",
        "one_month_subscription",
        "one_week_subscription"
    )
)

object PurchaseQueryFingerprint : Fingerprint(
    classFingerprint = BillingWrapperClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;")
)
