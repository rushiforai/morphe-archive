package io.github.sabopura.violatv.targets

import io.github.sabopura.violatv.hooks.assemble
import kotlin.test.Test
import kotlin.test.assertEquals

class ClaimStatesTest {
    /**
     * The Drops notice's lambda as 32.2.0 has it, cut down: the view's state c2f, made of the Drop, goes to the view
     * (w) after a jump; the presenter's state s1f goes to RxPresenter's push (u2). [viewNext] lays the view's
     * case out so its call to the view comes right after the state is made, as R8 may.
     */
    private fun notice(viewNext: Boolean) = assemble(
        """
        .class public final Lr1f;
        .super Ljava/lang/Object;
        .method public final invoke(Ljava/lang/Object;)Ljava/lang/Object;
            .registers 5
            check-cast p1, Ltv/twitch/android/shared/drops/model/DropsClaim;
            iget-object v1, p0, Lr1f;->view:Li2f;
            iget-object v2, p0, Lr1f;->presenter:Lx8;
            if-eqz v1, :push
            new-instance v0, Lc2f;
            invoke-direct {v0, p1}, Lc2f;-><init>(Ltv/twitch/android/shared/drops/model/DropsClaim;)V
            ${if (viewNext) "invoke-virtual {v1, v0}, Li2f;->w(Lh2f;)V" else "goto :view"}
            const/4 v0, 0x0
            return-object v0
            :view
            invoke-virtual {v1, v0}, Li2f;->w(Lh2f;)V
            const/4 v0, 0x0
            return-object v0
            :push
            new-instance v3, Ls1f;
            invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
            invoke-direct {v3, p1}, Ls1f;-><init>(Ltv/twitch/android/shared/drops/model/DropsClaim;)V
            invoke-virtual {v2, v3}, Ltv/twitch/android/core/mvp/presenter/RxPresenter;->u2(Ltv/twitch/android/core/mvp/presenter/PresenterState;)V
            const/4 v0, 0x0
            return-object v0
        .end method
        """,
    ).methods.single().implementation!!.instructions.toList()

    @Test
    fun `the claimable state is the one pushed to the presenter, however the view's case is laid out`() {
        for (viewNext in listOf(false, true)) {
            val states = claimStates(notice(viewNext)).map { (type, call) -> "$type ${call.definingClass}->${call.name}" }
            assertEquals(listOf("Ls1f; Ltv/twitch/android/core/mvp/presenter/RxPresenter;->u2"), states, "view's call next: $viewNext")
        }
    }
}
