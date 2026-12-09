package com.nth.patches.elevate.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for Elevate (com.wonder) Premium / Pro unlock.
 */

/**
 * Fingerprint matching com.pegasus.purchase.MissingEntitlementException class.
 */
object ElevateMissingEntitlementExceptionFingerprint : Fingerprint(
    definingClass = "Lcom/pegasus/purchase/MissingEntitlementException;"
)

/**
 * Fingerprint matching com.pegasus.purchase.RevenueCatPurchasesErrorException class.
 */
object ElevateRevenueCatPurchasesErrorExceptionFingerprint : Fingerprint(
    definingClass = "Lcom/pegasus/purchase/RevenueCatPurchasesErrorException;"
)

/**
 * Fingerprint matching the RevenueCat purchase repository method returning RevenueCatPurchasesErrorException.
 */
object ElevatePurchaseRepositoryGetErrorExceptionFingerprint : Fingerprint(
    returnType = "Lcom/pegasus/purchase/RevenueCatPurchasesErrorException;"
)

/**
 * Fingerprint matching UserData getter method in vrf (reads "USER_DATA" SharedPreferences key).
 */
object ElevateGetUserDataFingerprint : Fingerprint(
    returnType = "Luof;",
    parameters = emptyList(),
    strings = listOf("USER_DATA")
)

/**
 * Fingerprint matching UserData string parser method in vrf (parses String into uof).
 */
object ElevateParseUserDataFingerprint : Fingerprint(
    returnType = "Luof;",
    parameters = listOf("Ljava/lang/String;")
)

/**
 * Fingerprint matching game launch router method cw3.D.
 */
object ElevateGameLaunchRouteFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(
        "Lz96;",
        "Lwq;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/Long;",
        "Z"
    )
)

/**
 * Fingerprint matching User.getSubscriptionExpirationDate() in com.pegasus.corems.user_data.User.
 */
object ElevateUserGetSubscriptionExpirationDateFingerprint : Fingerprint(
    definingClass = "Lcom/pegasus/corems/user_data/User;",
    name = "getSubscriptionExpirationDate",
    returnType = "D",
    parameters = emptyList()
)

/**
 * Fingerprint matching User.getSubscriptionExpirationDateNative() in com.pegasus.corems.user_data.User.
 */
object ElevateUserGetSubscriptionExpirationDateNativeFingerprint : Fingerprint(
    definingClass = "Lcom/pegasus/corems/user_data/User;",
    name = "getSubscriptionExpirationDateNative",
    returnType = "D",
    parameters = emptyList()
)

/**
 * Fingerprint matching User.isHasFinishedPretest() in com.pegasus.corems.user_data.User.
 */
object ElevateUserIsHasFinishedPretestFingerprint : Fingerprint(
    definingClass = "Lcom/pegasus/corems/user_data/User;",
    name = "isHasFinishedPretest",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching User.isHasFinishedPretestNative() in com.pegasus.corems.user_data.User.
 */
object ElevateUserIsHasFinishedPretestNativeFingerprint : Fingerprint(
    definingClass = "Lcom/pegasus/corems/user_data/User;",
    name = "isHasFinishedPretestNative",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching FeatureManager.isSkillUnlocked() in com.pegasus.corems.user_data.FeatureManager.
 */
object ElevateFeatureManagerIsSkillUnlockedFingerprint : Fingerprint(
    definingClass = "Lcom/pegasus/corems/user_data/FeatureManager;",
    name = "isSkillUnlocked",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "D", "I")
)

/**
 * Fingerprint matching Exercise.isLocked() in com.pegasus.corems.user_data.Exercise.
 */
object ElevateExerciseIsLockedFingerprint : Fingerprint(
    definingClass = "Lcom/pegasus/corems/user_data/Exercise;",
    name = "isLocked",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching Level.isFreePlay() in com.pegasus.corems.generation.Level.
 */
object ElevateLevelIsFreePlayFingerprint : Fingerprint(
    definingClass = "Lcom/pegasus/corems/generation/Level;",
    name = "isFreePlay",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching Level.isFreePlayNative() in com.pegasus.corems.generation.Level.
 */
object ElevateLevelIsFreePlayNativeFingerprint : Fingerprint(
    definingClass = "Lcom/pegasus/corems/generation/Level;",
    name = "isFreePlayNative",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching LevelChallenge.isActive() in com.pegasus.corems.generation.LevelChallenge.
 */
object ElevateLevelChallengeIsActiveFingerprint : Fingerprint(
    definingClass = "Lcom/pegasus/corems/generation/LevelChallenge;",
    name = "isActive",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching vee.c() (Entitlement status isActive method).
 */
object ElevateEntitlementStatusIsActiveFingerprint : Fingerprint(
    definingClass = "Lvee;",
    name = "c",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching vee.b() (Entitlement status expiration date method).
 */
object ElevateEntitlementStatusExpirationFingerprint : Fingerprint(
    definingClass = "Lvee;",
    name = "b",
    returnType = "D",
    parameters = emptyList()
)

/**
 * Fingerprint matching yee.b() (Entitlement validator isPro method).
 */
object ElevateEntitlementValidatorIsProFingerprint : Fingerprint(
    definingClass = "Lyee;",
    name = "b",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching yee.a() (Entitlement validator getEntitlementStatus method).
 */
object ElevateEntitlementValidatorGetStatusFingerprint : Fingerprint(
    definingClass = "Lyee;",
    name = "a",
    returnType = "Lvee;",
    parameters = emptyList()
)

/**
 * Fingerprint matching yee.c() (Entitlement validator calculate entitlement status method).
 */
object ElevateEntitlementValidatorCalculateStatusFingerprint : Fingerprint(
    definingClass = "Lyee;",
    name = "c",
    returnType = "Lvee;"
)

/**
 * Fingerprint matching Exercise.isPro() in com.pegasus.corems.user_data.Exercise.
 */
object ElevateExerciseIsProFingerprint : Fingerprint(
    definingClass = "Lcom/pegasus/corems/user_data/Exercise;",
    name = "isPro",
    returnType = "Z",
    parameters = emptyList()
)


