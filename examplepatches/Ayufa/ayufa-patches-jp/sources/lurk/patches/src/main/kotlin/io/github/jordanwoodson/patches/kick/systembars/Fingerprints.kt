package io.github.jordanwoodson.patches.kick.systembars

import app.morphe.patcher.Fingerprint

// React Native keeps its class and method names in Kick, so these match by name and full signature.
internal const val WINDOW = "Landroid/view/Window;"

/** React Native's edge-to-edge setup of a window: transparent bars, their contrast and the buttons' colour. */
internal const val ENABLE_EDGE_TO_EDGE = "Lcom/facebook/react/views/view/WindowUtilKt;->enableEdgeToEdge($WINDOW)V"

/** Smali descriptor of the extension's system bars class. */
internal const val KICK_SYSTEM_BARS = "Lio/github/jordanwoodson/extension/shared/kick/KickSystemBars;"

/** Called from the activity's onCreate: decides whether the app is edge to edge and sets up the main window. */
internal object ActivityEdgeToEdgeFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/react/views/view/WindowUtilKt;", name = "updateEdgeToEdgeFeatureFlag",
    returnType = "V", parameters = listOf("Landroid/app/Activity;"),
)

/** A React Native modal's window, set up when the modal is shown and when its properties change. */
internal object ModalWindowFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/react/views/modal/ReactModalHostView;", name = "updateProperties",
    returnType = "V", parameters = emptyList(),
)
