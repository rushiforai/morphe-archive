/*
 * Copyright (C) 2026 rushiranpise
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Additional terms under GPLv3 section 7:
 * - You must preserve reasonable legal notices and author attributions in this file.
 * - Modified versions must not misrepresent the origin of this file.
 *
 * Ported from rushiranpise/morphe-patches:
 * https://github.com/rushiranpise/morphe-patches/commit/636876589815a96ed23979b3a329f5b7826032af
 * Commit 636876589815a96ed23979b3a329f5b7826032af (2026-09-06),
 * patches/src/main/kotlin/app/template/patches/moviebox/phone/MovieBoxPhonePatch.kt
 */
package app.fyfix.patches.moviebox.ads

import app.morphe.patcher.patch.patch
import app.fyfix.patches.moviebox.misc.playback.playbackPatch
import app.fyfix.patches.moviebox.shared.MOVIEBOX_4_0_03
import app.fyfix.patches.moviebox.shared.MOVIEBOX_4_0_04
import app.fyfix.patches.moviebox.shared.forPatchedVersion
import app.fyfix.patches.moviebox.shared.MOVIEBOX_COMPATIBILITY
import app.fyfix.internal.misc.ijiami.editIjiamiPayload
import app.fyfix.internal.misc.requireArm64StandardInstall

private const val AD_SCENE_CONFIG = "Lcom/transsion/ad/scene/a;"
private const val NO_AD_WAIT_SECONDS = 0

private class AdNames(val adSettings: String, val adSettingsAdsOff: String, val adSceneTimeout: String)

private val AD_NAMES = mapOf(
    MOVIEBOX_4_0_03 to AdNames(adSettings = "Lqi/f;", adSettingsAdsOff = "c", adSceneTimeout = "t"),
    MOVIEBOX_4_0_04 to AdNames(adSettings = "Lzr/n;", adSettingsAdsOff = "h", adSceneTimeout = "u"),
)

private val PANGLE_LOADERS = listOf(
    "Lcom/hisavana/pangle/executer/PangleVideo;" to "initVideo",
    "Lcom/hisavana/pangle/executer/PangleBanner;" to "showBanner",
    "Lcom/hisavana/pangle/executer/PangleNative;" to "initNative",
    "Lcom/hisavana/pangle/executer/PangleInterstitial;" to "initInterstitial",
    "Lcom/hisavana/pangle/executer/PangleSplash;" to "onSplashStartLoad",
)

private val AD_LOAD_CHECKS = listOf(
    "Lcom/hisavana/pangle/executer/PangleVideo;" to "isLoaded",
    "Lcom/hisavana/pangle/executer/PangleInterstitial;" to "isLoaded",
    "Lcom/hisavana/mintegral/executer/MintegralVideo;" to "isLoaded",
    "Lcom/hisavana/mintegral/executer/MintegralInterstitial;" to "isLoaded",
)

private val MINTEGRAL_LOADERS = listOf(
    "Lcom/hisavana/mintegral/executer/MintegralVideo;" to "initVideo",
    "Lcom/hisavana/mintegral/executer/MintegralBanner;" to "showBanner",
    "Lcom/hisavana/mintegral/executer/MintegralNative;" to "initNative",
    "Lcom/hisavana/mintegral/executer/MintegralInterstitial;" to "initInterstitial",
    "Lcom/hisavana/mintegral/executer/MintegralSplash;" to "onSplashStartLoad",
)

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes ads.",
) {
    compatibleWith(MOVIEBOX_COMPATIBILITY)
    dependsOn(playbackPatch)
    availability(requireArm64StandardInstall)

    execute {
        val names = AD_NAMES.forPatchedVersion()

        editIjiamiPayload {
            method(names.adSettings, names.adSettingsAdsOff).returnEarly(true)
            method(AD_SCENE_CONFIG, names.adSceneTimeout).returnEarly(NO_AD_WAIT_SECONDS)
            MINTEGRAL_LOADERS.forEach { (holder, name) -> method(holder, name).returnEarly() }
            PANGLE_LOADERS.forEach { (holder, name) -> methodOrNull(holder, name)?.returnEarly() }
            AD_LOAD_CHECKS.forEach { (holder, name) -> methodOrNull(holder, name)?.returnEarly(false) }
        }
    }
}
