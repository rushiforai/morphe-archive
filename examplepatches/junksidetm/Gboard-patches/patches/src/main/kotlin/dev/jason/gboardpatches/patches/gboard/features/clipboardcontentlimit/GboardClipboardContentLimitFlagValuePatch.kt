package dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardClipboardContentLimitFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply user settings after the stock text_clip_item_char_limit flag result.",
    feature = GboardFlagFamilyFeature.CLIPBOARD_CUSTOM_CHARACTER_LIMIT,
)
