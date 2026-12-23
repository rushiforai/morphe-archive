package io.github.slyakotdev.patches.logicgames.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * The Xamarin-generated application wrapper's `onCreate()` (matched by its call to
 * the native `n_onCreate()`), for whichever LogicGames-family app is being patched
 * ([LogicGamesProfile.applicationClass] differs per app).
 *
 * The Remove ads patch hooks this to register the extension's window-insets
 * padding before any activity is created.
 */
internal fun applicationOnCreateFingerprint(definingClass: String): Fingerprint = Fingerprint(
    definingClass = definingClass,
    name = "onCreate",
    isStatic = false,
    parameters = listOf(),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = definingClass,
            name = "n_onCreate",
            parameters = listOf(),
        ),
    ),
)
