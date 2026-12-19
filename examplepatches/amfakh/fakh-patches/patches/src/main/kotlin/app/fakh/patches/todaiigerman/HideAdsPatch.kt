/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.todaiigerman

import app.fakh.patches.shared.disableProviders
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * AdMob, AppLovin, Yandex Ads, and Meta Audience Network initialize via content providers before Application.onCreate.
 */
private val adSdkManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.disableProviders(
                "com.google.android.gms.ads.MobileAdsInitProvider",
                "com.applovin.sdk.AppLovinInitProvider",
                "com.yandex.mobile.ads.core.initializer.MobileAdsInitializeProvider",
                "com.facebook.ads.AudienceNetworkContentProvider",
            )
        }
    }
}

/**
 * MobileAdsState.d: starts a coroutine that calls MobileAds.initialize. R8 renames the class every release, so it is
 * the one in the admob package whose sibling method logs the "app_init_trace" Firebase trace.
 */
private object MobileAdsStateInitFingerprint : Fingerprint(
    name = "d",
    returnType = "V",
    parameters = listOf(),
    custom = { _, classDef ->
        classDef.type.startsWith("Lmobi/eup/easygerman/google/admob/") &&
            classDef.methods.any { sibling ->
                sibling.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "app_init_trace"
                } == true
            }
    },
)

/** AnalyticsApp: the method that sets AppLovinPrivacySettings consent flags on startup. R8 renames the method every release. */
private object AnalyticsAppLovinInitFingerprint : Fingerprint(
    definingClass = "Lmobi/eup/easygerman/google/admob/AnalyticsApp;",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = "Lcom/applovin/sdk/AppLovinPrivacySettings;", name = "setHasUserConsent")),
)

/** AdsInterval.g: preloads an interstitial ad. */
private object AdsIntervalPreloadFingerprint : Fingerprint(
    definingClass = "Lmobi/eup/easygerman/google/admob/d;",
    name = "g",
    returnType = "V",
    parameters = listOf(),
)

/** AdsReward.i: preloads a rewarded ad. */
private object AdsRewardPreloadFingerprint : Fingerprint(
    definingClass = "Lmobi/eup/easygerman/google/admob/f;",
    name = "i",
    returnType = "V",
    parameters = listOf(),
)

/** Ad removal that the Premium unlock pulls in: Premium alone leaves the ad SDKs initialized and preloading. */
internal val hideAdsPatch = patch {
    dependsOn(adSdkManifestPatch)

    execute {
        MobileAdsStateInitFingerprint.method.addInstructions(0, "return-void")
        AnalyticsAppLovinInitFingerprint.method.addInstructions(0, "return-void")

        AdsIntervalPreloadFingerprint.method.addInstructions(0, "return-void")
        AdsRewardPreloadFingerprint.method.addInstructions(0, "return-void")
    }
}
