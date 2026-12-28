package app.laftel.patches.interaction.swipe

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * React Native Gesture Handler: the handler factories' shared `setConfig(handler, config)` (R8
 * merged; one branch per gesture). Only its `PanGestureHandler` branch reads "activeOffsetYStart"
 * (dexsearch strxref, 3.126.0 and 3.124.0). `config` is the JS gesture's config.
 */
internal object PanGestureSetConfigFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Lcom/facebook/react/bridge/ReadableMap;"),
    filters = listOf(
        string("activeOffsetYStart"),
    ),
)
