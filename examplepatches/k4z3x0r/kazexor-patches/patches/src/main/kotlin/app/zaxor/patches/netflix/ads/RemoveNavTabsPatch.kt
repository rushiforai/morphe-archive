/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/ads/RemoveNavTabsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Hide bottom navigation tabs

package app.zaxor.patches.netflix.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_ADS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.NetflixPolicyBinder
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags

private const val BOTTOM_TAB_INTERFACE = "Lcom/netflix/android/widgetry/widget/tabs/BottomTab;"

@Suppress("unused")
val removeNavTabsPatch = patch(
    name = "Remove Unwanted Bottom Nav Tabs",
    description = "Hides unwanted bottom navigation bar tabs for a cleaner browse layout.",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val hideClips by booleanOption(
        key = "hideClips",
        default = true,
        title = "Hide Clips / Fast Laughs tab",
        description = "Hide the VerticalVideoFeed / Clips tab when present.",
        required = true,
    )
    val hideUpNext by booleanOption(
        key = "hideUpNext",
        default = true,
        title = "Hide New & Hot / Up Next tab",
        description = "Hide the UpNext (New & Hot) tab.",
        required = true,
    )
    val hideSearch by booleanOption(
        key = "hideSearch",
        default = false,
        title = "Hide Search tab",
        description = "Hide the Search tab from the bottom navigation bar.",
        required = true,
    )
    val hideMyNetflix by booleanOption(
        key = "hideMyNetflix",
        default = false,
        title = "Hide My Netflix tab",
        description = "Hide the My Netflix profile tab from the bottom navigation bar.",
        required = true,
    )
    val hideGamesTab by booleanOption(
        key = "hideGamesTab",
        default = false,
        title = "Hide Games tab",
        description = "Hide the Games tab from the bottom navigation bar when present.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.REMOVE_NAV_TABS)
        applyNetflixDefault("nf_hide_tab_clips", (hideClips == true).toString())
        applyNetflixDefault("nf_hide_tab_upnext", (hideUpNext == true).toString())
        applyNetflixDefault("nf_hide_tab_search", (hideSearch == true).toString())
        applyNetflixDefault("nf_hide_tab_my_netflix", (hideMyNetflix == true).toString())
        applyNetflixDefault("nf_hide_tab_games", (hideGamesTab == true).toString())

        val bottomTabIface = classDefByOrNull(BOTTOM_TAB_INTERFACE)
            ?: throw PatchException("BottomTab interface not found")
        val enabledMethodName = bottomTabIface.methods.firstOrNull {
            it.parameterTypes.isEmpty() && it.returnType == "Z" && AccessFlags.ABSTRACT.isSet(it.accessFlags)
        }?.name ?: throw PatchException("BottomTab abstract boolean visibility method not found")

        val tabKeyBySuffix = mapOf(
            "/BottomTab\$Name\$VerticalVideoFeed;" to "clips",
            "/BottomTab\$Name\$UpNext;" to "upnext",
            "/BottomTab\$Name\$Search;" to "search",
            "/BottomTab\$Name\$MyNetflix;" to "mynetflix",
            "/BottomTab\$Name\$Games;" to "games",
        )

        var patchedCount = 0
        classDefForEach { classDef ->
            if (!classDef.interfaces.contains(BOTTOM_TAB_INTERFACE)) return@classDefForEach

            val tabKey = classDef.fields.firstNotNullOfOrNull { field ->
                tabKeyBySuffix.entries.firstOrNull { (suffix, _) ->
                    field.type.endsWith(suffix)
                }?.value
            } ?: return@classDefForEach

            val targetMethod = mutableClassDefBy(classDef).methods.firstOrNull {
                it.name == enabledMethodName && it.parameterTypes.isEmpty() && it.returnType == "Z" && it.implementation != null
            } ?: return@classDefForEach

            patchedCount += NetflixPolicyBinder.bindTaggedBooleanReturns(
                method = targetMethod,
                tag = tabKey,
                runtimeFilterMethod = "isNavTabVisible",
            )
        }

        if (patchedCount == 0) {
            throw PatchException("No Netflix BottomTab implementations were patched")
        }
    }
}
