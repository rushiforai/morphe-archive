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
        // zi9.b()Z: report the purchasable item as active.
        // Full-body replacement; index 0 is the first instruction in the pristine method.
        PremiumActiveFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        // d5a.<init>(ZZ)V: force both license status booleans to true.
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

        // wo4.d(Z)V, index 0: force the Crashlytics collection flag to false.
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
        // ie8.l([B)Ljava/lang/String;, index 0: return the release certificate SHA-1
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
    description = "Removes promotion rows, rating/survey prompts and the tips area.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SMART_LAUNCHER)

    execute {
        // z3a.<init>(...), index 0: clamp the remote-config promo flags to false
        // (p6, p12, p13, p26, p27 = fields f, j, k, x, y).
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

        // gw4.L()Z, index 7: force the rating-activity flag read (Lz3a;->f:Z) to false.
        PromoGateFingerprint.method.replaceInstruction(
            7,
            "const/4 v0, 0x0"
        )

        // gw4.A(Landroid/app/Activity;)V, index 0: never open the rating/promo screen.
        PromoScreenFingerprint.method.addInstructions(
            0,
            "return-void"
        )

        // TipsArea.d(Z)V, index 0: no-op the tips/promotion area.
        TipsAreaFingerprint.method.addInstructions(
            0,
            "return-void"
        )

        // PrefMenuActivity.s()V, index 24: force the promo config flag read (Lz3a;->x:Z) to false.
        PrefMenuPromoFingerprint.method.replaceInstruction(
            24,
            "const/4 v0, 0x0"
        )

        // k6b.b()Z: report the seasonal promo as inactive.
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
    description = "Removes the first-run privacy/terms gate (terms pre-accepted and Continue enabled) while keeping the terms text and checkbox visible in onboarding.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SMART_LAUNCHER)

    execute {
        // ir2.<init>()V, index 3: seed the onboarding state (new hr2(true, true, true, false))
        // with terms accepted.
        OnboardingInitFingerprint.method.replaceInstruction(
            3,
            "const/4 v2, 0x1"
        )

        // tq2.invoke()Ljava/lang/Object;, index 42: force the consent gate
        // (iget-boolean p0, p0, Lhr2;->d:Z) to the accept/navigation path.
        ConsentGateFingerprint.method.replaceInstruction(
            42,
            "const/4 p0, 0x1"
        )

        // NOTE: the terms/privacy composable is intentionally NOT patched so users can still
        // read the Terms of Service and Privacy Policy in onboarding.
    }
}

// ============================================================
// DUAL LIGHT / DARK WALLPAPER
// ============================================================
//
// Target: Smart Launcher 6.6 build 034 (versionCode 660340) ONLY. The logic lives in the
// extension DEX (app.notknownn.extension.smartlauncher.DualWallpaper), merged via extendWith:
//
//   onApplied(Context, Bitmap, int)         saves the wallpaper the app is applying into the
//                                           light/dark slot of the current uiMode
//   onConfigurationChanged(Context, Config) re-applies the slot of the new mode on a night flip
//   onProcessStart(Context)                 catches a flip that happened while the process was dead
//   attachUi(Activity)                      adds the elevated switch card + reload button in
//                                           WallpaperSelectorActivity (label + button, 150px band
//                                           grown by the button height, centred below the status bar)
//
// The slots live in files/dual_wallpaper/{light,dark}.jpg and prefs/mod_dual_wallpaper.xml.
// The extension UI texts are localized (Spanish when the app's resource locale is any es-*,
// English otherwise). Verified manually on the rooted SM-A525F (6.6 build 034).
@Suppress("unused")
val smartLauncherDualWallpaperPatch = patch(
    name = "Dual light/dark wallpaper",
    description = "Adds a switch under Wallpaper: the wallpaper chosen in light or dark mode is saved for that mode and re-applied when the system theme flips. Includes a reload button to fetch the wallpaper list again.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SMART_LAUNCHER)

    // Built by the extensions/extension module and merged before execute() runs.
    extendWith("extensions/extension.mpe")

    execute {
        // te0.invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;, instruction index 35: insert
        // right BEFORE
        //   invoke-static {v3}, Landroid/app/WallpaperManager;->getInstance(Landroid/content/Context;)Landroid/app/WallpaperManager;
        // At this point v3 = Context (idx 34: iget-object v3, v13, Lhuc;->a), v14 = Bitmap
        // (idx 17: check-cast v14, Landroid/graphics/Bitmap), v1 = Lztc enum (idx 13-14;
        // Lztc.a: 1 HomeScreen, 2 LockScreen, 3 Both) and v12 is a free scratch register
        // (.locals 22; next write is `new-instance v12` at idx 69, never read before that).
        //
        // NOTE: Morphe addInstructions indices count only real instructions (labels and
        // .line/.local directives are excluded). Do NOT use the label-inclusive numbering some
        // smali tools print: an off-by-N insert after WallpaperManager.getInstance +
        // move-result-object v3 clobbers v3 (verifier expects Context -> VerifyError).
        WallpaperApplyCoroutineFingerprint.method.addInstructions(
            35,
            """
                iget v12, v1, Lztc;->a:I
                invoke-static {v3, v14, v12}, Lapp/notknownn/extension/smartlauncher/DualWallpaper;->onApplied(Landroid/content/Context;Landroid/graphics/Bitmap;I)V
            """
        )

        // App.onConfigurationChanged(Landroid/content/res/Configuration;)V, index 0.
        AppConfigurationChangedFingerprint.method.addInstructions(
            0,
            "invoke-static {p0, p1}, Lapp/notknownn/extension/smartlauncher/DualWallpaper;->onConfigurationChanged(Landroid/content/Context;Landroid/content/res/Configuration;)V"
        )

        // App.onCreate()V, index 1 (right after `move-object/from16 v0, p0`): v0 holds the App
        // (a Context). Using v0 avoids p0 = v19 (.locals 19) and the 4-bit invoke limit.
        AppCreateFingerprint.method.addInstructions(
            1,
            "invoke-static {v0}, Lapp/notknownn/extension/smartlauncher/DualWallpaper;->onProcessStart(Landroid/content/Context;)V"
        )

        // WallpaperSelectorActivity.onResume()V, index 0.
        WallpaperSelectorResumeFingerprint.method.addInstructions(
            0,
            "invoke-static {p0}, Lapp/notknownn/extension/smartlauncher/DualWallpaper;->attachUi(Landroid/app/Activity;)V"
        )
    }
}

// ============================================================
// APP PAGE: NO CATEGORY BAR BY DEFAULT (OPT-IN)
// ============================================================
//
// Opt-in (default = false): keeps Smart Launcher's auto app sorting from turning the category
// bar on by itself. The "enableCategory" pref (Lf59->O:La59) already defaults to false in code,
// but the first-run auto-sorting flow flips it to true via ss3.J(Lai3;)V, whose EnableCategories
// branch (:pswitch_7, enum ordinal 1) writes Boolean.TRUE. Swapping that argument to
// Boolean.FALSE leaves a fresh install on the plain "All apps" app page, sorted "By name"
// (drawerOrder default 0) — i.e. exactly the app page an install has after the category bar is
// switched off.
//
// The manual controls are untouched: the "Category bar" switch and the "Sorting" row in the
// 3-dots/settings panel write the prefs directly, not through ss3.J, so they still work.
@Suppress("unused")
val smartLauncherNoCategoryBarPatch = patch(
    name = "No category bar by default",
    description = "Opt-in: stops auto app sorting from enabling the category bar on a fresh install, so the app page stays the plain 'All apps' list sorted by name. The manual Category bar and Sorting settings still work.",
    default = false
) {
    compatibleWith(COMPATIBILITY_SMART_LAUNCHER)

    execute {
        // ss3.J(Lai3;)V, instruction index 87 (labels excluded): EnableCategories branch.
        //   86: sget-object p0, Lf59;->O:La59;                       // enableCategory pref
        //   87: sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;   <- replaced
        //   88: invoke-virtual {p0, p1}, Lbk6;->set(Ljava/lang/Object;)V
        //   89: return-void
        CategoryAutoEnableFingerprint.method.replaceInstruction(
            87,
            "sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"
        )
    }
}
