/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/setup/SpotifySetupExtrasPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Third-Party/MIUI Launcher Widgets & Custom App Name

package app.zaxor.patches.spotify.setup

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SETUP
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlags
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import org.w3c.dom.Element

internal val WIDGET_ACCESS_FLAG_KEYS = listOf(
    "allow_widget_providers_media_provider_access",
    "is_miui_widget_enabled",
)

private val customSpotifyAppNameOption = stringOption(
    key = "appName",
    default = "Spotify Aurora",
    title = "Custom app display name",
    description = "Launcher display name for the patched Spotify app.",
    required = true,
) { it != null && it.trim().length in 1..40 }

@Suppress("unused")
val enableThirdPartyWidgetsPatch = patch(
    name = "Enable third-party & MIUI launcher widgets",
    description = "Forces media-provider widget access and MIUI dynamic widget flags on to fix blank or unresponsive widgets on custom launchers.",
    default = true,
) {
    category(CATEGORY_SETUP)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.ENABLE_THIRD_PARTY_WIDGETS)
        hookRemoteConfigBooleanFlags(
            flagKeys = WIDGET_ACCESS_FLAG_KEYS,
            predicateMethod = "isEnableThirdPartyWidgetsEnabled",
            forceTrue = true,
            requireAtLeast = 1,
            labelPrefix = "zx_widget",
        )
    }
}

@Suppress("unused")
val customSpotifyAppNamePatch = patch(
    name = "Custom Spotify app name",
    description = "Changes Spotify's launcher display label (e.g. Spotify Aurora) so patched or cloned installs stand out cleanly.",
    default = false,
) {
    category(CATEGORY_SETUP)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    customSpotifyAppNameOption()

    execute {
        val label = customSpotifyAppNameOption.value!!.trim()
        var replaced = 0
        document("res/values/strings.xml").use { doc ->
            val nodes = doc.getElementsByTagName("string")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as Element
                if (el.getAttribute("name") == "app_name") {
                    el.textContent = label
                    replaced++
                }
            }
        }
        if (replaced == 0) throw PatchException("string/app_name not found in res/values/strings.xml")
    }
}
