package app.d0nj.patches.niagara

import app.d0nj.patches.niagara.Constants.COMPATIBILITY_NIAGARA
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val OPEN_WEATHER_PACKAGE = "uk.co.openweather"
private const val BREEZY_WEATHER_PACKAGE = "org.breezyweather"

private object OpenWeatherLaunchFingerprint : Fingerprint(
    filters = listOf(
        string(OPEN_WEATHER_PACKAGE),
        string("$OPEN_WEATHER_PACKAGE.MainActivity", MatchAfterImmediately()),
        string("android.intent.action.MAIN"),
        methodCall(
            "Landroid/content/Intent;->setClassName(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;",
            Opcode.INVOKE_VIRTUAL,
        ),
        string("android.intent.category.LAUNCHER"),
    ),
)

@Suppress("unused")
val breezyWeatherLongPressPatch = bytecodePatch(
    name = "Open Breezy Weather",
    description = "Opens Breezy Weather instead of OpenWeather when long-pressing " +
        "the hourly weather strip. Breezy Weather must be installed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NIAGARA)

    execute {
        val launch = OpenWeatherLaunchFingerprint.matchAll(1..1).single()
        val (packageName, activity, _, setClassName) = launch.instructionMatches
        val packageRegister = (packageName.instruction as OneRegisterInstruction).registerA
        val activityRegister = (activity.instruction as OneRegisterInstruction).registerA
        val call = setClassName.instruction as FiveRegisterInstruction
        if (call.registerD != packageRegister || call.registerE != activityRegister) {
            throw PatchException("Unexpected OpenWeather launch arguments")
        }

        launch.method.replaceInstruction(
            activity.index,
            "const-string v$activityRegister, \"$BREEZY_WEATHER_PACKAGE.ui.main.MainActivity\"",
        )
        launch.method.replaceInstruction(packageName.index, "const-string v$packageRegister, \"$BREEZY_WEATHER_PACKAGE\"")
    }
}
