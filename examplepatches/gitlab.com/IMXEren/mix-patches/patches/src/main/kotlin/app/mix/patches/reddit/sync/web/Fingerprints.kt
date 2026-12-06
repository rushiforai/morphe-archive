/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.web

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object LoginCookieRemovalFingerprint : Fingerprint(
    strings = listOf("eu_cookie_v2=3;path=/"),
    filters = listOf(methodCall(
        definingClass = "Landroid/webkit/CookieManager;",
        name = "removeAllCookie",
    )),
)

internal object WebViewCookieRemovalFingerprint : Fingerprint(
    strings = listOf("www."),
    filters = listOf(methodCall(
        definingClass = "Landroid/webkit/CookieManager;",
        name = "getInstance",
    )),
)

internal object RequestBodyFingerprint : Fingerprint(
    returnType = "Lokhttp3/RequestBody;",
    parameters = listOf("Lcom/android/volley/Request;"),
    custom = { _, classDef -> classDef.type == "Lcom/android/volley/toolbox/BasicNetwork;" },
)
