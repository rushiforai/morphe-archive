package app.polishapps.patches.onet.wall

import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.poczta.shared.methodIn
import app.polishapps.patches.shared.Constants.COMPATIBILITY_ONET
import app.polishapps.patches.shared.prependReturn

private const val STARTUP = "Lpl/rasp/premium/onet/services/appstartup/StartupCoordinator;"
private const val MAIL_GATE = "Lpl/rasp/premium/onet/mail/presentation/entrygate/MailEntryGateViewModel;"
private const val MAIL = "Lpl/rasp/premium/onet/mail/presentation/MailViewModel;"

@Suppress("unused")
val skipSubscriptionWallPatch = bytecodePatch(
    name = "Skip subscription screen",
    description = "Opens the app without the subscription offer that newer accounts cannot close, as older " +
        "accounts do. The account is not marked as subscribed, so paid content stays paid.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ONET)

    execute {
        // Do not turn off the app's own gate flag instead: with it off, article pages are told that the
        // reader is a subscriber. Only the screens are skipped here.
        methodIn(STARTUP, "subscription step") { it.name == "resolveSubscriptionGateStep" }.prependReturn(
            """
            invoke-direct { p0 }, $STARTUP->resolveGateDisabledStep()V
            return-void
            """,
        )

        methodIn(MAIL_GATE, "mail gate") { it.name == "requiresSubscriptionGate" && it.returnType == "Z" }
            .prependReturn(
                """
                const/4 v0, 0x0
                return v0
                """,
            )

        methodIn(MAIL_GATE, "mail gate at start") { it.name == "awaitSubscriptionGateRequired" }.prependReturn(
            """
            sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            return-object v0
            """,
        )

        // Mail-only accounts behind the gate get the button to the rest of the app hidden.
        methodIn(MAIL, "app switcher") { it.name == "hidesSuperAppEntry" && it.returnType == "Z" }.prependReturn(
            """
            const/4 v0, 0x0
            return v0
            """,
        )
    }
}
