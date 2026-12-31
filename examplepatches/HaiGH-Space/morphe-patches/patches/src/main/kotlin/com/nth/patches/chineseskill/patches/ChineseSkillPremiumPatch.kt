package com.nth.patches.chineseskill.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.chineseskill.fingerprints.ChineseSkillBillingStatusGetExpiredDateMsFingerprint
import com.nth.patches.chineseskill.fingerprints.ChineseSkillBillingStatusGetPremiumTypeFingerprint
import com.nth.patches.chineseskill.fingerprints.ChineseSkillBillingStatusIsActiveFingerprint
import com.nth.patches.chineseskill.fingerprints.ChineseSkillBillingStatusIsThreeYearFingerprint
import com.nth.patches.chineseskill.fingerprints.ChineseSkillCourseLessonGetCanAccessFingerprint
import com.nth.patches.chineseskill.fingerprints.ChineseSkillCourseLessonGetCanReviewFingerprint
import com.nth.patches.chineseskill.fingerprints.ChineseSkillHighestActiveTierDefaultFingerprint
import com.nth.patches.chineseskill.fingerprints.ChineseSkillHighestActiveTierFingerprint
import com.nth.patches.chineseskill.fingerprints.ChineseSkillPremiumTypeCompanionGetFingerprint
import com.nth.patches.chineseskill.fingerprints.ChineseSkillPremiumTypeSupportsFingerprint
import com.nth.patches.chineseskill.fingerprints.ChineseSkillSRSStatusIsExcludedFromReviewFingerprint
import com.nth.patches.chineseskill.fingerprints.ChineseSkillSubscription2ActivityFingerprint
import com.nth.patches.chineseskill.fingerprints.ChineseSkillZnN1InitFingerprint
import com.nth.patches.chineseskill.shared.ChineseSkillConstants.COMPATIBILITY_CHINESE_SKILL
import com.nth.patches.shared.misc.pairip.licensecheck.removePairipProtectionPatch

@Suppress("unused")
val chineseSkillPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks Premium features in ChineseSkill (Some features may not work )",
    default = true
) {
    compatibleWith(COMPATIBILITY_CHINESE_SKILL)
    dependsOn(removePairipProtectionPatch)

    execute {
        // 1. Force BillingStatus.isActive(long) to return true
        ChineseSkillBillingStatusIsActiveFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // 2. Force BillingStatus.getPremiumType() to return PremiumType.PremiumPro
        ChineseSkillBillingStatusGetPremiumTypeFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/lingodeer/data/model/PremiumType;->PremiumPro:Lcom/lingodeer/data/model/PremiumType;
                return-object v0
            """.trimIndent()
        )

        // 3. Force BillingStatus.getExpiredDateMs() to return future expiration timestamp (Year 2100)
        ChineseSkillBillingStatusGetExpiredDateMsFingerprint.method.addInstructions(
            0,
            """
                const-wide v0, 0x3bb43e10000L
                return-wide v0
            """.trimIndent()
        )

        // 4. Force BillingStatus.isThreeYearOneTimePurchase() to return true
        ChineseSkillBillingStatusIsThreeYearFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // 5. Force BillingStatusKt.highestActiveTier(List, long) to return PremiumType.PremiumPro
        ChineseSkillHighestActiveTierFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/lingodeer/data/model/PremiumType;->PremiumPro:Lcom/lingodeer/data/model/PremiumType;
                return-object v0
            """.trimIndent()
        )

        // 6. Force BillingStatusKt.highestActiveTier$default(List, long, int, Object) to return PremiumType.PremiumPro
        ChineseSkillHighestActiveTierDefaultFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/lingodeer/data/model/PremiumType;->PremiumPro:Lcom/lingodeer/data/model/PremiumType;
                return-object v0
            """.trimIndent()
        )

        // 7. Force CourseLesson.getCanAccess() to return true
        ChineseSkillCourseLessonGetCanAccessFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // 11. Force CourseLesson.getCanReview() to return true
        ChineseSkillCourseLessonGetCanReviewFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // 12. Force PremiumType.supports(PremiumType) to return true
        ChineseSkillPremiumTypeSupportsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // 13. Force PremiumType.Companion.getPremiumType(String) to return PremiumType.PremiumPro
        ChineseSkillPremiumTypeCompanionGetFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/lingodeer/data/model/PremiumType;->PremiumPro:Lcom/lingodeer/data/model/PremiumType;
                return-object v0
            """.trimIndent()
        )

        // 14. Force SRSStatus.isExcludedFromReview() to return false
        ChineseSkillSRSStatusIsExcludedFromReviewFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )

        // 12. Force SRS UI state unlocked flags (p6, p10) to true
        ChineseSkillZnN1InitFingerprint.method.addInstructions(
            0,
            """
                const/4 p6, 0x1
                const/4 p10, 0x1
            """.trimIndent()
        )

        // 13. Close Subscription2Activity immediately to block paywall display
        ChineseSkillSubscription2ActivityFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, Lcom/lingo/billing/Subscription2Activity;->finish()V
                return-void
            """.trimIndent()
        )
    }
}
