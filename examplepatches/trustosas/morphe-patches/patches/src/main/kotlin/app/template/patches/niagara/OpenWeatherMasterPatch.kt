package app.template.patches.niagara

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.COMPATIBILITY_NIAGARA
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val OPEN_WEATHER_PACKAGE = "uk.co.openweather"
private const val OPEN_WEATHER_ACTIVITY = "uk.co.openweather.MainActivity"

// WeatherMaster's launcher activity. Its class name is the same in the Play Store build,
// only the application id (package) differs.
private const val WEATHERMASTER_PACKAGE = "com.pranshulgg.weather_master_app"
private const val WEATHERMASTER_ACTIVITY = "com.pranshulgg.weather_master_app.MainActivity"

@Suppress("unused")
val openWeatherMasterPatch = patch(
    name = "Open WeatherMaster",
    description = "Opens WeatherMaster instead of OpenWeather when long-pressing " +
        "the hourly weather strip. WeatherMaster must be installed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NIAGARA)

    val weatherMasterPackage by stringOption(
        key = "weatherMasterPackage",
        default = WEATHERMASTER_PACKAGE,
        values = mapOf(
            "WeatherMaster (GitHub / F-Droid)" to WEATHERMASTER_PACKAGE,
            "WeatherMaster (Play Store)" to "com.pranshulgg.weather_master",
        ),
        title = "WeatherMaster package",
        description = "Which WeatherMaster build to open.",
        required = true,
    )

    execute {
        val replacements = mapOf(
            OPEN_WEATHER_PACKAGE to (weatherMasterPackage ?: WEATHERMASTER_PACKAGE),
            OPEN_WEATHER_ACTIVITY to WEATHERMASTER_ACTIVITY,
        )

        val method = OpenWeatherLaunchFingerprint.method
        val targets = method.instructions.toList().mapIndexedNotNull { index, instruction ->
            val value = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
            if (value == null || value !in replacements) return@mapIndexedNotNull null
            Triple(index, value, (instruction as OneRegisterInstruction).registerA)
        }
        if (targets.isEmpty()) throw PatchException("OpenWeather launch strings not found")

        targets.forEach { (index, value, register) ->
            method.replaceInstruction(index, "const-string v$register, \"${replacements.getValue(value)}\"")
        }
    }
}
