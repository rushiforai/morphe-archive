package app.names.patches.meteofrance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

/**
 * Matches the startup splash-screen callback that normally asks the app-open
 * service to display its already-loaded ad.
 *
 * In Météo-France 8.8.0 this method first stops the app-open timeout, then calls
 * IAdsAppOpenService.showAppOpen(). Replacing that call with the ViewModel's
 * onAppOpenDismissed() callback follows the app's normal post-ad continuation,
 * without opening the full-screen ad or leaving the splash screen waiting for it.
 */
private object SplashScreenAppOpenLoadedFingerprint : Fingerprint(
    definingClass = "Lfr/meteo/screens/splashscreen/SplashScreenViewModel;",
    name = "onAppOpenLoaded",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lfr/meteo/appopen/IAdsAppOpenService;",
            name = "showAppOpen",
            parameters = emptyList(),
            returnType = "V",
        ),
    ),
)

@Suppress("unused")
val skipMeteoFranceStartupAdsPatch = patch(
    name = "Skip startup app-open ad",
    description = "Skips the Météo-France splash-screen app-open ad and follows the normal dismissed-ad continuation. Other ad placements are not targeted.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            name = "Météo-France",
            packageName = "fr.meteo",
            targets = listOf(AppTarget(version = "8.8.0")),
        ),
    )

    execute {
        val match = SplashScreenAppOpenLoadedFingerprint.match()
        val showAdCall = match.instructionMatches.single()

        // Keep the original stopAppOpenAdTimeout() call. Replace only the
        // showAppOpen() invocation with the same continuation used after a
        // genuine ad dismissal. Both instructions have the same void return
        // type and one receiver register, so the existing method layout stays
        // intact.
        match.method.replaceInstruction(
            showAdCall.index,
            "invoke-virtual {p0}, Lfr/meteo/screens/splashscreen/SplashScreenViewModel;->onAppOpenDismissed()V",
        )
    }
}
