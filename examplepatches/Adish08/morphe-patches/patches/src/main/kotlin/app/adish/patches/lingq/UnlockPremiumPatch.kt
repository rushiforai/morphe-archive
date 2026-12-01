package app.adish.patches.lingq

import app.adish.patches.shared.Constants.COMPATIBILITY_LINGQ
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private const val ACCOUNT_TIER_DEFAULT_SMALI = """
    const-string v0, "PLUS"
    iput-object v0, p0, Lcom/lingq/core/domain/user/account/model/AccountTier;->b:Ljava/lang/String;
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    iput-object v0, p0, Lcom/lingq/core/domain/user/account/model/AccountTier;->c:Ljava/lang/Boolean;
"""

private const val ACCOUNT_TIER_SERIALIZER_PARAMS_SMALI = """
    const-string p3, "PLUS"
    sget-object p4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
"""

private const val PROFILE_ACCOUNT_PARAMS_SMALI = """
    const/16 p8, 0x0
    const/16 p12, 0x0
    new-instance p10, Lcom/lingq/core/domain/user/account/model/AccountTier;
    invoke-direct/range {p10 .. p10}, Lcom/lingq/core/domain/user/account/model/AccountTier;-><init>()V
    move-object/from16 p13, p10
"""

private const val PROFILE_ACCOUNT_SERIALIZER_PARAMS_SMALI = """
    or-int/lit16 p1, p1, 0x1a80
    const/16 p9, 0x0
    const/16 p13, 0x0
    new-instance p11, Lcom/lingq/core/domain/user/account/model/AccountTier;
    invoke-direct/range {p11 .. p11}, Lcom/lingq/core/domain/user/account/model/AccountTier;-><init>()V
    move-object/from16 p14, p11
"""

private const val SUBSCRIPTION_DETAILS_PARAMS_SMALI = """
    sget-object p8, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
"""

@Suppress("unused")
val unlockLingqPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Forces LingQ account tier to PLUS with lifetime premium and removes local card limits.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LINGQ)

    execute {
        ProfileAccountIsPremiumFingerprint.method.returnEarly(true)

        AccountTierDefaultConstructorFingerprint.method.apply {
            addInstructions(instructions.lastIndex, ACCOUNT_TIER_DEFAULT_SMALI)
        }
        AccountTierSerializerConstructorFingerprint.method.addInstructions(
            0,
            ACCOUNT_TIER_SERIALIZER_PARAMS_SMALI,
        )

        ProfileAccountConstructorFingerprint.method.addInstructions(0, PROFILE_ACCOUNT_PARAMS_SMALI)
        ProfileAccountSerializerConstructorFingerprint.method.addInstructions(
            0,
            PROFILE_ACCOUNT_SERIALIZER_PARAMS_SMALI,
        )

        SubscriptionDetailsConstructorFingerprint.method.addInstructions(
            0,
            SUBSCRIPTION_DETAILS_PARAMS_SMALI,
        )
    }
}
