// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.misc.imgurproxy

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import io.github.joancomasfdz.patches.baconreader.misc.extension.EXTENSION_PACKAGE
import io.github.joancomasfdz.patches.baconreader.misc.extension.sharedExtensionPatch
import io.github.joancomasfdz.patches.baconreader.misc.settings.markPatchIncluded
import io.github.joancomasfdz.patches.baconreader.misc.settings.settingsPatch
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER_PREMIUM

private const val EXTENSION_CLASS_DESCRIPTOR = "$EXTENSION_PACKAGE/ImgurProxyPatch;"

// Imgur doesn't serve some countries, such as the UK, so BaconReader shows none of its images there. An image proxy,
// such as DuckDuckGo's, fetches them instead. The patches' own downloads call ImgurProxyPatch themselves; these are
// BaconReader's and Glide's.
@Suppress("unused")
val imgurProxyPatch = bytecodePatch(
    name = "Imgur proxy",
    description = "Adds a setting to load Imgur's images through a proxy, such as DuckDuckGo's, where Imgur is blocked.",
) {
    compatibleWith(COMPATIBILITY_BACONREADER, COMPATIBILITY_BACONREADER_PREMIUM)

    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        markPatchIncluded("imgurProxy")

        listOf(
            GlideConnectionFactoryBuildFingerprint,
            SaveImageServiceGetSingleFileFingerprint,
            DownloadImageDownloadFromUrlFingerprint,
            HttpWrapperOpenConnectionFingerprint,
            HttpWrapperGetResponseCodeFingerprint,
        ).forEach { fingerprint ->
            val index = fingerprint.instructionMatches.first().index
            val url = fingerprint.method.getInstruction<FiveRegisterInstruction>(index).registerC
            fingerprint.method.replaceInstruction(
                index,
                "invoke-static { v$url }, " +
                    "$EXTENSION_CLASS_DESCRIPTOR->openConnection(Ljava/net/URL;)Ljava/net/URLConnection;",
            )
        }

        GlideListenerLoadFailedFingerprint.let { fingerprint ->
            val index = fingerprint.instructionMatches.first().index
            val call = fingerprint.method.getInstruction<FiveRegisterInstruction>(index)
            fingerprint.method.replaceInstruction(
                index,
                "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                    "$EXTENSION_CLASS_DESCRIPTOR->requestUrl(" +
                    "Lokhttp3/Request\$Builder;Ljava/lang/String;)Lokhttp3/Request\$Builder;",
            )
        }
    }
}
