package app.template.patches.vianet.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val bypassForcedInAppUpdatePatch = patch(
    name = "Bypass forced Vianet in-app update",
    description = "Short-circuits the Play Core update callback and calls the app's normal completion handler directly so Splash resumes into the app instead of blocking on a forced update.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        InAppUpdateBypassFingerprint.method.addInstructions(
            0,
            """
                iget-object t0, p0, Lf8/a;->r:Lf8/c;
                iget-object t0, t0, Lf8/c;->x:Lt1/v;
                iget-object t0, t0, Lt1/v;->q:Ljava/lang/Object;
                check-cast t0, Lcom/app/vianet/ui/SplashScreenActivity;
                iget-object t0, t0, Lcom/app/vianet/ui/SplashScreenActivity;->t:Ljava/lang/Object;
                check-cast t0, Ltg/f;
                invoke-interface {t0}, Ltg/f;->getValue()Ljava/lang/Object;
                move-result-object t0
                check-cast t0, Lg8/d;
                invoke-virtual {t0}, Lg8/d;->f()V
                return-void
            """.trimIndent(),
        )
    }
}
