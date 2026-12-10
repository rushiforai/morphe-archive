package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

private object InAppUpdaterCheckFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/messenger/app/update/InAppUpdater;",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Lcom/facebook/messenger/app/update/InAppUpdater;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function1;",
        "Z",
    ),
)

private object InAppUpdaterStartFlowFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/messenger/app/update/InAppUpdater;",
    returnType = "Z",
    filters = listOf(
        string("Play Core didn't start the in-app update flow"),
    ),
)

@Suppress("unused")
val messengerDisableUpdatePromptsPatch = patch(
    name = "Disable update prompts",
    description = "Blocks Messenger's in-app Play Core update prompts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        attachMessengerSettings("attachDisableUpdates")

        check(InAppUpdaterCheckFingerprint.matchAll(1..1).size == 1)
        InAppUpdaterCheckFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $MESSENGER_CLEAN_UI->disableUpdatePrompts()Z
                move-result v0
                if-eqz v0, :aqua_allow_update_check
                return-void
                :aqua_allow_update_check
                nop
            """.trimIndent(),
        )

        check(InAppUpdaterStartFlowFingerprint.matchAll(1..1).size == 1)
        InAppUpdaterStartFlowFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $MESSENGER_CLEAN_UI->disableUpdatePrompts()Z
                move-result v0
                if-eqz v0, :aqua_allow_update_flow
                const/4 v0, 0x0
                return v0
                :aqua_allow_update_flow
                nop
            """.trimIndent(),
        )
    }
}
