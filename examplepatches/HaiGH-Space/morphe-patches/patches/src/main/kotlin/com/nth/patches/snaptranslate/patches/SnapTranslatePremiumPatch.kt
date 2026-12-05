package com.nth.patches.snaptranslate.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.nth.patches.snaptranslate.fingerprints.SnapTranslateHawkGetFingerprint
import com.nth.patches.snaptranslate.fingerprints.SnapTranslateIsVipFingerprint
import com.nth.patches.snaptranslate.fingerprints.SnapTranslateMainActivityOnResumeFingerprint
import com.nth.patches.snaptranslate.fingerprints.SnapTranslateShowPurchasePageFingerprint
import com.nth.patches.snaptranslate.shared.SnapTranslateConstants.COMPATIBILITY_SNAP_TRANSLATE

@Suppress("unused")
val snapTranslatePremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks VIP/Premium features, Manga mode, screen translation, removes ads, hides VIP icons, and purchase dialogs.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SNAP_TRANSLATE)

    execute {
        // 1. Force the centralized isVIP check method to always return true
        SnapTranslateIsVipFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // 2. Intercept Hawk preference getter for "caocap", "firstWelcome", and "purchase" keys
        SnapTranslateHawkGetFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "caocap"
                invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :cond_not_caocap
                sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object p0

                :cond_not_caocap
                const-string v0, "firstWelcome"
                invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :cond_not_welcome
                sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object p0

                :cond_not_welcome
                const-string v0, "purchase"
                invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :cond_not_purchase
                const/4 v0, 0x2
                invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object p0
                return-object p0

                :cond_not_purchase
            """.trimIndent()
        )

        // 3. Disable opening the purchase dialog (MainActivity.F())
        SnapTranslateShowPurchasePageFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent()
        )

        // 4. Hide top-bar VIP crown icon in MainActivity.onResume()
        val mainActivityClass = SnapTranslateMainActivityOnResumeFingerprint.classDef
        val classType = mainActivityClass.type
        val vipIconField = mainActivityClass.instanceFields
            .filter { it.type == "Landroid/widget/ImageView;" }
            .getOrNull(1)?.name
            ?: throw PatchException("Failed to resolve VIP icon field in MainActivity")

        SnapTranslateMainActivityOnResumeFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, $classType->$vipIconField:Landroid/widget/ImageView;
                if-eqz v0, :cond_hide_vip
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setVisibility(I)V
                :cond_hide_vip
            """.trimIndent()
        )
    }
}
