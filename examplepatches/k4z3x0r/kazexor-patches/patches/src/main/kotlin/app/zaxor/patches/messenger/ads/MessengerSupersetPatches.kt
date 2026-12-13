/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/ads/MessengerSupersetPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Disable Meta Audience Network SDK activity

package app.zaxor.patches.messenger.ads

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_ADS_AI
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.disableManifestComponents
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

private val AUDIENCE_NETWORK_COMPONENTS = setOf(
    "com.facebook.ads.AudienceNetworkActivity",
)

private val disableAudienceNetworkResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.disableManifestComponents("Disable Audience Network", AUDIENCE_NETWORK_COMPONENTS)
        }
    }
}

@Suppress("unused")
val disableAudienceNetworkPatch = bytecodePatch(
    name = "Block Meta Audience Network SDK",
    description = "Disables Meta Audience Network ad SDK activities in Messenger's manifest so third-party ad activities cannot launch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_ADS_AI)
    dependsOn(messengerSettingsMenuPatch, disableAudienceNetworkResourcePatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.DISABLE_AUDIENCE_NETWORK)
    }
}
