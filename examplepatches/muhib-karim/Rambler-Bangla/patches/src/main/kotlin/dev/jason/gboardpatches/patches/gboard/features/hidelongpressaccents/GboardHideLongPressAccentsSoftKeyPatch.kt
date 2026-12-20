package dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents

import dev.jason.gboardpatches.patches.gboard.shared.*

internal val gboardHideLongPressAccentsSoftKeyPatch = gboardSoftKeyFamilyFeaturePatch(
    description = "在 SoftKeyView bind 前隱藏拉丁字母長按重音變體，保留符號與長按編輯快捷鍵。",
    feature = GboardSoftKeyFamilyFeature.HIDE_LONG_PRESS_ACCENTS,
)
