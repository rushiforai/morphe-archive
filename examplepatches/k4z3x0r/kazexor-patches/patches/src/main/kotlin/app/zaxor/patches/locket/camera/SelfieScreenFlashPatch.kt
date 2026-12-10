/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/SelfieScreenFlashPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget selfie screen-flash peak brightness & tone patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

internal val VALID_SELFIE_FLASH_TONES = setOf(
    "white", "warm", "rose", "gold",
    "peach_glow", "lavender", "cyber_cyan", "neon_pink",
    "sunset_coral", "mint_studio", "ice_blue", "crimson_noir",
    "custom",
)
internal const val SELFIE_FLASH_SETTLE_MIN_MS = 200
internal const val SELFIE_FLASH_SETTLE_MAX_MS = 1000
internal const val SELFIE_FLASH_SETTLE_DEFAULT_MS = 500
internal const val SELFIE_FLASH_BRIGHTNESS_MIN_PCT = 60
internal const val SELFIE_FLASH_BRIGHTNESS_MAX_PCT = 100
internal const val SELFIE_FLASH_BRIGHTNESS_DEFAULT_PCT = 100

/**
 * Attachment:
 * - HBC (`HomeFauxFlash` `fn#54282`, `showFauxFlash` `fn#52273`, and `Home` flash capture triggers
 *   `fn#52301` / `fn#52304`): replaces `styles.fauxFlash.backgroundColor` with the configured tone hex,
 *   bypasses stock `ExpoBrightness.setBrightnessAsync(1)` so `LocketScreenFlash` is the sole brightness
 *   owner, emits `locket:flash:1` BEFORE `showFauxFlash()`, scales pre-capture warm-up delay (`500 ms`
 *   default) + fallback restore timer, tightens post-capture overlay fade (`80 ms` hold + `250 ms` fade),
 *   and emits `locket:flash:0` on both normal completion and error exit.
 * - Extension (`LocketScreenFlash` + `LocketLifecycle` + `LocketGridDrawable.detach`): boosts
 *   window `screenBrightness` to `1.0f` during capture with sanitized `savedBrightness` (never saves
 *   or restores `1.0f`), restoring immediately on `:0` (+150 ms), `onActivityPaused`, preview detach,
 *   and a 3.5 s watchdog timer.
 * Constraint: Peak brightness boost toggles live; tone tint and warm-up delay read the startup
 * `RNFBConfigModule` snapshot.
 */
@Suppress("unused")
val selfieScreenFlashPatch = patch(
    name = "Selfie screen-flash boost",
    description = "Boosts display brightness to 100% before front-camera capture (with configurable warm-up delay and guaranteed restore) and lets you customize the softbox flash color tone. [Toggle in Settings: Live (peak brightness) / Restart (tone & delay)]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val defaultTone by stringOption(
        key = "defaultTone",
        default = "white",
        values = mapOf(
            "Pure white (#FFFFFF)" to "white",
            "Warm softbox (#FFF3DC)" to "warm",
            "Rose tint (#FFE6EE)" to "rose",
            "Golden hour (#FFE0B2)" to "gold",
            "Peach glow (#FFD4C4)" to "peach_glow",
            "Lavender haze (#E8D6FF)" to "lavender",
            "Cyber cyan (#C4F7FF)" to "cyber_cyan",
            "Neon pink (#FFB8DE)" to "neon_pink",
            "Sunset coral (#FFCAB8)" to "sunset_coral",
            "Mint studio (#C8FFE8)" to "mint_studio",
            "Ice blue (#D4ECFF)" to "ice_blue",
            "Crimson noir (#FF9CAE)" to "crimson_noir",
            "Custom #HEX (RGB Studio)" to "custom",
        ),
        title = "Default screen-flash RGB tone",
        description = "Studio RGB fill-light tint applied to Locket's front-camera screen flash (12 presets + custom #HEX).",
        required = true,
    ) { value -> value in VALID_SELFIE_FLASH_TONES }

    val flashBrightnessPct by intOption(
        key = "flashBrightnessPct",
        default = SELFIE_FLASH_BRIGHTNESS_DEFAULT_PCT,
        values = mapOf(
            "60% (Gentle night fill)" to 60,
            "80% (Balanced)" to 80,
            "90% (Bright)" to 90,
            "100% (Max peak — Default)" to 100,
        ),
        title = "Selfie flash brightness (%)",
        description = "Target window brightness when front-camera screen flash fires (60–100%).",
        required = false,
    ) { value -> value != null && value in SELFIE_FLASH_BRIGHTNESS_MIN_PCT..SELFIE_FLASH_BRIGHTNESS_MAX_PCT }

    val peakBrightness by booleanOption(
        key = "peakBrightness",
        default = true,
        title = "Boost screen brightness to 100%",
        description = "Temporarily sets window screenBrightness to 1.0 before front-camera faux flash and restores immediately afterward.",
        required = false,
    )

    val settleDelayMs by intOption(
        key = "settleDelayMs",
        default = SELFIE_FLASH_SETTLE_DEFAULT_MS,
        values = mapOf(
            "200 ms (Stock — fastest)" to 200,
            "350 ms (Fast)" to 350,
            "500 ms (Default — balanced)" to 500,
            "700 ms (Slow OLED / low-light)" to 700,
        ),
        title = "Flash warm-up delay (ms)",
        description = "Wait time after screen lights up before snapping so OLED brightness and front-camera exposure settle (200–1000 ms).",
        required = false,
    ) { value -> value != null && value in SELFIE_FLASH_SETTLE_MIN_MS..SELFIE_FLASH_SETTLE_MAX_MS }

    execute {
        val resolvedTone = defaultTone ?: "white"
        if (resolvedTone !in VALID_SELFIE_FLASH_TONES) {
            throw PatchException("defaultTone must be one of $VALID_SELFIE_FLASH_TONES (got '$resolvedTone').")
        }
        val resolvedBoost = peakBrightness ?: true
        val resolvedBrightnessPct = (flashBrightnessPct ?: SELFIE_FLASH_BRIGHTNESS_DEFAULT_PCT)
            .coerceIn(SELFIE_FLASH_BRIGHTNESS_MIN_PCT, SELFIE_FLASH_BRIGHTNESS_MAX_PCT)
        val resolvedSettleDelayMs = settleDelayMs ?: SELFIE_FLASH_SETTLE_DEFAULT_MS
        if (resolvedSettleDelayMs !in SELFIE_FLASH_SETTLE_MIN_MS..SELFIE_FLASH_SETTLE_MAX_MS) {
            throw PatchException(
                "settleDelayMs must be within $SELFIE_FLASH_SETTLE_MIN_MS..$SELFIE_FLASH_SETTLE_MAX_MS ms (got $resolvedSettleDelayMs).",
            )
        }

        markFeatureAppliedInMainApplication(PatchFeatureId.SELFIE_SCREEN_FLASH)
        applyPatchDefaultInMainApplication(PatchOptionId.SELFIE_FLASH_TONE, resolvedTone)
        applyPatchDefaultInMainApplication(PatchOptionId.SELFIE_FLASH_BRIGHTNESS_PCT, resolvedBrightnessPct.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.SELFIE_FLASH_PEAK_BRIGHTNESS, resolvedBoost.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.SELFIE_FLASH_SETTLE_MS, resolvedSettleDelayMs.toString())

        queueBundleMutations(
            "Selfie screen-flash boost",
            HermesMutation.SelfieScreenFlash(
                configKey = "HomeFauxFlash",
                toneValueKey = "fauxFlash",
                settleDelayValueKey = "brightness",
            ),
        )
    }
}
