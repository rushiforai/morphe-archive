package app.leoo0x1.patches.discord.telemetry

import app.leoo0x1.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.leoo0x1.patches.discord.shared.firstArgumentRegister
import app.leoo0x1.patches.discord.shared.indexOfMethodCall
import app.leoo0x1.patches.discord.shared.mutableMethod
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch

/**
 * Discord initialises Sentry itself and passes the DSN of one of its three projects
 * (stable, alpha/beta, staff). It already passes an empty DSN for debug builds, which
 * makes the SDK install a no-op hub: every Sentry call stays valid, but no event is
 * ever serialised or sent.
 *
 * Skipping the initialisation entirely hangs the React Native bootstrap, so the DSN is
 * emptied the same way Discord's own debug path does it.
 */
@Suppress("unused")
val disableSentryPatch = patch(
    name = "Disable Sentry crash reporting",
    description = "Stops crash reports, breadcrumbs and logcat buffers from being sent to " +
        "Sentry by initialising the SDK with an empty DSN, the same way Discord's debug " +
        "builds do. The SDK stays initialised, so nothing else breaks."
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    execute {
        val initLambda = mutableMethod(
            "Lcom/discord/crash_reporting/CrashReporting;",
            "init\$lambda\$0"
        )

        val setDsnIndex = initLambda.indexOfMethodCall(
            "Lio/sentry/w5;",
            "setDsn",
            "Ljava/lang/String;"
        )
        if (setDsnIndex < 0) throw PatchException("CrashReporting does not set a Sentry DSN.")

        val optionsRegister = initLambda.firstArgumentRegister(setDsnIndex)

        initLambda.addInstruction(setDsnIndex, "const-string v0, \"\"")
        initLambda.replaceInstruction(
            setDsnIndex + 1,
            "invoke-virtual {v$optionsRegister, v0}, Lio/sentry/w5;->setDsn(Ljava/lang/String;)V"
        )
    }
}
