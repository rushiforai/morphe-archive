package app.yair.patches.mysudo.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.yair.patches.mysudo.shared.AppOnCreateFingerprint
import app.yair.patches.mysudo.shared.Constants.COMPATIBILITY_MYSUDO

@Suppress("unused")
val removeMarketingPatch = patch(
    name = "Remove marketing tracker",
    description = "Turns off Braze, which reports how you use the app and sends marketing messages.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MYSUDO)

    execute {
        // The marketing switch in Settings stays as it is: it's saved in the account, so the original app would get it too.
        BuildBrazeConfigFingerprint.method.addInstructions(
            0,
            """
                const/4 t0, 0x0
                return-object t0
            """,
        )

        // Braze has its own switch for all of its connections. A second lock, in case another part of the app starts it.
        AppOnCreateFingerprint.method.addInstructions(
            0,
            """
                sget-object t0, Lcom/braze/Braze;->Companion:Lcom/braze/Braze${'$'}Companion;
                const/4 t1, 0x1
                invoke-virtual { t0, t1 }, Lcom/braze/Braze${'$'}Companion;->setOutboundNetworkRequestsOffline(Z)V
            """,
        )
    }
}
