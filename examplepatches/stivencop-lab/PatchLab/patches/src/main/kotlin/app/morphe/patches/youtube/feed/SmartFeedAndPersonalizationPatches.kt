package app.morphe.patches.youtube.feed

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.ads.installLithoComponentFilter
import app.morphe.patches.youtube.settings.PATCHLAB_PREFS_DESCRIPTOR
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.patches.youtube.settings.registerInstalledPatchKey
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SMART_FEED_DESCRIPTOR = "Lapp/patchlab/youtube/feed/SmartFeedEngine;"

@Suppress("unused")
val smartFeedPatch = patch(
    name = "PatchLab Smart Feed",
    description = "Filters YouTube home and browse feeds by blocked keywords, local channel blocks, watched videos, " +
        "repeated items, mixes/community/live categories, advanced Shorts shelves, and custom feed profiles " +
        "without affecting navigation or playback controls.",
    default = true,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        registerInstalledPatchKey("smart_feed")

        installLithoComponentFilter(
            helperMethodName = "patchlab_filterSmartFeed",
            predicateDescriptor = SMART_FEED_DESCRIPTOR,
            predicateMethodName = "shouldFilterComponent",
            enabledCheckDescriptor = PATCHLAB_PREFS_DESCRIPTOR,
            enabledCheckMethodName = "isSmartFeedEnabled",
        )
    }
}

@Suppress("unused")
val themeAndPersonalizationPatch = patch(
    name = "PatchLab Theme and Personalization",
    description = "Adds AMOLED true-black (#000000) theme support, accent color personalization, miniplayer modes, " +
        "preference profiles, and JSON backup export/import (excluding credentials and API keys by default).",
    default = true,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        registerInstalledPatchKey("theme_personalization")
    }
}
