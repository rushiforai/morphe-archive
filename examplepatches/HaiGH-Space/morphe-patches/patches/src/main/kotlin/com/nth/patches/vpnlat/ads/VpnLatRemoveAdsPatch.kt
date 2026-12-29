/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.vpnlat.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.shared.misc.pairip.vmintegrity.bypassPairipIntegrityPatch
import com.nth.patches.vpnlat.shared.VpnLatConstants.COMPATIBILITY_VPN_LAT

@Suppress("unused")
val vpnLatRemoveAdsPatch = patch(
    name = "Remove Ads",
    description = "Removes ads and bypasses PairIP integrity protection in VPN.lat.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VPN_LAT)
    dependsOn(bypassPairipIntegrityPatch)

    execute {
        // 1. Prevent AdMob interstitial ads from showing or loading
        try {
            VpnLatInterstitialAdShowFingerprint.method.returnEarly()
        } catch (_: Throwable) {
        }

        try {
            VpnLatInterstitialAdLoadFingerprint.method.returnEarly()
        } catch (_: Throwable) {
        }

        // 2. Prevent banner & native ads from loading
        try {
            VpnLatBaseAdViewLoadAdFingerprint.method.returnEarly()
        } catch (_: Throwable) {
        }

        try {
            VpnLatAdLoaderLoadAdFingerprint.method.returnEarly()
        } catch (_: Throwable) {
        }
    }
}
