package app.sircoderin.patches.openlumen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * `OverlayEngine.installViewLocked(context, matrix)` (obfuscated, `ay1.g` in 0.9.0): creates the full-screen tint view
 * and adds it to the window manager. Class and method names are obfuscated, so this keys on its log message.
 */
internal object InstallOverlayViewFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("wm.addView failed: "),
    ),
)
