/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.web

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.shared.resource.androidManifest
import app.morphe.patcher.patch.patch

internal val webSessionJobPatch = patch {
    compatibleWith(COMPATIBILITY_SYNC)
    execute {
        androidManifest {
            val application = getElementsByTagName("application").item(0)
            val service = createElement("service")
            service.setAttribute("android:name", "app.mix.extension.syncforreddit.web.WebSessionRefreshJob")
            service.setAttribute("android:exported", "true")
            service.setAttribute("android:permission", "android.permission.BIND_JOB_SERVICE")
            application.appendChild(service)
        }
    }
}
