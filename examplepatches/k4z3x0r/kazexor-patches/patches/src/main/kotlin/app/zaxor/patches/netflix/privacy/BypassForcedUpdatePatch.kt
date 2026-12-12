/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/privacy/BypassForcedUpdatePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Bypass forced update & app expiration

package app.zaxor.patches.netflix.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.NetflixPolicyBinder
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val bypassForcedUpdatePatch = patch(
    name = "Bypass Forced Version Updates",
    description = "Bypasses forced version-upgrade walls and app expiration lockouts on patched builds.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.BYPASS_FORCED_UPDATE)

        var configType: String? = null
        classDefForEach { cls ->
            if (cls.fields.any { it.name == "appMinVersion" } &&
                cls.fields.any { it.name == "maxAppLifeDays" }
            ) {
                configType = cls.type
            }
        }
        val targetConfigType = configType
            ?: throw PatchException("Netflix DeviceConfigData (appMinVersion/maxAppLifeDays) not found")

        NetflixPolicyBinder.bindPrimitiveFieldReaderReturns(
            fieldOwnerDescriptor = targetConfigType,
            targetFieldNames = setOf("appMinVersion", "appRecommendedVersion", "maxAppLifeDays"),
            intFilterMethod = "filterForcedUpdateInt",
            specialIntFieldName = "maxAppLifeDays",
            specialIntFilterMethod = "filterMaxAppLifeDays",
            boolFilterMethod = "filterForcedUpdateBool",
            description = "DeviceConfigData forced-update readers",
        )
    }
}
