package com.nth.patches.gaminik.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Fingerprints matching Pro, Premium, login, and entitlement check methods in Gaminik.
 */
object GaminikLoginCheckFingerprint : Fingerprint(
    definingClass = "Llv4;",
    name = "OooOOO0",
    returnType = "Z",
    parameters = emptyList()
)

object GaminikEntitlementCheckFingerprint : Fingerprint(
    definingClass = "Llv4;",
    name = "OooOOo",
    returnType = "Z",
    parameters = emptyList()
)

object GaminikProCheckFingerprint : Fingerprint(
    definingClass = "Llv4;",
    name = "OooOOOo",
    returnType = "Z",
    parameters = emptyList()
)

object GaminikPremiumCheckFingerprint : Fingerprint(
    definingClass = "Llv4;",
    name = "OooOOOO",
    returnType = "Z",
    parameters = emptyList()
)

object GaminikPointsTrialCheckFingerprint : Fingerprint(
    definingClass = "Llv4;",
    name = "OooOOO",
    returnType = "Z",
    parameters = emptyList()
)

object GaminikProCheck2Fingerprint : Fingerprint(
    definingClass = "Llv4;",
    name = "OooOOo0",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching ut4.OooOoo()Lxb4; (subscription period).
 */
object GaminikSubPeriodFingerprint : Fingerprint(
    definingClass = "Lut4;",
    name = "OooOoo",
    returnType = "Lxb4;",
    parameters = emptyList()
)

/**
 * Fingerprint matching ut4.OooOOo()LoO0Ooooo; (account level).
 */
object GaminikAccountLevelFingerprint : Fingerprint(
    definingClass = "Lut4;",
    name = "OooOOo",
    returnType = "LoO0Ooooo;",
    parameters = emptyList()
)

/**
 * Fingerprint matching tm.OooOOoo()LoO0Ooooo; (cached account level in LiveData/tm).
 */
object GaminikTmLevelFingerprint : Fingerprint(
    definingClass = "Ltm;",
    name = "OooOOoo",
    returnType = "Ljava/lang/Object;",
    parameters = emptyList()
)

/**
 * Fingerprint matching ut4.OooOoo0()J (subscription end timestamp).
 */
object GaminikSubEndTimeFingerprint : Fingerprint(
    definingClass = "Lut4;",
    name = "OooOoo0",
    returnType = "J",
    parameters = emptyList()
)

/**
 * Fingerprint matching lv4.OooO0OO(LoO0Ooooo;)V (entitlement level setter).
 */
object GaminikEntitlementSetterFingerprint : Fingerprint(
    definingClass = "Llv4;",
    name = "OooO0OO",
    returnType = "V",
    parameters = listOf("LoO0Ooooo;")
)

/**
 * Fingerprint matching pf4.OooO0Oo(ZZ)Z (translation guard method).
 * Anchored by unique log string "checkRemainingIsEnough false, isFromFloating:".
 */
object GaminikTransGuardFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Z", "Z"),
    strings = listOf("checkRemainingIsEnough false, isFromFloating:")
)

/**
 * Fingerprint matching xk1.OooO0OO(Z)Z (AI & TransAgent mode guard method).
 */
object GaminikAiTransGuardFingerprint : Fingerprint(
    definingClass = "Lxk1;",
    name = "OooO0OO",
    returnType = "Z",
    parameters = listOf("Z")
)
