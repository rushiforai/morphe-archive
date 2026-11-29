/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexkeyboard.shared

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexKeyboardOfflineGuard")

/** Every patch that cuts something off the network. With all of them applied, nothing needs the network. */
internal enum class NetworkCut { TELEMETRY, VOICE, ALICE, AI, TRANSLATION, MEDIA_SEARCH, ACCOUNT, PUSH, DOWNLOADS }

private val applied = mutableSetOf<NetworkCut>()

/** Call from the `execute` of a patch that `dependsOn(keyboardOfflineGuardPatch)`. */
internal fun markNetworkCut(cut: NetworkCut) {
    applied += cut
}

/**
 * When every network patch is applied, the INTERNET permission is removed too. The cut servers already
 * point at a dead local port; without the permission the kernel refuses the app's sockets before any
 * packet exists, which also covers any path that was missed. If one feature is kept, the permission stays.
 */
internal val keyboardOfflineGuardPatch = patch {
    execute { applied.clear() }

    finalize {
        val missing = NetworkCut.entries - applied
        if (missing.isNotEmpty()) {
            logger.info("INTERNET permission kept; network patches not applied: $missing")
            return@finalize
        }
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("uses-permission")
                .filter { it.attribute("android:name") == "android.permission.INTERNET" }
                .forEach { it.remove() }
        }
        logger.info("All network patches applied: removed the INTERNET permission")
    }
}
