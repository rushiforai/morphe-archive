/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.spotistats

import app.fakh.patches.shared.disableProviders
import app.fakh.patches.spotistats.shared.Constants.COMPATIBILITY_SPOTISTATS
import app.fakh.patches.spotistats.shared.DartAot
import app.fakh.patches.spotistats.shared.exact
import app.fakh.patches.spotistats.shared.free
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private const val NOP = 0xD503201F.toInt()

/**
 * `EntitlementRepository.showAds`: `if (isPlus) return false`, else true or the user's own ads switch. Most screens ask it
 * before they add an ad slot. Without the branch it always returns false.
 */
private val SHOW_ADS = listOf(
    exact("b842b001"),
    exact("8b1c8021"),
    exact("b8427022"), // r2 = isPlus
    exact("8b1c8042"),
    free("372000a2", 0xFFF8001F), // tbnz w2, #4: not Plus
    exact("9100c2c0"), // r0 = false
    exact("aa1d03ef"),
    exact("a8c179fd"),
    exact("d65f03c0"), // ret
    exact("b8423001"),
)

/** `AdPlacementWidget.build`, the widget behind every ad slot. It returns the new or the legacy ad widget. */
private val AD_PLACEMENT_BUILD = listOf(
    free("94000018", 0xFC000000), // useNewAdWidgets()
    free("37200100", 0xFFF8001F),
    exact("f85f83a0"),
    free("94000012", 0xFC000000), // _NewAdPlacementWidget()
    exact("aa0003e1"),
    exact("f85f83a0"),
    exact("b800b020"),
    exact("aa0103e0"),
    exact("14000005"), // b to the return
    exact("f85f83a0"),
    free("94000008", 0xFC000000), // _LegacyAdPlacementWidget()
    exact("f85f83a1"),
    exact("b800b001"),
    exact("aa1d03ef"), // return r0
    exact("a8c179fd"),
    exact("d65f03c0"),
)

/** Replaces the start of [AD_PLACEMENT_BUILD] with `return const SizedBox.shrink()`. */
private val RETURN_EMPTY_BOX = intArrayOf(
    0x91402760.toInt(), // add x0, x27, #9, lsl #12
    0xF9404400.toInt(), // ldr x0, [x0, #0x88]: the 0 x 0 SizedBox the app shows in place of a slot it hides
    0x1400000B, // b to the return
)

/** `AdsService.initialize`: `if (initialized) return`. Without the branch it returns before it starts AdMob and AppLovin. */
private val ADS_INITIALIZE = listOf(
    free("97e1515a", 0xFC000000),
    exact("f9403f40"),
    free("f9665000", 0xFFC003FF), // r0 = initialized
    free("37200060", 0xFFF8001F), // tbnz w0, #4: not initialized
    exact("aa1603e0"), // return null
    free("17e15022", 0xFC000000),
    exact("910082c2"),
)

/** The end of `checkAdsConsent`, which asks Google for the ad consent form. */
private val REQUEST_AD_CONSENT = listOf(
    exact("f85f03a1"),
    exact("f85e03a2"),
    exact("f85e83a3"),
    exact("aa0003e5"),
    free("94000005", 0xFC000000), // requestConsentInfoUpdate()
    exact("aa1603e0"), // return null
    free("17e16517", 0xFC000000),
)

/**
 * Ad SDKs that start from a content provider before `Application.onCreate`. The Dart side never asks for an ad, so none
 * of them has a reason to run.
 */
private val AD_SDK_PROVIDERS = arrayOf(
    "com.google.android.gms.ads.MobileAdsInitProvider",
    "com.facebook.ads.AudienceNetworkContentProvider",
    "com.applovin.sdk.AppLovinInitProvider",
    "com.ironsource.lifecycle.IronsourceLifecycleProvider",
    "com.ironsource.lifecycle.LevelPlayActivityLifecycleProvider",
    "io.bidmachine.BidMachineInitProvider",
    "com.vungle.ads.VungleProvider",
    "sg.bigo.ads.controller.provider.BigoAdsProvider",
    "com.mbridge.msdk.config.component.status.MBComponentLifecycleProvider",
)

private const val UNITY_INITIALIZER = "com.unity3d.services.core.configuration.AdsSdkInitializer"

private val adSdksManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.disableProviders(*AD_SDK_PROVIDERS)

            // Unity Ads starts through androidx.startup; only its entry goes, the provider also hosts WorkManager.
            val entries = manifest.getElementsByTagName("meta-data")
            val unity = (0 until entries.length).map { entries.item(it) as Element }
                .filter { it.getAttribute("android:name") == UNITY_INITIALIZER }
            if (unity.size != 1) throw PatchException("Expected 1 Unity Ads startup entry, found ${unity.size}")
            unity.single().let { it.parentNode.removeChild(it) }
        }
    }
}

@Suppress("unused")
val spotistatsHideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes the banner, native and app open ads, and the ad SDKs never start.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTISTATS)
    category("Ads")
    dependsOn(adSdksManifestPatch)

    execute {
        DartAot.edit { library ->
            library.write(library.single(SHOW_ADS, "showAds check") + 4 * 4, NOP)
            library.write(library.single(ADS_INITIALIZE, "ad SDK start") + 3 * 4, NOP)
            library.write(library.single(REQUEST_AD_CONSENT, "ad consent request") + 4 * 4, NOP)

            val build = library.single(AD_PLACEMENT_BUILD, "ad slot widget")
            RETURN_EMPTY_BOX.forEachIndexed { index, instruction -> library.write(build + index * 4, instruction) }
        }
    }
}
