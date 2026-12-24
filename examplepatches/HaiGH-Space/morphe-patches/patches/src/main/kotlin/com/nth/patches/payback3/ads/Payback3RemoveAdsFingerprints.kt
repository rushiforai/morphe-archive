package com.nth.patches.payback3.ads

import app.morphe.patcher.Fingerprint

object Payback3AdsAllowedFingerprint : Fingerprint(
    definingClass = "Lnet/apex_designs/pb3/PaybackActivity;",
    name = "adsAllowed",
    returnType = "Z",
    parameters = listOf()
)

object Payback3ShowInterstitialFingerprint : Fingerprint(
    definingClass = "Lnet/apex_designs/pb3/PaybackActivity;",
    name = "reallyShowInterstitial",
    returnType = "V",
    parameters = listOf()
)

object Payback3RequestInterstitialFingerprint : Fingerprint(
    definingClass = "Lnet/apex_designs/pb3/PaybackActivity;",
    name = "requestNewAdMobInterstitial",
    returnType = "V",
    parameters = listOf()
)

object Payback3RequestRewardedFingerprint : Fingerprint(
    definingClass = "Lnet/apex_designs/pb3/PaybackActivity;",
    name = "requestNewAdMobRewarded",
    returnType = "V",
    parameters = listOf()
)

object Payback3UpdateAdAllowedFingerprint : Fingerprint(
    definingClass = "Lnet/apex_designs/pb3/PaybackActivity;",
    name = "updateAdAllowed",
    returnType = "V",
    parameters = listOf()
)
