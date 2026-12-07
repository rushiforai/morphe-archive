// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/WeatherLocationSpooferPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Live Weather & Location overlay spoofer
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (Weather & Location overlay spoofer concept & LocketOverlaySpooferDialog)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.Opcode
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAPTIONS
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.containsCallToMethod
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

private const val OVERLAY_FALLBACK_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketOverlayFallback;"

private val reverseGeocodeResponseCtorFingerprint = Fingerprint(
    definingClass = "Lexpo/modules/location/records/ReverseGeocodeResponse;",
    name = "<init>",
    parameters = listOf("Landroid/location/Address;"),
    returnType = "V",
)

private val ALLOWED_WEATHER_CONDITIONS = setOf(
    "clear",
    "partly_cloudy",
    "cloudy",
    "rain",
    "heavy_rain",
    "thunderstorm",
    "snow",
    "fog",
)

/**
 * Attachment: Shares `ReactNativeFirebaseFunctionsModule.httpsCallable` / `httpsCallableFromUrl`
 * hook via `fixWeatherLocationOverlaysPatch` -> `LocketOverlayFallback`.
 * Mechanism: Lets users inject custom temperature (`-30..+50 °C`), WeatherKit condition icon,
 * day/night flag, and custom place names (with 1-tap world city presets) directly into Locket's
 * native Weather & Location overlays live.
 * Constraint: Depends on `fixWeatherLocationOverlaysPatch` so `LocketOverlayFallback` is always
 * installed; live toggleable in Akira Patches Settings (default OFF) and directly launchable from
 * the `Akira Patches` section in Locket's in-app Captions picker.
 */
@Suppress("unused")
val weatherLocationSpooferPatch = patch(
    name = "Weather & location overlay spoofer",
    description = "Spoof custom temperature, weather condition icons, day/night state, and custom city names inside Locket's live Weather & Location overlays via Akira Patches Settings or the in-app Captions picker shortcut. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAPTIONS)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch, fixWeatherLocationOverlaysPatch)

    val spoofWeatherEnabled by booleanOption(
        key = "spoofWeatherEnabled",
        default = true,
        title = "Default spoof Weather enabled",
        description = "Initial state of Weather overlay spoofing when feature is toggled ON.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val spoofWeatherTempC by intOption(
        key = "spoofWeatherTempC",
        default = 22,
        title = "Default spoofed temperature (°C)",
        description = "Initial Celsius temperature (-30..50) shown on spoofed Weather stickers.",
        required = false,
    ) { value -> value == null || value in -30..50 }

    val spoofWeatherCondition by stringOption(
        key = "spoofWeatherCondition",
        default = "clear",
        values = mapOf(
            "Clear Sky" to "clear",
            "Partly Cloudy" to "partly_cloudy",
            "Cloudy" to "cloudy",
            "Rain" to "rain",
            "Heavy Rain" to "heavy_rain",
            "Thunderstorm" to "thunderstorm",
            "Snow" to "snow",
            "Fog" to "fog",
        ),
        title = "Default spoofed weather condition",
        description = "Initial weather condition icon shown on spoofed Weather stickers.",
        required = false,
    ) { value -> value == null || value in ALLOWED_WEATHER_CONDITIONS }

    val spoofWeatherDaylight by booleanOption(
        key = "spoofWeatherDaylight",
        default = true,
        title = "Default daytime weather icon",
        description = "ON shows daytime sun icons; OFF shows nighttime moon icons.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val spoofLocationEnabled by booleanOption(
        key = "spoofLocationEnabled",
        default = false,
        title = "Default spoof Location enabled",
        description = "Initial state of custom Location search spoofing when feature is toggled ON.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WEATHER_LOCATION_SPOOFER)

        val resolvedCond = (spoofWeatherCondition ?: "clear").takeIf { it in ALLOWED_WEATHER_CONDITIONS } ?: "clear"
        val resolvedTemp = (spoofWeatherTempC ?: 22).coerceIn(-30, 50)
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_WEATHER_ENABLED, (spoofWeatherEnabled ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_WEATHER_TEMP_C, resolvedTemp.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_WEATHER_CONDITION, resolvedCond)
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_WEATHER_DAYLIGHT, (spoofWeatherDaylight ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_LOCATION_ENABLED, (spoofLocationEnabled ?: false).toString())

        // Rewrite Expo's ReverseGeocodeResponse right before constructor return so swiping onto
        // the live Location overlay pill displays the spoofed place immediately without manual search.
        val rgMethod = reverseGeocodeResponseCtorFingerprint.method
        if (!rgMethod.containsCallToMethod(OVERLAY_FALLBACK_CLASS, "onReverseGeocodeResponseCreated")) {
            val retIndices = rgMethod.instructions
                .withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
                .reversed()
            if (retIndices.isEmpty()) {
                throw PatchException("ReverseGeocodeResponse.<init>(Address) missing return-void.")
            }
            for (retIdx in retIndices) {
                rgMethod.addInstructions(
                    retIdx,
                    "invoke-static/range {p0 .. p0}, $OVERLAY_FALLBACK_CLASS->onReverseGeocodeResponseCreated(Ljava/lang/Object;)V",
                )
            }
        }

        queueBundleMutations(
            "Weather & location overlay spoofer",
            HermesMutation.InjectCaptionsPickerShortcuts,
        )
    }
}
