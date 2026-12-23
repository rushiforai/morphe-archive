package app.notknownn.patches.smartlauncher

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.notknownn.patches.smartlauncher.Constants.COMPATIBILITY_SMART_LAUNCHER

// ============================================================
// PREMIUM
// ============================================================

@Suppress("unused")
val smartLauncherPremiumPatch = patch(
    name = "Enable premium",
    description = "Unlocks premium features.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SMART_LAUNCHER)

    execute {
        // uf9.b()Z: report the purchasable item as active.
        // Full-body replacement; index 0 is the first instruction in the pristine method.
        PremiumActiveFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        // o1a.<init>(ZZ)V: force both license status booleans to true.
        LicenseStatusCtorFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x1
                const/4 p2, 0x1
            """
        )
    }
}

// ============================================================
// TELEMETRY
// ============================================================

@Suppress("unused")
val smartLauncherTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Disables analytics and Crashlytics collection.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SMART_LAUNCHER)

    execute {
        // App.p()Z, index 8: replace the 'move-result-object v2' that consumes the
        // Boolean.valueOf(...) analytics value with a constant Boolean.FALSE.
        AnalyticsFingerprint.method.replaceInstruction(
            8,
            "sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"
        )

        // hm4.d(Z)V, index 0: force the Crashlytics collection flag to false.
        CrashlyticsCollectionFingerprint.method.addInstructions(
            0,
            "const/4 p1, 0x0"
        )
    }
}

// ============================================================
// SIGNATURE CHECK
// ============================================================

@Suppress("unused")
val smartLauncherSignaturePatch = patch(
    name = "Disable signature check",
    description = "Spoofs the certificate SHA-1 helper output so the anti-tamper check accepts the re-signed build.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SMART_LAUNCHER)

    execute {
        // la8.n([B)Ljava/lang/String;, index 0: return the debug certificate SHA-1
        // instead of computing the hash of the APK signing certificate.
        SignatureCheckFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "0C6F28FE9BDE3EA3A44DD1D4AD444D496BA487A9"
                return-object v0
            """
        )
    }
}

// ============================================================
// PROMOTIONS
// ============================================================

@Suppress("unused")
val smartLauncherPromotionsPatch = patch(
    name = "Hide promotions",
    description = "Removes promotion rows, screens and promo push handling.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SMART_LAUNCHER)

    execute {
        // k0a.<init>(...), index 0: clamp the remote-config promo flags to false
        // (p6, p12, p13, p26, p27).
        PromoConfigCtorFingerprint.method.addInstructions(
            0,
            """
                const/16 p6, 0x0
                const/16 p12, 0x0
                const/16 p13, 0x0
                const/16 p26, 0x0
                const/16 p27, 0x0
            """
        )

        // tod.G()Z, index 7: force the promo flag read to false.
        PromoGateFingerprint.method.replaceInstruction(
            7,
            "const/4 v0, 0x0"
        )

        // tod.w(Landroid/app/Activity;)V, index 0: never show the promotion screen.
        PromoScreenFingerprint.method.addInstructions(
            0,
            "return-void"
        )

        // TipsArea.d(Z)V, index 0: no-op the tips/promotion area.
        TipsAreaFingerprint.method.addInstructions(
            0,
            "return-void"
        )

        // PrefMenuActivity.s()V, index 24: force the promo config flag read to false.
        PrefMenuPromoFingerprint.method.replaceInstruction(
            24,
            "const/4 v0, 0x0"
        )

        // i1b.b()Z: report the seasonal promo as inactive.
        SeasonalPromoFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }
}

// ============================================================
// PRIVACY / TERMS
// ============================================================

@Suppress("unused")
val smartLauncherPrivacyPatch = patch(
    name = "Remove privacy gate",
    description = "Removes the first-run privacy/terms gate and enables the continue action.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SMART_LAUNCHER)

    execute {
        // bp2.<init>()V, index 3: seed the onboarding/privacy state with terms accepted.
        OnboardingInitFingerprint.method.replaceInstruction(
            3,
            "const/4 v2, 0x1"
        )

        // mo2.invoke()Ljava/lang/Object;, index 42: force the consent gate to the
        // accept/navigation path.
        ConsentGateFingerprint.method.replaceInstruction(
            42,
            "const/4 p0, 0x1"
        )

        // lw9.s(ZLl15;ZLr82;I)V, index 0: no-op the terms/privacy UI block.
        TermsUiFingerprint.method.addInstructions(
            0,
            "return-void"
        )
    }
}
