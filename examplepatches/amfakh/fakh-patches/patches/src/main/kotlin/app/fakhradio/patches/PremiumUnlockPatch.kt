/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakhradio.patches

import app.fakhradio.patches.shared.Constants.COMPATIBILITY_RADIO_ID
import app.fakhradio.patches.shared.disableComponents
import app.fakhradio.patches.shared.disableProviders
import app.fakhradio.patches.shared.references
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import org.w3c.dom.Element

/**
 * Every premium check in the app (ads manager, mini player EQ button, paywall) funnels through one getter of the app
 * unlock repository:
 *
 * ```
 * boolean G() { return prefs.getBoolean(R.string.pref_key_other_did_buy_inapp, false); }
 * ```
 *
 * R8 renames the class and the method, but the preference key is a string resource, so the getter is the one `()Z`
 * method that reads it. The billing code writes `true` after a purchase and `false` when nothing is owned.
 */
private val isUnlockedFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(resourceLiteral(ResourceType.STRING, "pref_key_other_did_buy_inapp")),
)

/**
 * The ad manager's `c(Activity)`, run when the main or player screen starts. It initializes IronSource AdQuality and
 * every ad network, with no premium check. With premium every display path already checks the unlock, so skipping the
 * method only drops the SDK init.
 */
private val initAdNetworksFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    custom = { method, _ -> method.references("Lcom/ironsource/adqualitysdk/sdk/IronSourceAdQuality;->getInstance") },
)

/** Magnite's own start, which its internals trigger after the manifest provider is gone. */
private val initMagniteFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf("Magnite SDK initialized, version "),
)

/** Starts the AppHarbr ad verification SDK when the remote config flag `ENABLE_APPHARBR` is on. */
private val initAppHarbrFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("ENABLE_APPHARBR"),
)

/** Ad SDK entries of the `androidx.startup` provider. */
private val STARTUP_AD_INITIALIZERS = setOf(
    "com.unity3d.services.core.configuration.AdsSdkInitializer",
    "io.cloudx.sdk.CloudXStartupInitializer",
)

/** Ad SDKs that start themselves from a content provider before `Application.onCreate`. */
private val adSdksManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.disableProviders(
                "com.google.android.gms.ads.MobileAdsInitProvider",
                "io.bidmachine.BidMachineInitProvider",
                "com.magnite.sdk.adsbase.MagniteInitProvider",
                "com.mobilefuse.sdk.MobileFuseSdkInitProvider",
                "com.applovin.sdk.AppLovinInitProvider",
                "com.vungle.ads.VungleProvider",
                "com.facebook.ads.AudienceNetworkContentProvider",
                "com.mbridge.msdk.config.component.status.MBComponentLifecycleProvider",
                "com.smaato.sdk.core.lifecycle.ProcessLifecycleOwnerInitializer",
                "sg.bigo.ads.controller.provider.BigoAdsProvider",
            )
            // Magnite also starts from its boot receiver, which Android delivers at process start.
            manifest.disableComponents(
                "receiver",
                "com.magnite.sdk.adsbase.remoteconfig.BootCompleteListener",
                "com.mbridge.msdk.foundation.same.broadcast.NetWorkChangeReceiver",
            )
            manifest.disableComponents(
                "service",
                "com.magnite.sdk.cachedservice.BackgroundService",
                "com.magnite.sdk.jobs.SchedulerService",
            )
            // Unity and CloudX run through androidx.startup, which also hosts WorkManager
            // and lifecycle, so only their initializer entries go.
            val metaData = manifest.getElementsByTagName("meta-data")
            (0 until metaData.length).map { metaData.item(it) as Element }
                .filter { it.getAttribute("android:name") in STARTUP_AD_INITIALIZERS }
                .forEach { it.parentNode.removeChild(it) }
        }
    }
}

@Suppress("unused")
val premiumUnlockPatch = patch(
    name = "Premium unlock",
    description = "Unlocks premium (no ads, music equalizer) and keeps the ad networks from starting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RADIO_ID)
    category("Premium")
    dependsOn(adSdksManifestPatch)

    execute {
        isUnlockedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
        listOf(initAdNetworksFingerprint, initAppHarbrFingerprint, initMagniteFingerprint).forEach {
            it.method.addInstructions(0, "return-void")
        }

        // Every adapter, mediation layer and ad verification SDK starts AdMob through `MobileAds.initialize`, which in
        // turn starts the mediated networks (AppLovin, Moloco, InMobi and the rest). It is the one call they share.
        mutableClassDefBy("Lcom/google/android/gms/ads/MobileAds;").methods
            .filter { it.name == "initialize" }
            .ifEmpty { throw PatchException("MobileAds.initialize not found") }
            .forEach { it.addInstructions(0, "return-void") }

        // XMediator is the app's own mediation: it starts CloudX, Magnite and Bigo without going through AdMob.
        mapOf(
            "Lcom/x3mads/android/xmediator/core/api/XMediatorAds;" to "startWith",
            "Lio/cloudx/sdk/CloudX;" to "initialize",
            "Lio/cloudx/sdk/internal/CXSdk;" to "initialize",
            "Lsg/bigo/ads/BigoAdSdk;" to "initialize",
        ).forEach { (type, name) ->
            mutableClassDefBy(type).methods
                .filter { it.name == name && it.returnType == "V" }
                .ifEmpty { throw PatchException("$type $name not found") }
                .forEach { it.addInstructions(0, "return-void") }
        }
    }
}
