package dev.jason.gboardpatches.patches.gboard.features.keyeffects

import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget

internal object GboardKeySoundsTargets {
    /**
     * Gboard 18.8.1: `afyq.g(View, int)` is the PressEffectPlayerImpl.playSound entry that
     * invokes `AudioManager.playSoundEffect(IF)V`. We hook it to mute the stock sound when
     * Custom Key Sounds is enabled (the custom sound is already played by
     * `GboardKeyEffectsRuntime.onTouchDown`).
     */
    val playSound = method(
        name = "g",
        parameters = listOf("Landroid/view/View;", "I"),
    )

    private fun method(name: String, parameters: List<String>) = GboardMethodTarget(
        classType = "Lafyq;",
        name = name,
        parameterTypes = parameters,
        returnType = "V",
    )
}
