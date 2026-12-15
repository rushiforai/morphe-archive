package app.morphe.patches.ltlk

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val ENDING_FRAGMENT = "Lmar/sx2/t0/business/ending/ui/fragment/EndingSuperFragment;"

@Suppress("unused")
val hideBoxMakingTextPatch = bytecodePatch(
    name = "Hide box making text",
    description = "Hides the \"상자 만드는 중\" text that is shown every few boxes. " +
        "The touch-lock overlay is kept so the box flow behaves as before.",
    default = true,
) {
    compatibleWith(ltlkCompatibility)

    execute {
        // Original k5(Z): show lock overlay (w7.p) + refresh text (w7.q for common / w7.r for gold).
        // Only the overlay is kept.
        EndingBoxRefreshingFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, $ENDING_FRAGMENT->b0:Lyg/w7;
                const/4 v1, 0x0
                if-eqz v0, :skip
                iget-object v0, v0, Lyg/w7;->p:Landroidx/appcompat/widget/LinearLayoutCompat;
                if-eqz v0, :skip
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                :skip
                return-void
            """,
        )
    }
}
