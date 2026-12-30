package app.template.patches.tv2play.misc.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_TV2PLAY
import app.template.patches.shared.addInstructionsChecked

internal const val TV2PLAY_MAIN_MODEL = "Ldk/tv2/tv2play/ui/main/MainActivityViewModel;"

internal object CheckUpdatePromptFingerprint : Fingerprint(
    definingClass = TV2PLAY_MAIN_MODEL,
    name = "checkUpdatePrompt",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/Continuation;"),
)

// 2026-12-23, 2026.12-1: ends the way stock does when the server has no prompt. The service status screen is separate.
@Suppress("unused")
val disableUpdatePromptsPatch = bytecodePatch(
    name = "Disable update prompts",
    description = "Disables the optional update prompt.",
) {
    compatibleWith(COMPATIBILITY_TV2PLAY)

    execute {
        CheckUpdatePromptFingerprint.method.addInstructionsChecked(
            0,
            """
                sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object v0
            """,
        )
    }
}
