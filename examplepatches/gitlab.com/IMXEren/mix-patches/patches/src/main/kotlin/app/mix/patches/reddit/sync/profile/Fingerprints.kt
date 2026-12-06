/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.profile

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object PostsResponseParserFingerprint : Fingerprint(
    returnType = "Lcom/android/volley/Response;",
    parameters = listOf("Lcom/android/volley/NetworkResponse;"),
    strings = listOf("Raw post count: ", "New count:  "),
)

internal object PostsHeadersFingerprint : Fingerprint(
    returnType = "Ljava/util/Map;",
    strings = listOf("https://ssl.reddit.com/submit.json?"),
)

internal object ApplicationContextFingerprint : Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/RedditApplication;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/content/Context;",
    parameters = emptyList(),
)

internal object VolleyErrorDeliveryFingerprint : Fingerprint(
    definingClass = "Lcom/android/volley/Request;",
    name = "deliverError",
    returnType = "V",
    parameters = listOf("Lcom/android/volley/VolleyError;"),
)
