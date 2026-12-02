package dev.jason.gboardpatches.patches.gboard.features.expressivekeyboard

import dev.jason.gboardpatches.patches.gboard.shared.GboardSoftKeyFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardSoftKeyFamilyFeaturePatch

internal val gboardExpressiveKeyboardSoftKeyPatch = gboardSoftKeyFamilyFeaturePatch(
    description = "Applies Expressive Keyboard key styling, fonts, and touch effects on SoftKey bind.",
    feature = GboardSoftKeyFamilyFeature.EXPRESSIVE_KEYBOARD,
)
