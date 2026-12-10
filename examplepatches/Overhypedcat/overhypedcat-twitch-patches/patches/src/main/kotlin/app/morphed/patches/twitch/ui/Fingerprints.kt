package app.morphed.patches.twitch.ui

import app.morphe.patcher.Fingerprint

/**
 * React Native begins loading Twitch's script (the Home and stream screens): the Interface script goes first. React
 * Native's own class, kept by name.
 */
object ReactInstanceLoadJSBundleFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/react/runtime/ReactInstance;",
    name = "loadJSBundle",
    returnType = "V",
    parameters = listOf("Lcom/facebook/react/bridge/JSBundleLoader;"),
)
