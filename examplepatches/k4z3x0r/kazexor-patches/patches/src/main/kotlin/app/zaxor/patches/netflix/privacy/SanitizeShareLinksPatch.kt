/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/privacy/SanitizeShareLinksPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor NetflixPolicyBinder share URL sanitizer

package app.zaxor.patches.netflix.privacy

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.NetflixPolicyBinder
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val sanitizeShareLinksPatch = patch(
    name = "Sanitize Shared Tracking Links",
    description = "Strips trkid, shareUuid, and vlang tracking parameters from shared Netflix URLs.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val stripLocalePrefix by booleanOption(
        key = "stripLocalePrefix",
        default = true,
        title = "Strip 2-letter locale path prefix",
        description = "Shorten /vn/title/ID or /us/title/ID to /title/ID.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.SANITIZE_SHARE_LINKS)
        applyNetflixDefault("nf_strip_share_locale", (stripLocalePrefix == true).toString())

        NetflixPolicyBinder.bindStringReturnFilter(
            description = "Netflix share URL builder (NetflixComShareUrlBuilder)",
            requiredStrings = setOf("NetflixComShareUrlBuilder", "unifiedEntityIdEncoded"),
            runtimeFilterMethod = "sanitizeShareUrl",
            requireStatic = true,
        )
    }
}
