package com.nth.patches.elevate.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.nth.patches.elevate.fingerprints.ElevateEntitlementStatusExpirationFingerprint
import com.nth.patches.elevate.fingerprints.ElevateEntitlementStatusIsActiveFingerprint
import com.nth.patches.elevate.fingerprints.ElevateEntitlementValidatorCalculateStatusFingerprint
import com.nth.patches.elevate.fingerprints.ElevateEntitlementValidatorGetStatusFingerprint
import com.nth.patches.elevate.fingerprints.ElevateEntitlementValidatorIsProFingerprint
import com.nth.patches.elevate.fingerprints.ElevateExerciseIsLockedFingerprint
import com.nth.patches.elevate.fingerprints.ElevateExerciseIsProFingerprint
import com.nth.patches.elevate.fingerprints.ElevateFeatureManagerIsSkillUnlockedFingerprint
import com.nth.patches.elevate.fingerprints.ElevateGameLaunchRouteFingerprint
import com.nth.patches.elevate.fingerprints.ElevateGetUserDataFingerprint
import com.nth.patches.elevate.fingerprints.ElevateLevelChallengeIsActiveFingerprint
import com.nth.patches.elevate.fingerprints.ElevateLevelIsFreePlayFingerprint
import com.nth.patches.elevate.fingerprints.ElevateLevelIsFreePlayNativeFingerprint
import com.nth.patches.elevate.fingerprints.ElevateParseUserDataFingerprint
import com.nth.patches.elevate.fingerprints.ElevateUserGetSubscriptionExpirationDateFingerprint
import com.nth.patches.elevate.fingerprints.ElevateUserGetSubscriptionExpirationDateNativeFingerprint
import com.nth.patches.elevate.fingerprints.ElevateUserIsHasFinishedPretestFingerprint
import com.nth.patches.elevate.fingerprints.ElevateUserIsHasFinishedPretestNativeFingerprint
import com.nth.patches.elevate.shared.ElevateConstants.COMPATIBILITY_ELEVATE
import com.nth.patches.shared.misc.pairip.removePairipProtectionPatch

private fun MutableMethod.replaceWithCleanBody(
    owner: MutableClass,
    registerCount: Int,
    smaliBody: String,
): MutableMethod {
    val isStatic = (accessFlags and 0x8) != 0
    val paramCount = parameterTypes.size + (if (isStatic) 0 else 1)
    val regCount = maxOf(registerCount, paramCount + 6)

    val cleanMethod = ImmutableMethod(
        definingClass,
        name,
        parameters,
        returnType,
        accessFlags and 0x100.inv(), // Clear ACC_NATIVE flag if present
        annotations,
        hiddenApiRestrictions,
        MutableMethodImplementation(regCount),
    ).toMutable()

    cleanMethod.addInstructions(0, smaliBody.trimIndent())
    owner.methods.remove(this)
    owner.methods.add(cleanMethod)
    return cleanMethod
}

@Suppress("unused")
val elevatePremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks Premium (Pro) features, workouts, puzzles, and all games/exercises in Elevate - Brain Training.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ELEVATE)
    dependsOn(removePairipProtectionPatch)

    execute {
        val uofClass = ElevateGetUserDataFingerprint.method.returnType

        // 1. Force UserData getter (vrf.h()) to always return a Pro user model (uof with mask 4095)
        // Uses invoke-direct/range for 6 arguments (this + 5 constructor params)
        ElevateGetUserDataFingerprint.method.replaceWithCleanBody(
            ElevateGetUserDataFingerprint.classDef,
            8,
            """
                new-instance v0, $uofClass
                const/16 v1, 0xfff
                const/4 v2, 0x0
                const/4 v3, 0{...}
                const/4 v4, 0{...}
                const/4 v5, 0{...}
                invoke-direct/range {v0 .. v5}, $uofClass-><init>(ILjava/lang/Integer;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
                return-object v0
            """.trimIndent().replace("0{...}", "0")
        )

        // 2. Force UserData string parser (vrf.a(String)) to return null, triggering default Pro model fallback
        ElevateParseUserDataFingerprint.method.replaceWithCleanBody(
            ElevateParseUserDataFingerprint.classDef,
            2,
            """
                const/4 v0, 0x0
                return-object v0
            """.trimIndent()
        )

        // 3. Bypass game lock / paywall router (cw3.D) and launch game directly
        val cw3Class = ElevateGameLaunchRouteFingerprint.classDef
        val launchMethodName = cw3Class.methods.firstOrNull { method ->
            method.returnType == "Z" && method.parameterTypes == listOf("Lz96;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/Long;")
        }?.name ?: "y"

        ElevateGameLaunchRouteFingerprint.method.replaceWithCleanBody(
            ElevateGameLaunchRouteFingerprint.classDef,
            8,
            """
                invoke-virtual {p0, p1, p3, p5, p6}, ${cw3Class.type}->$launchMethodName(Lz96;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Long;)Z
                move-result v0
                return v0
            """.trimIndent()
        )

        // 4. Force User.getSubscriptionExpirationDate() and getSubscriptionExpirationDateNative() to return future expiration timestamp (Year 2100)
        ElevateUserGetSubscriptionExpirationDateFingerprint.method.replaceWithCleanBody(
            ElevateUserGetSubscriptionExpirationDateFingerprint.classDef,
            2,
            """
                const-wide v0, 0x41eec30000000000L
                return-wide v0
            """.trimIndent()
        )
        ElevateUserGetSubscriptionExpirationDateNativeFingerprint.method.replaceWithCleanBody(
            ElevateUserGetSubscriptionExpirationDateNativeFingerprint.classDef,
            2,
            """
                const-wide v0, 0x41eec30000000000L
                return-wide v0
            """.trimIndent()
        )

        // 5. Force User.isHasFinishedPretest() and isHasFinishedPretestNative() to return true
        ElevateUserIsHasFinishedPretestFingerprint.method.replaceWithCleanBody(
            ElevateUserIsHasFinishedPretestFingerprint.classDef,
            2,
            """
                const/4 v0, 0{...}
                return v0
            """.trimIndent().replace("0{...}", "1")
        )
        ElevateUserIsHasFinishedPretestNativeFingerprint.method.replaceWithCleanBody(
            ElevateUserIsHasFinishedPretestNativeFingerprint.classDef,
            2,
            """
                const/4 v0, 0{...}
                return v0
            """.trimIndent().replace("0{...}", "1")
        )

        // 6. Force FeatureManager.isSkillUnlocked() to return true (unlocks skills, puzzles, and workouts in UI)
        ElevateFeatureManagerIsSkillUnlockedFingerprint.method.replaceWithCleanBody(
            ElevateFeatureManagerIsSkillUnlockedFingerprint.classDef,
            5,
            """
                const/4 v0, 0{...}
                return v0
            """.trimIndent().replace("0{...}", "1")
        )

        // 7. Force Level.isFreePlay() and isFreePlayNative() to return true
        ElevateLevelIsFreePlayFingerprint.method.replaceWithCleanBody(
            ElevateLevelIsFreePlayFingerprint.classDef,
            2,
            """
                const/4 v0, 0{...}
                return v0
            """.trimIndent().replace("0{...}", "1")
        )
        ElevateLevelIsFreePlayNativeFingerprint.method.replaceWithCleanBody(
            ElevateLevelIsFreePlayNativeFingerprint.classDef,
            2,
            """
                const/4 v0, 0{...}
                return v0
            """.trimIndent().replace("0{...}", "1")
        )

        // 8. Force LevelChallenge.isActive() to return true
        ElevateLevelChallengeIsActiveFingerprint.method.replaceWithCleanBody(
            ElevateLevelChallengeIsActiveFingerprint.classDef,
            2,
            """
                const/4 v0, 0{...}
                return v0
            """.trimIndent().replace("0{...}", "1")
        )

        // 9. Force RevenueCat EntitlementStatus (vee.c()) to always report active
        ElevateEntitlementStatusIsActiveFingerprint.method.replaceWithCleanBody(
            ElevateEntitlementStatusIsActiveFingerprint.classDef,
            2,
            """
                const/4 v0, 0{...}
                return v0
            """.trimIndent().replace("0{...}", "1")
        )

        // 10. Force RevenueCat EntitlementStatus expiration (vee.b()) to return Year 2100
        ElevateEntitlementStatusExpirationFingerprint.method.replaceWithCleanBody(
            ElevateEntitlementStatusExpirationFingerprint.classDef,
            2,
            """
                const-wide v0, 0x41eec30000000000L
                return-wide v0
            """.trimIndent()
        )

        // 11. Force RevenueCat EntitlementValidator (yee.b()) to always report isPro = true
        ElevateEntitlementValidatorIsProFingerprint.method.replaceWithCleanBody(
            ElevateEntitlementValidatorIsProFingerprint.classDef,
            2,
            """
                const/4 v0, 0{...}
                return v0
            """.trimIndent().replace("0{...}", "1")
        )

        // 12. Force Exercise.isLocked() to return false (removes UI lock icons from Exercise/Workout/Game cards)
        ElevateExerciseIsLockedFingerprint.method.replaceWithCleanBody(
            ElevateExerciseIsLockedFingerprint.classDef,
            2,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )

        // 13. Force RevenueCat EntitlementValidator.a() (yee.a()) to return active entitlement (eee.INSTANCE)
        ElevateEntitlementValidatorGetStatusFingerprint.method.replaceWithCleanBody(
            ElevateEntitlementValidatorGetStatusFingerprint.classDef,
            2,
            """
                sget-object v0, Leee;->INSTANCE:Leee;
                return-object v0
            """.trimIndent()
        )

        // 14. Force RevenueCat EntitlementValidator.c() (yee.c()) to calculate & emit active entitlement (eee.INSTANCE)
        ElevateEntitlementValidatorCalculateStatusFingerprint.method.replaceWithCleanBody(
            ElevateEntitlementValidatorCalculateStatusFingerprint.classDef,
            3,
            """
                sget-object v0, Leee;->INSTANCE:Leee;
                invoke-virtual {p0, v0}, Lyee;->e(Lvee;)V
                return-object v0
            """.trimIndent()
        )

        // 15. Force Exercise.isPro() to return true (pro exercises are active and unlocked)
        ElevateExerciseIsProFingerprint.method.replaceWithCleanBody(
            ElevateExerciseIsProFingerprint.classDef,
            2,
            """
                const/4 v0, 0{...}
                return v0
            """.trimIndent().replace("0{...}", "1")
        )
    }
}
