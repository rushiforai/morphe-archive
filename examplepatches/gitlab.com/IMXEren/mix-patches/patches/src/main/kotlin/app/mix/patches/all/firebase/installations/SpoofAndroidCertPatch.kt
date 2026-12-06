/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.all.firebase.installations

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption

@Suppress("unused")
val spoofAndroidCertPatch = patch(
    name = "Spoof Firebase certificate hash",
    description = "Spoofs the app's package certificate hash used by Firebase Installations " +
            "so that push notifications, remote config, and other Firebase services continue to " +
            "work as expected.",
    default = false
) {
    val certificateHash by stringOption(
        key = "certificateHash",
        title = "Certificate hash",
        description = "The SHA-1 hash of the app's package certificate.",
        required = true,
    ) { hash ->
        val hexPattern = """^[0-9A-Fa-f]{40}$""".toRegex()
        !hash.isNullOrEmpty() && hash.matches(hexPattern)
    }

    dependsOn(
        baseSpoofAndroidCertPatch {
            certificateHash!!
        }
    )
}
