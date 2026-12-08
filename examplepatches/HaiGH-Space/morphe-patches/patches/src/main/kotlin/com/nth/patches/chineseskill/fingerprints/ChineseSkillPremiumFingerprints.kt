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
 * Fingerprint matching BillingStatusEntity.getExpiredDateMsLong() method.
 */
object ChineseSkillBillingStatusEntityGetExpiredDateMsLongFingerprint : Fingerprint(
    definingClass = "Lcom/lingodeer/database/model/BillingStatusEntity;",
    name = "getExpiredDateMsLong",
    returnType = "J",
    parameters = emptyList()
)

/**
 * Fingerprint matching BillingStatusEntity.getPremiumType() method.
 */
object ChineseSkillBillingStatusEntityGetPremiumTypeFingerprint : Fingerprint(
    definingClass = "Lcom/lingodeer/database/model/BillingStatusEntity;",
    name = "getPremiumType",
    returnType = "Ljava/lang/String;",
    parameters = emptyList()
)

/**
 * Fingerprint matching k7.i0.b() method (ChineseSkill Plus Feature Lock state wrapper).
 */
object ChineseSkillK7I0BMethodFingerprint : Fingerprint(
    definingClass = "Lk7/i0;",
    name = "b",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching k7.i0.<init>(boolean, int) constructor.
 */
object ChineseSkillK7I0InitFingerprint : Fingerprint(
    definingClass = "Lk7/i0;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Z", "I")
)

/**
 * Fingerprint matching k7.i0.c(boolean) setter method.
 */
object ChineseSkillK7I0CMethodFingerprint : Fingerprint(
    definingClass = "Lk7/i0;",
    name = "c",
    returnType = "V",
    parameters = listOf("Z")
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
 * Fingerprint matching ReviewVisibilityMode.isExcludedFromReview(r0) method.
 */
object ChineseSkillReviewVisibilityModeIsExcludedFingerprint : Fingerprint(
    definingClass = "Lcom/lingodeer/data/model/ReviewVisibilityMode;",
    name = "isExcludedFromReview",
    returnType = "Z",
    parameters = listOf("Lno/r0;")
)

/**
 * Fingerprint matching tn.b5.d(u0, boolean, dv.a, dv.c) SRS mode dispatcher.
 */
object ChineseSkillTnB5DFingerprint : Fingerprint(
    definingClass = "Ltn/b5;",
    name = "d",
    returnType = "V",
    parameters = listOf("Ltn/u0;", "Z", "Ldv/a;", "Ldv/c;")
)

/**
 * Fingerprint matching zn.n1.<init> primary constructor (SRS UI state).
 */
object ChineseSkillZnN1InitFingerprint : Fingerprint(
    definingClass = "Lzn/n1;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/util/List;", "Ljava/util/List;", "Ljava/util/List;", "Ljava/util/List;",
        "Z", "Z", "Z", "Ljava/util/List;", "Z", "Z", "I", "Z", "I",
        "Ljava/lang/Integer;", "Z", "J"
    )
)
