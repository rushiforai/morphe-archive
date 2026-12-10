/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/privacy/NetflixAppLockPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Biometric & Device-PIN App Lock

package app.zaxor.patches.netflix.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import org.w3c.dom.Element

private val netflixAppLockManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val perms = manifest.getElementsByTagName("uses-permission")
            val exists = (0 until perms.length).any { i ->
                (perms.item(i) as? Element)?.getAttribute("android:name") == "android.permission.USE_BIOMETRIC"
            }
            if (!exists) {
                val perm = doc.createElement("uses-permission")
                perm.setAttribute("android:name", "android.permission.USE_BIOMETRIC")
                manifest.appendChild(perm)
            }
        }
    }
}

private val appLockTimeoutOption = intOption(
    key = "appLockTimeoutSec",
    default = 60,
    values = mapOf(
        "Immediate (0s)" to 0,
        "1 minute" to 60,
        "5 minutes" to 300,
        "15 minutes" to 900,
    ),
    title = "App Lock re-lock timeout",
    description = "Seconds in background before Netflix requires Biometric or Device PIN authentication.",
    required = true,
) { it in 0..3600 }

@Suppress("unused")
val netflixAppLockPatch = bytecodePatch(
    name = "Biometric & PIN app lock",
    description = "Protects Netflix with Android BiometricPrompt / Device PIN authentication after leaving the app (100% non-root, API 28+). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch, netflixAppLockManifestPatch)
    extendWith(EXTENSION_FILE)
    appLockTimeoutOption()

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.APP_LOCK)
        applyNetflixDefault("nf_app_lock_timeout_sec", (appLockTimeoutOption.value ?: 60).toString())
    }
}
