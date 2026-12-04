package app.template.patches.flashscore.misc.update

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FLASHSCORE
import app.template.patches.shared.addInstructionsChecked

// 26.12.1 asks Google Play for update info in EventListActivity.onCreate/onResume and attaches only
// a success listener, which starts an immediate or flexible update flow. A failed Task never reaches
// that listener, so the app behaves as if no update were available.
@Suppress("unused")
val disableUpdatePromptsPatch = bytecodePatch(
    name = "Disable update prompts",
    description = "Disables the update prompts.",
) {
    compatibleWith(COMPATIBILITY_FLASHSCORE)

    execute {
        // v0 is a free local at entry (the stock body writes it first); p0 is the manager.
        AppUpdateInfoFingerprint.method.addInstructionsChecked(
            0,
            """
                new-instance v0, Ljava/lang/Exception;
                invoke-direct {v0}, Ljava/lang/Exception;-><init>()V
                invoke-static {v0}, Lcom/google/android/gms/tasks/Tasks;->forException(Ljava/lang/Exception;)Lcom/google/android/gms/tasks/Task;
                move-result-object v0
                return-object v0
            """.trimIndent()
        )
    }
}
