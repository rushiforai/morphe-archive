/*
 * Rambler Bangla - Live Themes & Effects Morphe bytecode patch for Gboard 18.5.4+.
 *
 * Hooks com.google.android.libraries.inputmethod.keypresseffect.module.PressEffectPlayerImpl
 * (playSound & performBasicTapEffect) so active Live Themes react at exact tapped key
 * coordinates and play procedural polyphonic SoundPool packs & VibrationEffect compositions.
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.bytecodePatch

private const val LIVE_THEMES_VERSION_NOTE =
    "Verified on Gboard 18.5.4 (current GboardWu target); newer versions are best-effort and unverified."

@Suppress("unused")
val ramblerLiveThemesPatch = bytecodePatch(
    name = "Rambler Live Themes & Effects",
    description = "Adds 60 animated, touch-reactive keyboard themes and modular effects (45 scenes including Sage Pastel, Blush Milk, Catppuccin Mocha & Latte, Tokyo Night, Dracula, Nord, Gruvbox, Rosé Pine, AMOLED Edge RGB, Quantum Void, Cozy Café, Koi Under Glass, Aurora, Matrix Rain & Porcelain; 11 keycap surfaces including Soft White Pill, AMOLED Neon Rim, Borderless, Liquid Lens, Brushed Metal, Retro Bevel & Matte 3D; 20 tap effects including Ink Paw Stamps, Falling Cat Paws, Cyber Lightning, Cosmic Supernova, Heart Pop & Bubble Wrap; 10 interactive buddies with curved every-tap reach arms including Stretch Cat, Calico Cat, Bongo Cat, Mochi Bunny, Capybara, Neko Cat, Bengal Cub, Tok Spacebar, Shiba Pup & Android Bot) with 18 procedural polyphonic SoundPool packs, 7 VibrationEffect haptic profiles, harmony-aware Surprise Me, and a live interactive preview card inside Patches -> Appearance & Theme. Off by default. $LIVE_THEMES_VERSION_NOTE",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedExtensionPatch, ramblerSharedSettingsResourcePatch, ramblerLiveThemesResourcePatch)
    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.LIVE_THEMES)
        installPressEffectHooks(RamblerDynamicResolver.resolvePressEffectTargets(this))
    }
}

internal fun installPressEffectHooks(targets: PressEffectTargets) {
    val owner = targets.playerClass
    val playSound = targets.playSoundMethod
    val basicTap = targets.basicTapMethod
    val soundStockHelper = "morpheRamblerStockPlayPressEffect"
    val hapticStockHelper = "morpheRamblerStockBasicTapEffect"

    owner.wrapMethodWithHelper(
        playSound,
        soundStockHelper,
        wrapperRegisters = 4,
        withLabels = true,
        body = """
            invoke-static/range {p0 .. p2}, $LIVE_THEMES_RUNTIME_TYPE->onPressEffectSound(Ljava/lang/Object;Landroid/view/View;I)Z
            move-result v0
            if-eqz v0, :rambler_stock_press_sound
            const/4 v0, 0x0
            invoke-virtual {p0, p1, v0}, ${owner.type}->${basicTap.name}(Landroid/view/View;I)V
            return-void
            :rambler_stock_press_sound
            invoke-direct/range {p0 .. p2}, ${owner.type}->$soundStockHelper(Landroid/view/View;I)V
            return-void
        """.trimIndent(),
    )

    owner.wrapMethodWithHelper(
        basicTap,
        hapticStockHelper,
        wrapperRegisters = 4,
        withLabels = true,
        body = """
            invoke-static/range {p0 .. p2}, $LIVE_THEMES_RUNTIME_TYPE->onPressEffectHaptic(Ljava/lang/Object;Landroid/view/View;I)Z
            move-result v0
            if-eqz v0, :rambler_stock_press_haptic
            return-void
            :rambler_stock_press_haptic
            invoke-direct/range {p0 .. p2}, ${owner.type}->$hapticStockHelper(Landroid/view/View;I)V
            return-void
        """.trimIndent(),
    )
}
