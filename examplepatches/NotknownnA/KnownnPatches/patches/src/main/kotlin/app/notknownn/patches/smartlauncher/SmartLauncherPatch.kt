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
        // o69.b()Z: report the purchasable item as active.
        // Full-body replacement; index 0 is the first instruction in the pristine method.
        PremiumActiveFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        // bt9.b()Lys9;: always build Lys9(true, true).
        PurchaseStateFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Lys9;
                const/4 v1, 0x1
                invoke-direct {v0, v1, v1}, Lys9;-><init>(ZZ)V
                return-object v0
            """
        )

        // zs9.invokeSuspend(...): always return a Lys9(true, true).
        PurchaseStateCoroutineFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Lys9;
                const/4 v1, 0x1
                invoke-direct {v0, v1, v1}, Lys9;-><init>(ZZ)V
                return-object v0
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

        // hf4.d(Z)V, index 0: force the Crashlytics collection flag to false.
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
    description = "Spoofs the certificate hash and disables the anti-tamper System.exit kill switch.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SMART_LAUNCHER)

    execute {
        // mx.invokeSuspend(...), index 1250: spoof the release certificate SHA-1 with the
        // debug certificate.
        SignatureCheckFingerprint.method.replaceInstruction(
            1250,
            "const-string v8, \"D7808AC25486C952278A089D2104C648C7FEC3DB\""
        )
        // mx.invokeSuspend(...), index 1262: neutralize System.exit(I)V.
        SignatureCheckFingerprint.method.replaceInstruction(
            1262,
            "nop"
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
        // PrefMenuActivity.o()V, index 24: force the Lur9;->w promo flag to false.
        PrefMenuPromoFingerprint.method.replaceInstruction(
            24,
            "const/4 v0, 0x0"
        )

        // TipsArea.d(Z)V, index 0: no-op the tips/promotion area.
        TipsAreaFingerprint.method.addInstructions(
            0,
            "return-void"
        )

        // vrb.G()Z, index 7: force the Lur9;->f promo flag to false.
        PromoGateFingerprint.method.replaceInstruction(
            7,
            "const/4 v0, 0x0"
        )

        // vrb.C(Landroid/app/Activity;)V, index 0: never show the promotion screen.
        PromoScreenFingerprint.method.addInstructions(
            0,
            "return-void"
        )

        // HomeScreen.onResume()V, index 185: force the Lur9;->x flag to false so the
        // LeavingPremiumActivity intent is skipped.
        HomeScreenPromoFingerprint.method.replaceInstruction(
            185,
            "const/4 v0, 0x0"
        )

        // pj8.h(Lur9;)Z, index 0: force the Lur9;->k promo flag to false.
        PromoEligibilityFingerprint.method.replaceInstruction(
            0,
            "const/4 p0, 0x0"
        )

        // b8a.a()Lu7a;, index 7: force the Lur9;->k promo flag to false.
        PromoListFingerprint.method.replaceInstruction(
            7,
            "const/4 v0, 0x0"
        )

        // ku8.e()V: drop the two promo rows from the preferences menu.
        // Index 194 = the premium-features row add; index 243 = the review row add.
        MenuRowsFingerprint.method.replaceInstruction(194, "nop")
        MenuRowsFingerprint.method.replaceInstruction(243, "nop")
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
        // ql2.<init>()V, index 3: seed the P12 state with termsAcceptance = true,
        // i.e. Lpl2;<init>(true, true, true, true).
        Pl2InitFingerprint.method.replaceInstruction(
            3,
            "const/4 v2, 0x1"
        )

        // al2.invoke()Ljava/lang/Object;, index 42: force the consent gate to the
        // accept/navigation path.
        ConsentGateFingerprint.method.replaceInstruction(
            42,
            "const/4 p0, 0x1"
        )

        // jdd.s(...): the UI should treat the terms as accepted and the terms block
        // container must not be emitted.
        // Index 189 = 'iget-boolean v3, v0, Lpl2;->d:Z' (terms read).
        // Index 207 = 'invoke-static {v3, ...}, Ljdd;->v(...)' (terms container call).
        TermsUiFingerprint.method.replaceInstruction(
            189,
            "const/4 v3, 0x1"
        )
        TermsUiFingerprint.method.replaceInstruction(
            207,
            "nop"
        )

        // jdd.v(ZLku4;ZLa62;I)V: remove the terms/privacy text and the checkbox calls.
        // Index 313 = 'invoke-static {v1, ...}, Lql8;->a(...)' (text).
        // Index 333 = 'invoke-static/range {v0 .. v5}, Lof;->a(...)' (checkbox).
        TermsContainerFingerprint.method.replaceInstruction(313, "nop")
        TermsContainerFingerprint.method.replaceInstruction(333, "nop")

        // jdd.i(...), index 273: force the continue button state boolean to true.
        ContinueButtonFingerprint.method.replaceInstruction(
            273,
            "const/4 v2, 0x1"
        )
    }
}
