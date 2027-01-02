/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0,
 * re-resolved for Yahoo Finance 26.25.1 (versionCode 1360107857).
 */

package dev.hyzor.patches.yahoofinance.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.yahoo.mobile.client.android.finance"

    /** The Java extension folded into the patched app by [EXTENSION_FILE]. */
    const val EXTENSION_FILE = "extensions/yahoofinance.mpe"

    /** `FinanceFlags`: the feature flags each patch turns off. */
    const val FINANCE_FLAGS = "Ldev/hyzor/extension/yahoofinance/FinanceFlags;"

    /** `ArticleCleanup`: injects the article WebView scripts. */
    const val ARTICLE_CLEANUP = "Ldev/hyzor/extension/yahoofinance/ArticleCleanup;"

    /** `TrackerBlocker`: the network host blocklist. */
    const val TRACKER_BLOCKER = "Ldev/hyzor/extension/yahoofinance/TrackerBlocker;"

    // Shared app package anchors used by several patches.
    const val FINANCE = "Lcom/yahoo/mobile/client/android/finance/"
    const val ACCOUNT_COMPOSE = "${FINANCE}account/v2/compose/"
    const val ONBOARDING_V2 = "${FINANCE}home/onboarding/v2/"
    const val INCEPTION_ONBOARDING = "${FINANCE}inception/onboarding/"
    const val SEARCH_USECASE = "${FINANCE}search/usecase/"
    const val PORTFOLIO_DOMAIN = "${FINANCE}portfolio/v2/domain/"
    const val ARBITER = "Lcom/yahoo/mobile/client/android/finance/onboarding/arbiter/c;"
    const val STEP = "Lcom/yahoo/mobile/client/android/finance/onboarding/arbiter/b;"
    const val STEP_ID = "Lcom/yahoo/mobile/client/android/finance/onboarding/arbiter/CampaignStepId;"
    const val COMPOSER = "Landroidx/compose/runtime/"
    const val MODIFIER = "Landroidx/compose/ui/"
    const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
    const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"

    /**
     * The tested artifact is the APKMirror APKM for 26.25.1 (versionCode 1360107857,
     * minSdk 29, arm64-v8a, 480-640dpi, 10 splits).
     */
    val YAHOO_FINANCE = Compatibility(
        name = "Yahoo Finance",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x6001D2,

        targets = listOf(
            AppTarget(version = "26.25.1", versionCode = 1360107857, minSdk = 29),
        ),
    )
}
