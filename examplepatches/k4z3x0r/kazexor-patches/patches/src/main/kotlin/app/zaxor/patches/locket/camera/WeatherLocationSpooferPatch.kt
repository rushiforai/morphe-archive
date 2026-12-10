/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/WeatherLocationSpooferPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Live Weather & Location Overlay Spoofer

package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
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
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import com.android.tools.smali.dexlib2.Opcode

private const val OVERLAY_FALLBACK_CLASS = "Lapp/zaxor/extension/locket/LocketOverlayFallback;"

private val reverseGeocodeResponseCtorFingerprint = Fingerprint(
    definingClass = "Lexpo/modules/location/records/ReverseGeocodeResponse;",
    name = "<init>",
    parameters = listOf("Landroid/location/Address;"),
    returnType = "V",
)

private val ALLOWED_WEATHER_CONDITIONS = setOf(
    "Clear",
    "PartlyCloudy",
    "Cloudy",
    "Rain",
    "HeavyRain",
    "Thunderstorms",
    "Snow",
    "HeavySnow",
    "Foggy",
)

/**
 * Attachment: Shares `ReactNativeFirebaseFunctionsModule.httpsCallable` / `httpsCallableFromUrl`
 * hook via `fixWeatherLocationOverlaysPatch` -> `LocketOverlayFallback`.
 * Mechanism: Lets users inject custom temperature (`-30..+50 C`), WeatherKit condition icon,
 * day/night flag, and custom place names (with 1-tap world city presets) directly into Locket's
 * native Weather & Location overlays live.
 */
@Suppress("unused")
val weatherLocationSpooferPatch = patch(
    name = "Weather & location overlay spoofer",
    description = "Spoof custom temperature, weather condition icons, day/night state, and custom city names inside Locket's live Weather & Location overlays. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, fixWeatherLocationOverlaysPatch)

    val spoofWeatherEnabled by booleanOption(
        key = "spoofWeatherEnabled",
        default = false,
        title = "Default spoof Weather enabled",
        description = "Initial state of Weather overlay spoofing when feature is toggled ON.",
        required = false,
    )

    val spoofWeatherTempC by intOption(
        key = "spoofWeatherTempC",
        default = 22,
        title = "Default spoofed temperature (°C)",
        description = "Initial Celsius temperature (-30..50) shown on spoofed Weather stickers.",
        required = false,
    ) { value -> value != null && value in -30..50 }

    val spoofWeatherCondition by stringOption(
        key = "spoofWeatherCondition",
        default = "Clear",
        values = mapOf(
            "Clear Sky" to "Clear",
            "Partly Cloudy" to "PartlyCloudy",
            "Cloudy" to "Cloudy",
            "Rain" to "Rain",
            "Heavy Rain" to "HeavyRain",
            "Thunderstorms" to "Thunderstorms",
            "Snow" to "Snow",
            "Heavy Snow" to "HeavySnow",
            "Foggy" to "Foggy",
        ),
        title = "Default spoofed weather condition",
        description = "Initial WeatherKit icon code shown on spoofed Weather stickers.",
        required = false,
    ) { value -> value in ALLOWED_WEATHER_CONDITIONS }

    val spoofWeatherDaylight by booleanOption(
        key = "spoofWeatherDaylight",
        default = true,
        title = "Default daytime weather icon",
        description = "ON shows daytime sun icons; OFF shows nighttime moon icons.",
        required = false,
    )

    val spoofLocationEnabled by booleanOption(
        key = "spoofLocationEnabled",
        default = false,
        title = "Default spoof Location enabled",
        description = "Initial state of custom Location search spoofing when feature is toggled ON.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WEATHER_LOCATION_SPOOFER)

        val resolvedCond = (spoofWeatherCondition ?: "Clear").takeIf { it in ALLOWED_WEATHER_CONDITIONS } ?: "Clear"
        val resolvedTemp = (spoofWeatherTempC ?: 22).coerceIn(-30, 50)
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_WEATHER_ENABLED, (spoofWeatherEnabled ?: false).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_WEATHER_TEMP_C, resolvedTemp.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_WEATHER_CONDITION, resolvedCond)
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_WEATHER_DAYLIGHT, (spoofWeatherDaylight ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_LOCATION_ENABLED, (spoofLocationEnabled ?: false).toString())

        // Rewrite Expo's ReverseGeocodeResponse right before constructor return so swiping onto
        // the Location overlay pill displays the spoofed place immediately without manual search.
        val rgMethod = reverseGeocodeResponseCtorFingerprint.method
        val hookedRg = app.zaxor.patches.shared.insertSafeReturnVoidHook(
            rgMethod,
            "invoke-static/range {p0 .. p0}, $OVERLAY_FALLBACK_CLASS->onReverseGeocodeResponseCreated(Ljava/lang/Object;)V",
            "LocketWeather/ReverseGeocodeCtor",
            0,
        )
        require(hookedRg > 0) { "ReverseGeocodeResponse.<init>(Address) missing return-void" }
    }
}
