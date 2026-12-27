package app.names.patches.meteofrance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch

private const val SPLASH = "Lfr/meteo/screens/splashscreen/SplashScreenViewModel;"

private object AppOpenPhase : Fingerprint(
    definingClass = SPLASH,
    name = "showAppOpenAd",
    parameters = listOf("Landroid/app/Activity;"),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = SPLASH,
            name = "advance",
            parameters = listOf("Lfr/meteo/screens/splashscreen/SplashScreenViewModel\$SplashPhase;"),
            returnType = "V",
        ),
    ),
)

@Suppress("unused")
val skipMeteoFranceStartupAdsPatch = patch(
    name = "Skip startup app-open ad",
    description = "Continues past the splash ad without waiting for a callback from the no-op ad service.",
    default = true,
) {
    compatibleWith(meteoFranceCompatibility)

    execute {
        // Preserve the phase guard and transition. NoOpAppOpenService never
        // sends a loaded callback, so finish before starting the load coroutine.
        val match = AppOpenPhase.match()
        val start = match.instructionMatches.single().index + 1
        val size = requireNotNull(match.method.implementation).instructions.size
        match.method.removeInstructions(start, size - start)
        match.method.addInstructions(start, """
            invoke-virtual {p0}, $SPLASH->onAppOpenDismissed()V
            return-void
        """.trimIndent())
    }
}
