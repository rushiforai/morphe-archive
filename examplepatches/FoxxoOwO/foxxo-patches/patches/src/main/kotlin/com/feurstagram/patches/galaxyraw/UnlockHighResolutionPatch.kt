/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package com.feurstagram.patches.galaxyraw

import app.morphe.patcher.patch.resourcePatch
import com.feurstagram.patches.shared.Constants.COMPATIBILITY_GALAXYRAW

private const val ULTRA_HIGH_RESOLUTION_KEY = "BACK_CAMERA_PRO_RESOLUTION_ULTRA_HIGH_RESOLUTION"
private const val ULTRA_HIGH_RESOLUTION_VALUE = "16320x12240"

private val ULTRA_VARIATION_DIRECTORIES = arrayOf(
    "assets/variation/diamond/dm3q", // Galaxy S23 Ultra
    "assets/variation/diamond/dm3s", // Galaxy S23 Ultra
    "assets/variation/eureka/e3q", // Galaxy S24 Ultra
    "assets/variation/eureka/e3s", // Galaxy S24 Ultra
    "assets/variation/paradigm/pa3q", // Galaxy S25 Ultra
    "assets/variation/paradigm/pa3s", // Galaxy S25 Ultra
)

@Suppress("unused")
val unlockHighResolutionPatch = resourcePatch(
    name = "Unlock 200 MP photos",
    description = "Enables 200 MP capture in Expert RAW on supported Galaxy Ultra devices.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GALAXYRAW)

    execute {
        ULTRA_VARIATION_DIRECTORIES.forEach { directory ->
            val featureFile = get("$directory/galaxyraw-feature.xml")
            if (!featureFile.exists()) return@forEach

            val xml = featureFile.readText()
            if (xml.contains(ULTRA_HIGH_RESOLUTION_KEY)) return@forEach

            featureFile.writeText(
                xml.replace(
                    "</resources>",
                    "    <local name=\"$ULTRA_HIGH_RESOLUTION_KEY\" " +
                        "value=\"$ULTRA_HIGH_RESOLUTION_VALUE\" />\n</resources>"
                )
            )
        }
    }
}
