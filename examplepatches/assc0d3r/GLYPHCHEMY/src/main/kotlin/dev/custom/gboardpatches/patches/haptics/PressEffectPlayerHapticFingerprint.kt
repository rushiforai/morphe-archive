package dev.custom.gboardpatches.patches.haptics

import app.morphe.patcher.Fingerprint

/**
 * Matches PressEffectPlayerImpl's haptic-only play method (`d(View, int)V`)
 * via its permanent Android Trace section marker.
 */
internal object PressEffectPlayerHapticFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "I"),
    strings = listOf("PressEffectPlayerImpl.performBasicTapEffect")
)
