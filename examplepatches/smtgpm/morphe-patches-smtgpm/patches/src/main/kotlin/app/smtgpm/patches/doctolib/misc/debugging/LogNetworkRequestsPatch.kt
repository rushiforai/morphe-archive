/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.doctolib.misc.debugging

import app.morphe.patcher.patch.bytecodePatch
import app.smtgpm.patches.doctolib.shared.Constants.COMPATIBILITY_DOCTOLIB
import app.smtgpm.patches.doctolib.shared.enableNetworkHook
import app.smtgpm.patches.doctolib.shared.networkHooksPatch

/**
 * Development aid: logs every request of the JavaScript code to logcat (tag DoctolibNetwork),
 * with request and response bodies (truncated). Doctolib pins its certificates, so a proxy cannot
 * show this traffic. WebView debugging is turned on too, so Chrome DevTools can attach to the
 * site pages (search). The log holds personal and health data: off by default.
 */
@Suppress("unused")
val logNetworkRequestsPatch = bytecodePatch(
    name = "Log network requests",
    description = "For development: writes the app's requests and responses, which contain " +
        "your personal and health data, to the system log (tag DoctolibNetwork).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DOCTOLIB)

    dependsOn(networkHooksPatch)

    execute {
        enableNetworkHook("logRequests")
    }
}
