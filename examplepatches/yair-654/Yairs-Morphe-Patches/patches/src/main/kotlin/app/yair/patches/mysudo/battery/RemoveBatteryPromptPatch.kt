package app.yair.patches.mysudo.battery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.yair.patches.mysudo.shared.Constants.COMPATIBILITY_MYSUDO
import app.yair.patches.mysudo.shared.UNIT

/** Decides each time the app is opened whether to show the battery popup. */
object ShowBatteryPromptFingerprint : Fingerprint(
    definingClass = "Lcom/anonyome/mysudo/features/batterysave/BatterySavePromptDialogKt\$BatterySavePromptDialog\$1\$1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

@Suppress("unused")
val removeBatteryPromptPatch = patch(
    name = "Remove battery popup",
    description = "The popup that keeps asking to turn off battery optimization never shows. If calls or messages come " +
        "late, you can still allow background use in Android's settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MYSUDO)

    execute {
        ShowBatteryPromptFingerprint.method.addInstructions(
            0,
            """
                sget-object t0, $UNIT
                return-object t0
            """,
        )
    }
}
