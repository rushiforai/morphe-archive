package app.template.patches.mydialog.trackers

import app.morphe.patcher.Fingerprint

/*
 * Tracker anchors for both native layouts.
 *
 * 18.6.5: CleverTap init flows through ActivityLifecycleCallback / CleverTapRnAPI /
 * CleverTapAPI.H2, every beacon URL starts at CtApi.h(Z); Facebook app events go
 * through AppEventQueue.h(..) with the SDK config fetched by
 * FetchedAppSettingsManager.i(..).
 *
 * 18.7.0: all of those classes are gone (renamed or stripped). CleverTap init is
 * `a/C4230qw.m(Context)` (called from MainApplication.onCreate; the returned
 * instance feeds the lifecycle registration and every push-click path), and every
 * CleverTap URL is built by `a/C4946vF.c(Z)` ("<domain>" + ["-spiky"] +
 * ".clevertap-prod.com"). The Facebook app-event uploader was removed upstream —
 * there is nothing left to neuter, and the absence is verified before skipping.
 */

// ── 18.6.5 ────────────────────────────────────────────────────────────────────

val CleverTapLifecycleInit = Fingerprint(
    definingClass = "Lcom/clevertap/android/sdk/ActivityLifecycleCallback;",
    name = "b",
    returnType = "V",
    parameters = listOf("Landroid/app/Application;"),
)

val CleverTapRnInit = Fingerprint(
    definingClass = "Lcom/clevertap/react/CleverTapRnAPI;",
    name = "a",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

val CleverTapPushTracking = Fingerprint(
    definingClass = "Lcom/clevertap/android/sdk/CleverTapAPI;",
    name = "H2",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

val CtApiDomainResolver = Fingerprint(
    definingClass = "Lcom/clevertap/android/sdk/network/api/CtApi;",
    name = "h",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Z"),
)

val FbAppEventQueue = Fingerprint(
    definingClass = "Lcom/facebook/appevents/AppEventQueue;",
    name = "h",
    returnType = "V",
    parameters = listOf(
        "Lcom/facebook/appevents/AccessTokenAppIdPair;",
        "Lcom/facebook/appevents/AppEvent;",
    ),
)

val FbFetchedAppSettingsManager = Fingerprint(
    definingClass = "Lcom/facebook/internal/FetchedAppSettingsManager;",
    name = "i",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)

// ── 18.7.0 ────────────────────────────────────────────────────────────────────
// Names from the apktool smali tree (jadx renames short obfuscated names:
// qw -> C4230qw, vF -> C4946vF — anchor apktool names only).

/** CleverTap instance factory — null return leaves the SDK permanently dormant. */
internal const val CT_INIT_CLASS = "La/qw;"
internal const val CT_INIT_METHOD = "m"

/** The single CleverTap URL builder — every request (events, -spiky, inapp). */
internal const val CT_URL_BUILDER_CLASS = "La/vF;"
internal const val CT_URL_BUILDER_METHOD = "c"

/** Facebook app-event classes whose total absence marks the stripped 18.7.0 SDK. */
internal val FB_EVENT_CLASSES = listOf(
    "Lcom/facebook/appevents/AppEventQueue;",
    "Lcom/facebook/internal/FetchedAppSettingsManager;",
)
