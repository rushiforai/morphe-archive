# Third-party source attribution

- AndroidLiquidGlass 2.0.2, Kyant, copyright 2025, Apache-2.0. Supplied source: backdrop/src/commonMain/kotlin/com/kyant/backdrop/internal/Shaders.kt and effects/Lens.kt (adapted lens equations and dispersion weights); catalog LiquidBottomTabs, Highlight and DampedDragAnimation (design reference). Modifications: uniform coordinates, guarded math, Android View/RenderNode integration, tint, and input animation adaptation. https://github.com/kyant0/AndroidLiquidGlass
- Haze 2.2.0, Christopher Banes and the Haze project contributors, Apache-2.0. Supplied ZIP was truncated; recovered source entries include BlurRenderEffect.android.kt and BlurRenderEffectSlot.kt. Cached effect reuse and fine noise/tint principles informed the native implementation; no Haze Compose module is embedded. https://github.com/chrisbanes/haze

Apache-2.0 text: LICENSE-APACHE-2.0. The combined Morphe derivative remains subject to the upstream GPLv3 and NOTICE terms.

## V11.2 menu optics
- AndroidLiquidGlass 2.0.2 `backdrop/.../internal/Shaders.kt` (Kyant, copyright 2025): circular refraction curve and normal-based lighting adapted to the existing one-sample Java/AGSL menu lens; inward bounded sampling, blended edge shoulder and analytic bevel are local modifications.
- Haze 2.2.0 `haze-glass/.../GlassOptics.kt` (Christopher Banes and Haze contributors, copyright 2026): Clear shallow-diffusion and width-based edge refraction design reference. No Compose library or additional detail pass is embedded. The newly supplied ZIP contains these files.

## V12.33 player button glass
- iDroid `site/phone.js` (`lens()`), tiann and the iDroid contributors, GPL-3.0-or-later (read at commit 0ade1af): the approach of sampling from further inside along the normal of a rounded box. No iDroid file is embedded. https://github.com/tiann/iDroid
- AndroidLiquidGlass 2.0.2 (see above): the circle profile of the bend, since V12.34. Its sizes and the rim were measured from a photo of the user, not taken from Apple code. Since V12.42 its colors, light and sizes are measured from Apple's public film of the player of iOS 26 and from a published picture of an iPhone. Neither is embedded, only the measured numbers are used.
