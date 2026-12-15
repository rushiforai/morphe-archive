package app.dutchpharaoh.patches.gearslip.routes

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

/**
 * `TemplatePartsKt.AutoStartButton`'s countdown: fills the Go button of a route preview over
 * 5 seconds, then clicks it ("auto-start").
 */
internal object AutoStartCountdownFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("auto-start"),
    ),
)

@Suppress("unused")
val noRouteAutoStartPatch = patch(
    name = "No route auto-start",
    description = "Removes the 5-second countdown on the Go button of a route preview (alternative routes in Waze), " +
        "so the route only starts when you tap Go, as in Android Auto.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    execute {
        AutoStartCountdownFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object v0
            """,
        )
    }
}
