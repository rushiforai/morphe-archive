package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode

private const val PAGER = "Lcom/piyush/music/widget/viewpager2/ViewPager2;"
private const val RECYCLER = "Landroidx/recyclerview/widget/RecyclerView;"
private const val SCROLL_TO = "$PAGER->â(IZ)V"
private const val CURRENT = "$PAGER->getCurrentItem()I"
private const val JUMP_LIMIT = "$PAGER->a̗:I"
private const val DEFERRED_SCROLL = "Lp⵿;"

internal val coverSliding = patch {
    execute {
        val observer = method("aggiornamento delle copertine nel player", "Lc͕;",
            "invoke(Ljava/lang/Object;)Ljava/lang/Object;", SCROLL_TO, CURRENT, "Ljava/lang/Math;->abs(I)I",
            "Laۖ;->ả:Ljava/util/ArrayList;", "Ljި;->a̅()I")
        val refresh = observer.reference("allineamento copertine alla coda", SCROLL_TO, 0, 2)
        val changed = observer.reference("scorrimento al nuovo brano", SCROLL_TO, 1, 2)
        val distance = observer.reference("distanza dal brano precedente", CURRENT, 1, 2) - 2
        if (changed - distance != 10 || observer.implementation!!.instructions[refresh + 1].opcode != Opcode.RETURN_OBJECT) {
            throw PatchException("Fingerprint scorrimento copertine: struttura dell'observer inattesa")
        }
        // The native pager already bounds long smooth scrolls to the pages near the destination.
        observer.replaceInstruction(distance, "const/4 v2, 0x1")
        observer.removeInstructions(distance + 1, changed - distance - 1)

        observer.addInstructions(refresh, """
            invoke-virtual {p1}, $CURRENT
            move-result v1
            if-ne v1, v0, :different
            invoke-virtual {p1}, $PAGER->getScrollState()I
            move-result v1
            if-nez v1, :done
            goto :native
            :different
            invoke-virtual {p1}, Landroid/view/View;->isLaidOut()Z
            move-result v3
            if-eqz v3, :native
            sub-int/2addr v1, v0
            invoke-static {v1}, Ljava/lang/Math;->abs(I)I
            move-result v1
            const/4 v3, 0x2
            if-gt v1, v3, :native
            const/4 v2, 0x1
        """, ExternalLabel("native", observer.implementation!!.instructions[refresh]),
            ExternalLabel("done", observer.implementation!!.instructions[refresh + 1]))

        val scroll = method("salti rapidi del paginatore", PAGER, "ã(IZ)V", JUMP_LIMIT,
            "$DEFERRED_SCROLL-><init>(${RECYCLER}II)V", "$RECYCLER->ä́(I)V")
        val limit = scroll.reference("distanza prima del salto del paginatore", JUMP_LIMIT)
        // A reversal can start part-way through a page, making two adjacent skips more than one page apart.
        scroll.addInstructions(limit + 1, """
            invoke-virtual {p0}, Landroid/view/View;->getId()I
            move-result v6
            const v7, 0x7f0a008b
            if-eq v6, v7, :cover
            const v7, 0x7f0a00d7
            if-ne v6, v7, :native
            :cover
            const/4 p2, 0x2
        """, ExternalLabel("native", scroll.implementation!!.instructions[limit + 1]))

        val pending = method("scorrimento pianificato del paginatore", DEFERRED_SCROLL, "run()V",
            "$DEFERRED_SCROLL->a̅:$RECYCLER", "$DEFERRED_SCROLL->ā:I", "$RECYCLER->ä́(I)V")
        pending.addInstructions(0, """
            iget-object v0, p0, $DEFERRED_SCROLL->a̅:$RECYCLER
            invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
            move-result-object v0
            instance-of v1, v0, $PAGER
            if-eqz v1, :native
            check-cast v0, $PAGER
            invoke-virtual {v0}, $CURRENT
            move-result v0
            iget v1, p0, $DEFERRED_SCROLL->ā:I
            if-eq v0, v1, :native
            return-void
        """, ExternalLabel("native", pending.implementation!!.instructions[0]))
    }
}
