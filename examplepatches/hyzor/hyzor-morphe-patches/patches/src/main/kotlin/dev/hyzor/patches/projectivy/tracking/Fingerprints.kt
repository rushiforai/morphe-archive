/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Additional terms under GPLv3 section 7:
 * - You must preserve reasonable legal notices and author attributions in this file.
 * - Modified versions must not misrepresent the origin of this file.
 *
 * Ported from hxreborn/revanced-patches:
 * https://gitlab.com/hxreborn/revanced-patches/-/commit/ea27afb265862656079dea62697b42032a4704a3
 * (patches/src/main/kotlin/app/revanced/patches/projectivy/misc/tracking/Fingerprints.kt),
 * via nl-morphe-patches (https://gitlab.com/johninnld/nl-morphe-patches), re-resolved and
 * verified against the Projectivy Launcher 4.74 GitHub APK (versionCode 101).
 */

package dev.hyzor.patches.projectivy.tracking

import app.morphe.patcher.Fingerprint

/**
 * `PTUtils.e(String, String, String)V` — the app's only analytics helper, the one
 * `FirebaseAnalytics.logEvent(...)` caller.
 *
 * `item_category` alone also appears in a Firebase constants `<clinit>` (the GA4 parameter-name
 * table), so the defining class is pinned. The three `String` parameters are what every call site
 * passes (event name, category, an extra `cp1` field); the `V` return type keeps the match off the
 * constants table even if it moved into another class.
 */
internal object AnalyticsEventFingerprint : Fingerprint(
    definingClass = "Lcom/spocky/projengmenu/utils/PTUtils;",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
    strings = listOf("item_category"),
)

/**
 * `FirebasePerformance`'s enable setter, `(Z)V` — in 4.74 it logs
 * "Firebase Performance is Enabled" / "Firebase Performance is Disabled" after applying the
 * Remote Config value. Returning early keeps the SDK's performance collection at its
 * not-configured state without touching the rest of the SDK.
 */
internal object FirebaseConfigFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("Firebase Performance is Enabled"),
)

/**
 * `AdvertisingIdClient.c()V` (GMS) — binds to the Play services advertising-ID service, the first
 * step of every Google Advertising ID lookup. Returning before the `Intent` is built means the
 * app never learns the ID.
 */
internal object AdvertisingIdClientConnectFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("com.google.android.gms.ads.identifier.service.START"),
)

/**
 * The Firebase Installations URL builder `a(String)URL`:
 * `new URL("https://firebaseinstallations.googleapis.com/v1/".concat(path))`.
 *
 * The `URL` return type is what keeps this match off the many string-only call sites; the patch
 * replaces the literal so the request cannot be built.
 */
internal object FirebaseInstallationsUrlFingerprint : Fingerprint(
    returnType = "Ljava/net/URL;",
    strings = listOf("https://firebaseinstallations.googleapis.com/v1/"),
)

/**
 * Crashlytics' settings request builder `a()URL`:
 * `https://firebase-settings.crashlytics.com/spi/v2/platforms/android/gmp/<appId>/settings`.
 *
 * The same literal also appears in the Crashlytics registrar, but that method returns `Object`
 * (it is a coroutine body), so the `URL` return type excludes it.
 */
internal object CrashlyticsSettingsUrlFingerprint : Fingerprint(
    returnType = "Ljava/net/URL;",
    strings = listOf("firebase-settings.crashlytics.com"),
)
