package app.adish.patches.lingq

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object ProfileAccountIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/lingq/core/domain/user/account/model/ProfileAccount;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
)

internal object AccountTierDefaultConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/lingq/core/domain/user/account/model/AccountTier;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(),
)

internal object AccountTierSerializerConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/lingq/core/domain/user/account/model/AccountTier;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("I", "I", "Ljava/lang/String;", "Ljava/lang/Boolean;"),
)

internal object ProfileAccountConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/lingq/core/domain/user/account/model/ProfileAccount;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/Integer;",
        "I",
        "Lcom/lingq/core/domain/user/account/model/AccountTier;",
        "I",
        "Z",
        "Lcom/lingq/core/domain/user/account/model/AccountTier;",
        "Ljava/lang/String;",
    ),
)

internal object ProfileAccountSerializerConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/lingq/core/domain/user/account/model/ProfileAccount;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "I",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/Integer;",
        "I",
        "Lcom/lingq/core/domain/user/account/model/AccountTier;",
        "I",
        "Z",
        "Lcom/lingq/core/domain/user/account/model/AccountTier;",
        "Ljava/lang/String;",
    ),
)

internal object SubscriptionDetailsConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/lingq/core/domain/user/account/model/SubscriptionDetails;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Lcom/lingq/core/domain/user/account/model/Tier;",
        "Lcom/lingq/core/domain/user/account/model/AccountTier;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/String;",
        "Lcom/lingq/core/domain/user/account/model/Invoice;",
        "Lcom/lingq/core/domain/user/account/model/FreeTrialDetails;",
        "Lcom/lingq/core/domain/user/account/model/AppleDetails;",
        "Lcom/lingq/core/domain/user/account/model/AndroidDetails;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Integer;",
        "Ljava/lang/Integer;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Double;",
        "Ljava/lang/String;",
    ),
)

internal object SubscriptionDetailsSerializerConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/lingq/core/domain/user/account/model/SubscriptionDetails;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "I",
        "Lcom/lingq/core/domain/user/account/model/AccountTier;",
        "Lcom/lingq/core/domain/user/account/model/AndroidDetails;",
        "Lcom/lingq/core/domain/user/account/model/AppleDetails;",
        "Lcom/lingq/core/domain/user/account/model/FreeTrialDetails;",
        "Lcom/lingq/core/domain/user/account/model/Invoice;",
        "Lcom/lingq/core/domain/user/account/model/Tier;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/String;",
        "Lcom/lingq/core/domain/user/account/model/Double;",
    ).take(0) + listOf(
        "I",
        "Lcom/lingq/core/domain/user/account/model/AccountTier;",
        "Lcom/lingq/core/domain/user/account/model/AndroidDetails;",
        "Lcom/lingq/core/domain/user/account/model/AppleDetails;",
        "Lcom/lingq/core/domain/user/account/model/FreeTrialDetails;",
        "Lcom/lingq/core/domain/user/account/model/Invoice;",
        "Lcom/lingq/core/domain/user/account/model/Tier;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Double;",
        "Ljava/lang/Integer;",
        "Ljava/lang/Integer;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)
