// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.layout.wiki

import app.morphe.patcher.Fingerprint

internal const val MAIN_ACTIVITY_DESCRIPTOR = "Lcom/onelouder/baconreader/ui/main/MainActivity;"
internal const val SIDEBAR_FRAGMENT_DESCRIPTOR = "Lcom/onelouder/baconreader/SidebarFragment;"
internal const val SUBREDDIT_DESCRIPTOR = "Lcom/onelouder/baconreader/reddit/Subreddit;"

internal object MainActivityOnPrepareOptionsMenuFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_DESCRIPTOR,
    name = "onPrepareOptionsMenu",
    returnType = "Z",
    parameters = listOf("Landroid/view/Menu;"),
)

internal object MainActivityOnOptionsItemSelectedFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_DESCRIPTOR,
    name = "onOptionsItemSelected",
    returnType = "Z",
    parameters = listOf("Landroid/view/MenuItem;"),
)

internal object MainActivityOpenLinksetFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_DESCRIPTOR,
    name = "openLinkset",
    returnType = "V",
    parameters = listOf(),
)

/** Called when the posts of the feed are loaded. */
internal object MainActivityOnFirstLinkFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_DESCRIPTOR,
    name = "onFirstLink",
    returnType = "V",
    parameters = listOf("Lcom/onelouder/baconreader/reddit/Link;"),
)

/** Fills the sidebar screen once the subreddit's about data has loaded. */
internal object SidebarFragmentInitSubredditFingerprint : Fingerprint(
    definingClass = SIDEBAR_FRAGMENT_DESCRIPTOR,
    name = "initSubreddit",
    returnType = "V",
    parameters = listOf(SUBREDDIT_DESCRIPTOR),
)

/** The WebView client of BaconReader's own browser, BrowserActivity. */
internal object BrowserClientShouldOverrideUrlLoadingFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/BrowserBase\$BrowserClient;",
    name = "shouldOverrideUrlLoading",
    returnType = "Z",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;"),
)

internal const val BROWSER_BASE_DESCRIPTOR = "Lcom/onelouder/baconreader/BrowserBase;"

/** Sets up the WebView of BaconReader's own browser. */
internal object BrowserBaseConstructorFingerprint : Fingerprint(
    definingClass = BROWSER_BASE_DESCRIPTOR,
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Landroid/widget/RelativeLayout;",
        "Landroid/widget/ProgressBar;",
        "Z",
    ),
)

internal object BrowserClientOnPageFinishedFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/BrowserBase\$BrowserClient;",
    name = "onPageFinished",
    returnType = "V",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;"),
)

internal const val BROWSER_ACTIVITY_DESCRIPTOR = "Lcom/onelouder/baconreader/BrowserActivity;"

internal object BrowserActivityOnCreateOptionsMenuFingerprint : Fingerprint(
    definingClass = BROWSER_ACTIVITY_DESCRIPTOR,
    name = "onCreateOptionsMenu",
    returnType = "Z",
    parameters = listOf("Landroid/view/Menu;"),
)

internal object BrowserActivityOnOptionsItemSelectedFingerprint : Fingerprint(
    definingClass = BROWSER_ACTIVITY_DESCRIPTOR,
    name = "onOptionsItemSelected",
    returnType = "Z",
    parameters = listOf("Landroid/view/MenuItem;"),
)

internal object BrowserActivityOnKeyDownFingerprint : Fingerprint(
    definingClass = BROWSER_ACTIVITY_DESCRIPTOR,
    name = "onKeyDown",
    returnType = "Z",
    parameters = listOf("I", "Landroid/view/KeyEvent;"),
)
