/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/ads/DisableSmartDownloadsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Disable Smart Downloads & Downloads For You

package app.zaxor.patches.netflix.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_ADS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.stringConstants
import app.zaxor.patches.netflix.shared.wrapBooleanReturn
import com.android.tools.smali.dexlib2.AccessFlags

private const val SMART_DOWNLOAD_CONTROLLER = "Lcom/netflix/mediaclient/ui/offline/SmartDownloadController;"

@Suppress("unused")
val disableSmartDownloadsPatch = bytecodePatch(
    name = "Disable Smart Downloads & Downloads For You",
    description = "Prevents Netflix Smart Downloads and Downloads For You from automatically downloading unsolicited titles while keeping manual downloads fully functional. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.DISABLE_SMART_DOWNLOADS)

        var smartHooked = 0
        var d4uHooked = 0

        // 1. SmartDownloadController.e()Z ("smart_downloads_preference")
        val sdc = mutableClassDefByOrNull(SMART_DOWNLOAD_CONTROLLER)
        if (sdc != null) {
            for (m in sdc.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == "Z" &&
                    m.implementation != null &&
                    "smart_downloads_preference" in m.stringConstants()
                ) {
                    m.wrapBooleanReturn("shouldDisableSmartDownloads")
                    smartHooked++
                }
            }
        }

        // 2. DownloadedForYouHelper (o.pGY: "DownloadedForYouHelper" + "preference_downloadedforyou")
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || d4uHooked > 0) return@classDefForEach
            val strings = cls.methods.flatMap { it.stringConstants() }.toSet()
            if ("DownloadedForYouHelper" !in strings || "preference_downloadedforyou" !in strings) return@classDefForEach

            val mutCls = mutableClassDefBy(cls.type)
            for (m in mutCls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == "Z" &&
                    m.implementation != null
                ) {
                    m.wrapBooleanReturn("shouldDisableSmartDownloads")
                    d4uHooked++
                }
            }
        }

        if (smartHooked == 0 && d4uHooked == 0) {
            throw PatchException("Netflix SmartDownloadController & DownloadedForYouHelper hooks not found")
        }
    }
}
