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

private object NavigateToHome : Fingerprint(
    definingClass = SPLASH,
    name = "navigateToHome",
    parameters = emptyList(),
    returnType = "V",
)

val skipMeteoFranceStartupAdsPatch = patch(
    name = "Skip startup app-open ad",
    description = "Opens Home after the splash checks without waiting for ad loading or dismissal.",
    default = true,
) {
    compatibleWith(meteoFranceCompatibility)

    execute {
        // Keep the phase guard and APP_OPEN transition. The no-op service sends
        // no callback (10.7 s timeout), and onAppOpenDismissed waits
        // 750 ms on the dismissal path. Use the same cleanup as NavigateToHome.
        val home = NavigateToHome.match().method
        val match = AppOpenPhase.match()
        val start = match.instructionMatches.single().index + 1
        val size = requireNotNull(match.method.implementation).instructions.size
        match.method.removeInstructions(start, size - start)
        match.method.addInstructions(start, """
            invoke-direct {p0}, $SPLASH->${home.name}()V
            return-void
        """.trimIndent())
    }
}
