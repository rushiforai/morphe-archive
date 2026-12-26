package app.template.patches.qfxcinemas.firebase

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_QFX_CINEMAS

@Suppress("unused")
val disableFirebaseRemoteConfigFetchPatch = patch(
    name = "Disable QFX Firebase Remote Config fetch",
    description = "Skips Firebase Remote Config activation so remote feature flags keep local defaults. Server-side enforcement is unaffected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_QFX_CINEMAS)

    execute {
        // Return Tasks.forResult(Boolean.FALSE) without activating fetched config.
        FetchAndActivateRemoteConfigFingerprint.method.addInstructions(
            0,
            """
                sget-object t0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-static { t0 }, Lcom/google/android/gms/tasks/Tasks;->forResult(Ljava/lang/Object;)Lcom/google/android/gms/tasks/Task;
                move-result-object t0
                return-object t0
            """,
        )
    }
}
