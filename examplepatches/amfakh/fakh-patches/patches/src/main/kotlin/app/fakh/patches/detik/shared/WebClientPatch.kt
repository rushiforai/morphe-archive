/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.detik.shared

import app.fakh.patches.shared.web.wrapWebClients
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch

internal const val WEB_ADS = "Lapp/fakh/extension/detik/WebAds;"

/** The un-obfuscated activities that show detik.com HTML (in-app browser and feature pages). */
private val WEB_ACTIVITIES = listOf(
    "Lorg/detikcom/rss/ui/in_app_browser/InAppBrowserDetikActivity;",
    "Lorg/detikcom/rss/ui/detik_feature/detail_feature/DetikFeatureDetailActivity;",
)

/** Primary article body row that binds the article HTML into a WebView. */
private object ArticleBodyWebViewFingerprint : Fingerprint(
    name = "onBind",
    strings = listOf("/detiknetwork/detikcom/android %s", "text/html"),
    filters = listOf(methodCall(definingClass = "Landroid/webkit/WebView;", name = "setWebViewClient")),
)

/** Secondary article body row that binds the live-counter HTML into a WebView. */
private object ArticleCounterWebViewFingerprint : Fingerprint(
    name = "onBind",
    strings = listOf("android_id", "text/html"),
    filters = listOf(methodCall(definingClass = "Landroid/webkit/WebView;", name = "setWebViewClient")),
)

/** Milidetik screen that loads mili.detik.com in a WebView. */
private object MilidetikWebViewFingerprint : Fingerprint(
    strings = listOf("https://mili.detik.com/"),
    filters = listOf(methodCall(definingClass = "Landroid/webkit/WebView;", name = "setWebViewClient")),
)

/** WebView fragment opened for detik.com links inside the app. */
private object WebFragmentWebViewFingerprint : Fingerprint(
    name = "onViewCreated",
    strings = listOf("/detiknetwork/detikcom/android %s", "<get-onBackPressedDispatcher>(...)"),
    filters = listOf(methodCall(definingClass = "Landroid/webkit/WebView;", name = "setWebViewClient")),
)

/** Wraps every detik.com WebView client once so HideAdsPatch and HideRelatedProductsPatch share the hook. */
internal val detikWebClientPatch = patch {
    extendWith("extensions/extension.mpe")

    execute {
        wrapWebClients(
            WEB_ACTIVITIES + listOf(
                ArticleBodyWebViewFingerprint.classDef.type,
                ArticleCounterWebViewFingerprint.classDef.type,
                MilidetikWebViewFingerprint.classDef.type,
                WebFragmentWebViewFingerprint.classDef.type,
            ),
            WEB_ADS,
        )
    }
}
