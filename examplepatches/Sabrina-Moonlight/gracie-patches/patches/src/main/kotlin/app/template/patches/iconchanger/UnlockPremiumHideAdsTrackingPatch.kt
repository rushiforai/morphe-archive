package app.template.patches.iconchanger

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.firebase.spoofFirebaseCertHashPatch
import app.template.patches.shared.installer.spoofInstallSourcePatch
import app.template.patches.shared.signature.spoofSignatureVerificationPatch

private val ICON_CHANGER = Compatibility(
    name = "Icon Changer Themes",
    packageName = "com.eco.iconchanger.themes",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4CAF50,
    targets = listOf(AppTarget(version = "1.1.52")),
)

// --- Premium (is_user_pro) — confirmed smali 1.1.52 / vc 163 ---

/** Base activity: nt0.C()Z reads prefs "is_user_pro". */
private object IconChangerIsUserProFingerprint : Fingerprint(
    definingClass = "Lnt0;",
    name = "C",
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("is_user_pro"),
)

/** Static helper: hib.r(Context)Z also reads "is_user_pro" (ProView hide path). */
private object IconChangerHibIsUserProFingerprint : Fingerprint(
    definingClass = "Lhib;",
    name = "r",
    isStatic = true,
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("is_user_pro"),
)

/** Billing: my0.c(Purchase)Z — treat purchase as valid/owned. */
private object IconChangerPurchaseValidFingerprint : Fingerprint(
    definingClass = "Lmy0;",
    name = "c",
    returnType = "Z",
    parameters = listOf("Lcom/android/billingclient/api/Purchase;"),
)

// --- Ads UI ---

/** Banner loader CustomBannersView.j(Lun1;)V */
private object IconChangerCustomBannerLoadFingerprint : Fingerprint(
    definingClass = "Lcom/eco/iconchanger/theme/widget/views/CustomBannersView;",
    name = "j",
    returnType = "V",
    parameters = listOf("Lun1;"),
)

/** Banner path CustomBannersView.k(Lun1;)V */
private object IconChangerCustomBannerKFingerprint : Fingerprint(
    definingClass = "Lcom/eco/iconchanger/theme/widget/views/CustomBannersView;",
    name = "k",
    returnType = "V",
    parameters = listOf("Lun1;"),
)

/** Primary ctor — force GONE so layout reserves no space. */
private object IconChangerCustomBannerCtorFingerprint : Fingerprint(
    definingClass = "Lcom/eco/iconchanger/theme/widget/views/CustomBannersView;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

/** onMeasure — report zero height so list gaps collapse. */
private object IconChangerCustomBannerOnMeasureFingerprint : Fingerprint(
    definingClass = "Lcom/eco/iconchanger/theme/widget/views/CustomBannersView;",
    name = "onMeasure",
    returnType = "V",
    parameters = listOf("I", "I"),
)

/** Bind/load path l(Loc6;Z) — no-op. */
private object IconChangerCustomBannerBindFingerprint : Fingerprint(
    definingClass = "Lcom/eco/iconchanger/theme/widget/views/CustomBannersView;",
    name = "l",
    returnType = "V",
    parameters = listOf("Loc6;", "Z"),
)

private object IconChangerEcoInterstitialOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/eco/ads/interstitial/EcoInterstitialAdActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private object IconChangerEcoAppOpenOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/eco/ads/appopen/EcoAppOpenAdActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private object IconChangerEcoRewardOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/eco/ads/reward/EcoRewardActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private object IconChangerEcoRewardInterstitialOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/eco/ads/rewardinterstitial/EcoRewardInterstitialActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private object IconChangerEcoListAppOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/eco/ads/listapp/EcoListAppActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** Main paywall screen. */
private object IconChangerPaywallsOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/eco/iconchanger/theme/widget/screens/paywalls/PaywallsActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * Shared base for success/paywall theme screens (PaywallThemeSuccessActivity extends nh8).
 * Finishing here closes all nh8 subclasses that are paywall-style without a local onCreate.
 */
private object IconChangerNh8OnCreateFingerprint : Fingerprint(
    definingClass = "Lnh8;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

// --- Tracking ---

/** App analytics be3.a(String, Map) — drop. */
private object IconChangerAnalyticsLogFingerprint : Fingerprint(
    definingClass = "Lbe3;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
)

/** Synthetic be3.b(be3, String) — drop. */
private object IconChangerAnalyticsLogSimpleFingerprint : Fingerprint(
    definingClass = "Lbe3;",
    name = "b",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Lbe3;", "Ljava/lang/String;"),
)

/** TikTok Business SDK init with callback. */
private object IconChangerTikTokInitFingerprint : Fingerprint(
    definingClass = "Lcom/tiktok/TikTokBusinessSdk;",
    name = "initializeSdk",
    isStatic = true,
    returnType = "V",
    parameters = listOf(
        "Lcom/tiktok/TikTokBusinessSdk${'$'}TTConfig;",
        "Lcom/tiktok/TikTokBusinessSdk${'$'}TTInitCallback;",
    ),
)

/** TikTok Business SDK init without callback. */
private object IconChangerTikTokInitNoCbFingerprint : Fingerprint(
    definingClass = "Lcom/tiktok/TikTokBusinessSdk;",
    name = "initializeSdk",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Lcom/tiktok/TikTokBusinessSdk${'$'}TTConfig;"),
)

val unlockPremiumHideAdsTrackingPatch = bytecodePatch(
    name = "Unlock premium, hide ads and tracking",
    description = "Unlocks premium, removes ads and paywall screens, and disables analytics tracking.",
    default = true,
) {
    compatibleWith(ICON_CHANGER)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        // Premium gates — always pro
        IconChangerIsUserProFingerprint.method.returnEarly(true)
        IconChangerHibIsUserProFingerprint.method.returnEarly(true)
        runCatching { IconChangerPurchaseValidFingerprint.method.returnEarly(true) }

        // Banners — no load + collapse placeholder gap (no "Ad" empty strip)
        runCatching { IconChangerCustomBannerLoadFingerprint.method.returnEarly() }
        runCatching { IconChangerCustomBannerKFingerprint.method.returnEarly() }
        runCatching { IconChangerCustomBannerBindFingerprint.method.returnEarly() }
        runCatching {
            // End of ctor (.locals 0): clobber p1 for GONE (8). Safe after all setup.
            IconChangerCustomBannerCtorFingerprint.method.addInstructions(
                IconChangerCustomBannerCtorFingerprint.method.implementation!!.instructions.size - 1,
                """
                    const/16 p1, 0x8
                    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V
                """,
            )
        }
        runCatching {
            // Collapse space: zero measured size
            IconChangerCustomBannerOnMeasureFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    invoke-virtual {p0, v0, v0}, Landroid/view/View;->setMeasuredDimension(II)V
                    return-void
                """,
            )
        }

        // Full-screen ad + listapp + main paywall → finish immediately
        fun finishOnCreate(fp: Fingerprint) {
            runCatching {
                fp.method.addInstructions(
                    0,
                    """
                        invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                        return-void
                    """,
                )
            }
        }
        finishOnCreate(IconChangerEcoInterstitialOnCreateFingerprint)
        finishOnCreate(IconChangerEcoAppOpenOnCreateFingerprint)
        finishOnCreate(IconChangerEcoRewardOnCreateFingerprint)
        finishOnCreate(IconChangerEcoRewardInterstitialOnCreateFingerprint)
        finishOnCreate(IconChangerEcoListAppOnCreateFingerprint)
        finishOnCreate(IconChangerPaywallsOnCreateFingerprint)
        // nh8 base closes PaywallThemeSuccessActivity and similar without own onCreate
        finishOnCreate(IconChangerNh8OnCreateFingerprint)

        // Tracking off
        runCatching { IconChangerAnalyticsLogFingerprint.method.returnEarly() }
        runCatching { IconChangerAnalyticsLogSimpleFingerprint.method.returnEarly() }
        runCatching { IconChangerTikTokInitFingerprint.method.returnEarly() }
        runCatching { IconChangerTikTokInitNoCbFingerprint.method.returnEarly() }
    }
}
