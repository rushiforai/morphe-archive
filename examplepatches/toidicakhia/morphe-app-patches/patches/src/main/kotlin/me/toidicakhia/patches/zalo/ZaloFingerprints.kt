package me.toidicakhia.patches.zalo

import app.morphe.patcher.Fingerprint

/**
 * Zalo's Java root check used for the "Device is rooted" prompt, the
 * jailbroken analytics flag and Crashlytics custom keys. It checks
 * ro.build.tags, common su paths and `which su`.
 */
internal object ZaloRootCheckFingerprint : Fingerprint(
    definingClass = "Lj830;",
    name = "b",
    parameters = emptyList(),
    returnType = "Z",
)

/**
 * `FirebaseCrashlytics.setCrashlyticsCollectionEnabled(boolean)` called by
 * Zalo's jp6 startup helper to turn collection back on after the manifest
 * sets firebase_crashlytics_collection_enabled=false.
 */
internal object ZaloCrashlyticsCollectionToggleFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
    name = "setCrashlyticsCollectionEnabled",
    parameters = listOf("Z"),
    returnType = "V",
)

/**
 * MainTabView.m5(int) builds the dialogs requested by Z5/Z5(int). Case 5 is
 * the blocking "please update to continue" dialog shown when the server's
 * force_ver list contains this build's version code.
 */
internal object ZaloForceUpdateDialogFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;",
    name = "m5",
    parameters = listOf("I"),
    returnType = "Lfw7;",
)
