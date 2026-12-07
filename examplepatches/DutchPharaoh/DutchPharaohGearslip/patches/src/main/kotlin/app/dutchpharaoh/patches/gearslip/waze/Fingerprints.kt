package app.dutchpharaoh.patches.gearslip.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val CAR_APP_CONNECTION = "Lapp/seb3thehacker/gearslip/host/CarAppConnection;"

/**
 * The pan and zoom callback of the car map surface.
 *
 * Gearslip 0.4.0-alpha feeds Compose's detectTransformGestures into this callback. For every
 * movement it first calls `CarAppConnection.surfaceScroll(dx, dy)` when the centroid moved,
 * then `CarAppConnection.surfaceScale(focusX, focusY, zoom)` when the zoom is not 1.
 *
 * R8 merges this lambda into an unrelated synthetic class, so only the calls are matched.
 */
internal object SurfaceTransformFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
    ),
    filters = listOf(
        methodCall(
            definingClass = CAR_APP_CONNECTION,
            name = "surfaceScroll",
            parameters = listOf("F", "F"),
            returnType = "V",
        ),
        methodCall(
            definingClass = CAR_APP_CONNECTION,
            name = "surfaceScale",
            parameters = listOf("F", "F", "F"),
            returnType = "V",
        ),
    ),
)
