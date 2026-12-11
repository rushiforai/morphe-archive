package app.d0nj.patches.niagara

import app.d0nj.patches.niagara.Constants.COMPATIBILITY_NIAGARA
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val OPEN_WEATHER_PACKAGE = "uk.co.openweather"
private const val OPEN_WEATHER_ACTIVITY = "$OPEN_WEATHER_PACKAGE.MainActivity"
private const val BREEZY_WEATHER_PACKAGE = "org.breezyweather"
private const val BREEZY_WEATHER_ACTIVITY = "$BREEZY_WEATHER_PACKAGE.ui.main.MainActivity"

@Suppress("unused")
val breezyWeatherLongPressPatch = bytecodePatch(
    name = "Open Breezy Weather",
    description = "Opens Breezy Weather instead of OpenWeather when long-pressing " +
        "the hourly weather strip. Breezy Weather must be installed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NIAGARA)

    execute {
        val (classDef, launchMethod) = findOpenWeatherLaunch()
        val mutableClass = mutableClassDefBy(classDef)
        val mutableMethod = mutableClass.methods.first {
            it.name == launchMethod.name && it.parameterTypes == launchMethod.parameterTypes
        }

        val replacements = mapOf(
            OPEN_WEATHER_PACKAGE to BREEZY_WEATHER_PACKAGE,
            OPEN_WEATHER_ACTIVITY to BREEZY_WEATHER_ACTIVITY,
        )
        val targets = mutableMethod.instructions.mapIndexedNotNull { index, instruction ->
            val value = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
            if (value == null || value !in replacements) return@mapIndexedNotNull null
            Triple(index, value, (instruction as OneRegisterInstruction).registerA)
        }

        targets.sortedByDescending { it.first }.forEach { (index, value, register) ->
            mutableMethod.replaceInstruction(index, "const-string v$register, \"${replacements.getValue(value)}\"")
        }
    }
}

private fun BytecodePatchContext.findOpenWeatherLaunch(): Pair<ClassDef, Method> {
    var match: Pair<ClassDef, Method>? = null
    classDefForEach { classDef ->
        if (match != null) return@classDefForEach
        for (method in classDef.methods) {
            if (method.launchesOpenWeather()) {
                match = classDef to method
                break
            }
        }
    }
    return match ?: throw PatchException("Could not locate the OpenWeather long-press launch")
}

private fun Method.launchesOpenWeather(): Boolean {
    val instructions = implementation?.instructions ?: return false
    val strings = instructions.filterIsInstance<ReferenceInstruction>()
        .mapNotNull { (it.reference as? StringReference)?.string }
    if (OPEN_WEATHER_PACKAGE !in strings) return false
    if (OPEN_WEATHER_ACTIVITY !in strings) return false
    return instructions.filterIsInstance<ReferenceInstruction>()
        .mapNotNull { it.reference as? MethodReference }
        .any { it.definingClass == "Landroid/content/Intent;" && it.name == "setClassName" }
}
