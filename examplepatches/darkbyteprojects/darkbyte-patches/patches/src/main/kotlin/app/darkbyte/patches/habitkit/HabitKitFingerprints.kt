package app.darkbyte.patches.habitkit

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// RevenueCat EntitlementInfo.<init>(String, Z isActive, Z willRenew, ...)
object EntitlementInfoConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfo;",
    name = "<init>",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf(
        "Ljava/lang/String;",
        "Z",
        "Z",
        "Lcom/revenuecat/purchases/PeriodType;",
        "Ljava/util/Date;",
        "Ljava/util/Date;",
        "Ljava/util/Date;",
        "Lcom/revenuecat/purchases/Store;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z",
        "Ljava/util/Date;",
        "Ljava/util/Date;",
        "Lcom/revenuecat/purchases/OwnershipType;",
        "Lorg/json/JSONObject;",
        "Lcom/revenuecat/purchases/VerificationResult;",
    ),
)

// RevenueCat CustomerInfo.<init> — stores the raw backend JSON into
// subscriberJSONObject. Injection point for a fake "non_subscriptions"
// lifetime transaction, read directly via JSONObject (not a Kotlin map).
object CustomerInfoConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/CustomerInfo;",
    name = "<init>",
    returnType = "V",
)

// RevenueCat SubscriptionInfo.<init>(String, Date, SubscriptionInfoResponse)
object SubscriptionInfoConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/SubscriptionInfo;",
    name = "<init>",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/util/Date;",
        "Lcom/revenuecat/purchases/common/responses/SubscriptionInfoResponse;",
    ),
)

// Inlined EntitlementInfos mapper in HabitKit 1.19.5 (calls CharsKt.map(EntitlementInfo))
object EntitlementInfosMapFingerprint : Fingerprint(
    definingClass = "Lcom/example/habitkit/WidgetRefresh\$scheduleMidnightInBackground\$1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)