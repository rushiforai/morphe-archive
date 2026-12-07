// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/SelfieScreenFlashPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget selfie screen-flash peak brightness & tone patch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

internal val VALID_SELFIE_FLASH_TONES = setOf("white", "warm", "rose", "gold")
internal const val SELFIE_FLASH_SETTLE_MIN_MS = 200
internal const val SELFIE_FLASH_SETTLE_MAX_MS = 1000
internal const val SELFIE_FLASH_SETTLE_DEFAULT_MS = 500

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

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val defaultTone by stringOption(
        key = "defaultTone",
        default = "white",
        values = mapOf(
            "Pure white (#FFFFFF)" to "white",
            "Warm softbox (#FFF3DC)" to "warm",
            "Rose tint (#FFE6EE)" to "rose",
            "Golden hour (#FFE0B2)" to "gold",
        ),
        title = "Default screen-flash color tone",
        description = "Softbox tint applied to Locket's front-camera screen flash.",
        required = true,
    ) { value -> value in VALID_SELFIE_FLASH_TONES }

    val peakBrightness by booleanOption(
        key = "peakBrightness",
        default = true,
        title = "Boost screen brightness to 100%",
        description = "Temporarily sets window screenBrightness to 1.0 before front-camera faux flash and restores immediately afterward.",
        required = false,
    ) { value -> value == null || value == true || value == false }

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
    ) { value -> value == null || value in SELFIE_FLASH_SETTLE_MIN_MS..SELFIE_FLASH_SETTLE_MAX_MS }

    execute {
        val resolvedTone = defaultTone ?: "white"
        if (resolvedTone !in VALID_SELFIE_FLASH_TONES) {
            throw PatchException("defaultTone must be one of $VALID_SELFIE_FLASH_TONES (got '$resolvedTone').")
        }
        val resolvedBoost = peakBrightness ?: true
        val resolvedSettleDelayMs = settleDelayMs ?: SELFIE_FLASH_SETTLE_DEFAULT_MS
        if (resolvedSettleDelayMs !in SELFIE_FLASH_SETTLE_MIN_MS..SELFIE_FLASH_SETTLE_MAX_MS) {
            throw PatchException(
                "settleDelayMs must be within $SELFIE_FLASH_SETTLE_MIN_MS..$SELFIE_FLASH_SETTLE_MAX_MS ms (got $resolvedSettleDelayMs).",
            )
        }

        markFeatureAppliedInMainApplication(PatchFeatureId.SELFIE_SCREEN_FLASH)
        applyPatchDefaultInMainApplication(PatchOptionId.SELFIE_FLASH_TONE, resolvedTone)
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
