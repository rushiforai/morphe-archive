package app.notknownn.patches.batteryguru

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.notknownn.patches.batteryguru.Constants.COMPATIBILITY_BATTERY_GURU

@Suppress("unused")
val premiumPatch = patch(
    name = "Enable premium",
    description = "Unlocks premium features and disables ads.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BATTERY_GURU)

    execute {
        PremiumSetterFingerprint.method.addInstructions(
            0,
            """
                sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                iget-object p0, p0, Lm26;->p:La55;
                invoke-virtual {p0, p1}, La55;->g(Ljava/lang/Object;)V
                return-void
            """
        )

        AdsGateFingerprint.method.addInstructions(
            0,
            """
                const/4 p2, 0x0
            """
        )

        SubscriptionStatusFingerprint.method.addInstructions(
            0,
            """
                iget-object p0, p0, Lm26;->p:La55;
                return-object p0
            """
        )

        // Force the Lg44 screen variant to the premium path by zeroing the isPremium byte.
        // Index 84 = the 85th instruction of mq9.n, the 'new-instance v3, Lg44;' (smali line 12734).
        PremiumScreenFingerprint.method.addInstructions(
            84,
            """
                const/4 v9, 0x0
            """
        )

        // Seed the premium StateFlow 'p' with TRUE in the constructor so it starts premium.
        // Index 35 = 'const/4 p3, 0x0' (smali line 197); insert at 36, before the La55 constructor.
        PremiumCtorFingerprint.method.addInstructions(
            36,
            """
                sget-object p3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            """
        )

        // Block the Google UMP consent request so the consent form never loads on first start.
        ConsentRequestFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )

        // Make the Premium screen composable emit nothing for every caller.
        PremiumScreenBodyFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )

        // Hide the premium diamond glyph by stripping the <path> from the ic_premium vector drawable.
        // The <vector> wrapper is kept so the resource id still resolves.
        resourceXml("res/drawable/ic_premium.xml").use { drawable ->
            drawable.elements("path").toList().forEach { it.remove() }
        }

        // No-op the diamond's NavigateToPremiumScreen click. Index 58 is the :pswitch_12 branch
        // target (the 'new-instance v0, Lo02;'). Replace it in place so the packed-switch label
        // stays on this instruction and the branch executes the return instead of falling through.
        DiamondClickFingerprint.method.replaceInstruction(58, "return-object v7")
    }
}
