/*
 * Expert RAW patches for Morphe.
 * Licensed under the GNU General Public License version 3 (GPLv3), with the Additional
 * Terms under Section 7 described in the LICENSE file of this repository.
 */
package app.morphe.patches.expertraw.features

import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.expertraw.shared.Constants.COMPATIBILITY_EXPERT_RAW

/**
 * The app reads its feature flags from `assets/variation/<family>/<device>/galaxyraw-feature.xml`,
 * picked by `ro.product.product.name`. Later `<local>` entries overwrite earlier ones (HashMap.put),
 * so appending a line before `</resources>` overrides the device value.
 */
private fun featureFlagPatch(name: String, description: String, flag: String, value: String) = patch(
    name = name,
    description = description,
    default = false,
) {
    compatibleWith(COMPATIBILITY_EXPERT_RAW)

    execute {
        val files = listDecodableFiles("assets/variation/**/galaxyraw-feature.xml")
        check(files.isNotEmpty()) { "No galaxyraw-feature.xml found" }

        files.forEach { path ->
            val file = resourceFile(path)
            val text = file.readText()
            val end = text.lastIndexOf("</resources>")
            check(end >= 0) { "$path has no </resources>" }
            file.writeText(
                text.substring(0, end) +
                    "    <local name=\"$flag\" value=\"$value\" />\n" +
                    text.substring(end),
            )
        }
    }
}

// No Ocean mode patch: on the S23 the capture aborts the vendor camera HAL
// (com.qti.chi.override.so, SubmitOfflineBpsIpeNodeRequest) and the B2BSFNet model is absent, so it saves black.
// No 24MP patch: the S23 HAL lists no 5712x4284 stream, so PrepareMakerRequest.checkAvailableJpegPictureSize
// throws at startup.

@Suppress("unused")
val enableAstroPortraitPatch = featureFlagPatch(
    name = "Enable Astro portrait",
    description = "Turns on the Astro portrait lab mode on devices that ship without it, such as the Galaxy S23. Experimental.",
    flag = "SUPPORT_ASTRO_PORTRAIT_LAB_FEATURES",
    value = "true",
)
