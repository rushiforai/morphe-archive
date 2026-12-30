package at.libmatti.morphe.patches.sherlock

import app.morphe.patcher.Fingerprint

object SherlockAdsLoadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Lio/flutter/plugin/common/MethodCall;",
        $$"Lio/flutter/plugin/common/MethodChannel$Result;",
    ),
    strings = listOf(
        "adUnitId",
        "loadInterstitialAd",
        "loadAppOpenAd",
        "loadRewardedAd",
    ),
)