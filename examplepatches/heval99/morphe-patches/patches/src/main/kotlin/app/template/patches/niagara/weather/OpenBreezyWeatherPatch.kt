// Based on d0nj/morphe-patches (GPL-3.0), https://github.com/d0nj/morphe-patches:
// patches/src/main/kotlin/app/d0nj/patches/niagara/BreezyWeatherLongPressPatch.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: re-anchored, checked instruction helpers.

package app.template.patches.niagara.weather

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_NIAGARA
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val BREEZY_PACKAGE = "org.breezyweather"
private const val BREEZY_ACTIVITY = "org.breezyweather.ui.main.MainActivity"

/**
 * The long press on the hourly weather strip starts OpenWeather's launcher activity by explicit
 * class name. The package and activity strings passed to setClassName are swapped for Breezy
 * Weather's, so the same intent (MAIN, LAUNCHER, Niagara's own start helper) opens Breezy Weather.
 */
@Suppress("unused")
val openBreezyWeatherPatch = bytecodePatch(
    name = "Open Breezy Weather",
    description = "Long-pressing the hourly weather opens Breezy Weather instead of OpenWeather.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NIAGARA)

    execute {
        val method = OpenWeatherLaunchFingerprint.method
        val (packageName, activity, _, setClassName) = OpenWeatherLaunchFingerprint.instructionMatches
        val packageRegister = (packageName.instruction as OneRegisterInstruction).registerA
        val activityRegister = (activity.instruction as OneRegisterInstruction).registerA
        val call = setClassName.instruction as FiveRegisterInstruction
        if (call.registerCount != 3 || call.registerD != packageRegister || call.registerE != activityRegister) {
            throw PatchException("setClassName no longer takes the OpenWeather package and activity strings")
        }
        method.replaceInstruction(activity.index, "const-string v$activityRegister, \"$BREEZY_ACTIVITY\"")
        method.replaceInstruction(packageName.index, "const-string v$packageRegister, \"$BREEZY_PACKAGE\"")
    }
}
