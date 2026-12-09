// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/FixWeatherLocationOverlaysPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Restore Weather & Location overlays broken by Play Integrity / App Check
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (ReactNativeFirebaseFunctionsModule fallback & reCAPTCHA guard concept)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.Opcode
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAPTIONS
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_OVERLAY_FALLBACK_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.containsCallToMethod
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hookBeforeAllReturns
import io.github.ryuuseiakira.locket.patches.shared.installOverlayFallbackCallableHook
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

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
 * Attachment:
 * - `ReactNativeFirebaseFunctionsModule.httpsCallable` & `httpsCallableFromUrl` (native DEX hook).
 * - `Lexpo/modules/location/records/ReverseGeocodeResponse;.<init>(Address)V` (label-safe return hook).
 * - `androidLocationCaptionRecaptchaEnabled` and `InjectCaptionsPickerShortcuts` inside Hermes HBC v96.
 * Mechanism:
 * 1. Restores live Weather (Open-Meteo -> MET Norway -> wttr.in failover with stale-while-revalidate)
 *    and Location search (OpenStreetMap Photon -> Nominatim) overlays broken by Play Integrity /
 *    Firebase App Check on re-signed APKs, while guarding `androidLocationCaptionRecaptchaEnabled` -> `false`.
 * 2. Enables live Weather & Location overlay spoofing (custom temperature `-30..+50 °C`, WeatherKit
 *    condition icon, day/night flag, and custom city names via `ReverseGeocodeResponse` rewrite and
 *    the in-app Captions picker shortcut).
 * Constraint: Requires `>= 3` local registers on `httpsCallable` / `httpsCallableFromUrl`; both
 * `FIX_WEATHER_LOCATION_OVERLAYS` (default ON) and `WEATHER_LOCATION_SPOOFER` (default OFF) remain
 * independently live-toggleable in Akira Patches Settings.
 */
@Suppress("unused")
val fixWeatherLocationOverlaysPatch = patch(
    name = "Fix & spoof Weather & Location overlays",
    description = "Restores live Weather (Open-Meteo / MET Norway / wttr.in failover) and Location search (OpenStreetMap Photon / Nominatim) overlays broken by App Check, and adds live Weather & Location spoofing (custom temperature, condition icons, day/night, and city names). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAPTIONS)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val spoofWeatherEnabled by booleanOption(
        key = "spoofWeatherEnabled",
        default = true,
        title = "Default spoof Weather enabled",
        description = "Initial state of Weather overlay spoofing when the spoofer toggle is ON.",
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
        description = "Initial state of custom Location search spoofing when the spoofer toggle is ON.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FIX_WEATHER_LOCATION_OVERLAYS)
        markFeatureAppliedInMainApplication(PatchFeatureId.WEATHER_LOCATION_SPOOFER)

        val resolvedCond = (spoofWeatherCondition ?: "clear").takeIf { it in ALLOWED_WEATHER_CONDITIONS } ?: "clear"
        val resolvedTemp = (spoofWeatherTempC ?: 22).coerceIn(-30, 50)
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_WEATHER_ENABLED, (spoofWeatherEnabled ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_WEATHER_TEMP_C, resolvedTemp.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_WEATHER_CONDITION, resolvedCond)
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_WEATHER_DAYLIGHT, (spoofWeatherDaylight ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.SPOOF_LOCATION_ENABLED, (spoofLocationEnabled ?: false).toString())

        installOverlayFallbackCallableHook()

        // Rewrite Expo's ReverseGeocodeResponse right before every constructor return (label-safe)
        // so swiping onto the live Location overlay pill displays the spoofed place immediately.
        val rgMethod = reverseGeocodeResponseCtorFingerprint.method
        if (!rgMethod.containsCallToMethod(LOCKET_OVERLAY_FALLBACK_CLASS, "onReverseGeocodeResponseCreated")) {
            rgMethod.hookBeforeAllReturns(Opcode.RETURN_VOID) { _, _ ->
                "invoke-static/range {p0 .. p0}, $LOCKET_OVERLAY_FALLBACK_CLASS->onReverseGeocodeResponseCreated(Ljava/lang/Object;)V"
            }
        }

        queueBundleMutations(
            "Fix & spoof Weather & Location overlays",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidLocationCaptionRecaptchaEnabled",
                configKey = "android_location_caption_recaptcha_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.InjectCaptionsPickerShortcuts,
        )
    }
}
