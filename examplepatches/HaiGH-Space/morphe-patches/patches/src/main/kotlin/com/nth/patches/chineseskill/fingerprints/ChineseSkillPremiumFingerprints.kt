package com.nth.patches.chineseskill.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for ChineseSkill Premium / VIP unlock.
 */

/**
 * Fingerprint matching BillingStatus.isActive(long) method.
 */
object ChineseSkillBillingStatusIsActiveFingerprint : Fingerprint(
    definingClass = "Lcom/lingodeer/data/model/BillingStatus;",
    name = "isActive",
    returnType = "Z",
    parameters = listOf("J")
)

/**
 * Fingerprint matching BillingStatus.getPremiumType() method.
 */
object ChineseSkillBillingStatusGetPremiumTypeFingerprint : Fingerprint(
    definingClass = "Lcom/lingodeer/data/model/BillingStatus;",
    name = "getPremiumType",
    returnType = "Lcom/lingodeer/data/model/PremiumType;",
    parameters = emptyList()
)

/**
 * Fingerprint matching BillingStatus.getExpiredDateMs() method.
 */
object ChineseSkillBillingStatusGetExpiredDateMsFingerprint : Fingerprint(
    definingClass = "Lcom/lingodeer/data/model/BillingStatus;",
    name = "getExpiredDateMs",
    returnType = "J",
    parameters = emptyList()
)

/**
 * Fingerprint matching BillingStatus.isThreeYearOneTimePurchase() method.
 */
object ChineseSkillBillingStatusIsThreeYearFingerprint : Fingerprint(
    definingClass = "Lcom/lingodeer/data/model/BillingStatus;",
    name = "isThreeYearOneTimePurchase",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching BillingStatusKt.highestActiveTier(List, long) method.
 */
object ChineseSkillHighestActiveTierFingerprint : Fingerprint(
    definingClass = "Lcom/lingodeer/data/model/BillingStatusKt;",
    name = "highestActiveTier",
    returnType = "Lcom/lingodeer/data/model/PremiumType;",
    parameters = listOf("Ljava/util/List;", "J")
)

/**
 * Fingerprint matching BillingStatusKt.highestActiveTier$default(List, long, int, Object) method.
 */
object ChineseSkillHighestActiveTierDefaultFingerprint : Fingerprint(
    definingClass = "Lcom/lingodeer/data/model/BillingStatusKt;",
    name = "highestActiveTier\$default",
    returnType = "Lcom/lingodeer/data/model/PremiumType;",
    parameters = listOf("Ljava/util/List;", "J", "I", "Ljava/lang/Object;")
)

/**
 * Fingerprint matching CourseLesson.getCanAccess() method.
 */
object ChineseSkillCourseLessonGetCanAccessFingerprint : Fingerprint(
    definingClass = "Lcom/lingodeer/data/model/CourseLesson;",
    name = "getCanAccess",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching CourseLesson.getCanReview() method.
 */
object ChineseSkillCourseLessonGetCanReviewFingerprint : Fingerprint(
    definingClass = "Lcom/lingodeer/data/model/CourseLesson;",
    name = "getCanReview",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching PremiumType.supports(PremiumType) method.
 */
object ChineseSkillPremiumTypeSupportsFingerprint : Fingerprint(
    definingClass = "Lcom/lingodeer/data/model/PremiumType;",
    name = "supports",
    returnType = "Z",
    parameters = listOf("Lcom/lingodeer/data/model/PremiumType;")
)

/**
 * Fingerprint matching PremiumType.Companion.getPremiumType(String) method.
 */
object ChineseSkillPremiumTypeCompanionGetFingerprint : Fingerprint(
    definingClass = "Lcom/lingodeer/data/model/PremiumType\$Companion;",
    name = "getPremiumType",
    returnType = "Lcom/lingodeer/data/model/PremiumType;",
    parameters = listOf("Ljava/lang/String;")
)

/**
 * Fingerprint matching SRSStatus.isExcludedFromReview() method.
 */
object ChineseSkillSRSStatusIsExcludedFromReviewFingerprint : Fingerprint(
    definingClass = "Lcom/lingodeer/data/model/SRSStatus;",
    name = "isExcludedFromReview",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching SRS UI state primary constructor.
 */
object ChineseSkillZnN1InitFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/util/List;", "Ljava/util/List;", "Ljava/util/List;", "Ljava/util/List;",
        "Z", "Z", "Z", "Ljava/util/List;", "Z", "Z", "I", "Z", "I",
        "Ljava/lang/Integer;", "Z", "J"
    )
)

/**
 * Fingerprint matching Subscription2Activity paywall render method.
 */
object ChineseSkillSubscription2ActivityFingerprint : Fingerprint(
    definingClass = "Lcom/lingo/billing/Subscription2Activity;",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;", "L", "I")
)
