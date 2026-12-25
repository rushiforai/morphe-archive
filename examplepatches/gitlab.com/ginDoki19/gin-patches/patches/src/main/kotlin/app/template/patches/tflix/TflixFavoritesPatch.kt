package app.template.patches.tflix

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_TFLIX
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val MAIN = "Lcom/tflix/rebuilt/MainActivity;"
private val favRender = Fingerprint(definingClass = MAIN, name = "V", returnType = "V", parameters = emptyList())
private val favBack = Fingerprint(definingClass = MAIN, name = "onBackPressed", returnType = "V", parameters = emptyList())
private val favStar = Fingerprint(definingClass = "Lw1/u;", name = "onClick", returnType = "V", parameters = listOf("Landroid/view/View;"))

@Suppress("unused")
val tflixFavoritesNavigationPatch = bytecodePatch(
    name = "Improve favorites navigation",
    description = "Adds a Favorites back control and returns to the previous section when leaving favorites.", default = true,
) {
    compatibleWith(COMPATIBILITY_TFLIX)
    execute {
        check(packageMetadata.packageName == "com.tflix.rebuilt" && packageMetadata.versionName == "4.0" && packageMetadata.versionCode == "12")
        val owner = favBack.classDef
        if (owner.methods.any { it.name == "ginFavoritesToggle" }) return@execute
        val render = favRender.method
        val back = favBack.method
        val star = favStar.method
        val starHits = star.instructions.withIndex().filter { (_, i) ->
            val f = (i as? ReferenceInstruction)?.reference as? FieldReference
            i.opcode == Opcode.IGET_BOOLEAN && f?.definingClass == MAIN && f.name == "m" && f.type == "Z"
        }
        check(starHits.size == 1) { "Unexpected favorites star toggle" }
        val clearHits = render.instructions.withIndex().filter { (_, i) ->
            val m = (i as? ReferenceInstruction)?.reference as? MethodReference
            i.opcode == Opcode.INVOKE_VIRTUAL && m?.definingClass == "Landroid/view/ViewGroup;" && m.name == "removeAllViews"
        }
        check(clearHits.size == 1) { "Unexpected content reset count ${clearHits.size}" }
        listOf("ginFavPreviousSection" to "Ljava/lang/String;", "ginFavPreviousScroll" to "I", "ginFavPreviousFocus" to "Ljava/lang/Object;", "ginFavPreviousQuery" to "Ljava/lang/String;", "ginFavPreviousSearchVisibility" to "I").forEach { (name, type) ->
            check(owner.fields.none { it.name == name })
            check(owner.fields.add(ImmutableField(MAIN, name, type, 1, null, emptySet(), emptySet()).toMutable()))
        }
        fun helper(name: String, regs: Int, body: String) {
            val method = ImmutableMethod(MAIN, name, emptyList(), "V", 1, emptySet(), emptySet(), MutableMethodImplementation(regs)).toMutable()
            method.addInstructionsWithLabels(0, body.trimIndent())
            check(owner.methods.add(method))
        }
        helper("ginFavoritesToggle", 5, """
            iget-boolean v0, p0, $MAIN->m:Z
            if-nez v0, :close
            iget-object v0, p0, $MAIN->k:Ljava/lang/String;
            iput-object v0, p0, $MAIN->ginFavPreviousSection:Ljava/lang/String;
            iget-object v0, p0, $MAIN->l:Ljava/lang/String;
            iput-object v0, p0, $MAIN->ginFavPreviousQuery:Ljava/lang/String;
            iget-object v0, p0, $MAIN->w:Landroid/widget/LinearLayout;
            invoke-virtual {v0}, Landroid/view/View;->getVisibility()I
            move-result v0
            iput v0, p0, $MAIN->ginFavPreviousSearchVisibility:I
            const/4 v0, 0x0
            iput-object v0, p0, $MAIN->ginFavPreviousFocus:Ljava/lang/Object;
            invoke-virtual {p0}, Landroid/app/Activity;->getCurrentFocus()Landroid/view/View;
            move-result-object v0
            if-eqz v0, :no_focus
            invoke-virtual {v0}, Landroid/view/View;->getTag()Ljava/lang/Object;
            move-result-object v0
            iput-object v0, p0, $MAIN->ginFavPreviousFocus:Ljava/lang/Object;
            :no_focus
            iget-object v0, p0, $MAIN->g:Landroid/widget/ScrollView;
            invoke-virtual {v0}, Landroid/view/View;->getScrollY()I
            move-result v0
            iput v0, p0, $MAIN->ginFavPreviousScroll:I
            const/4 v0, 0x1
            iput-boolean v0, p0, $MAIN->m:Z
            const-string v0, "Events"
            iput-object v0, p0, $MAIN->k:Ljava/lang/String;
            invoke-virtual {p0}, $MAIN->H()V
            invoke-virtual {p0}, $MAIN->V()V
            iget-object v0, p0, $MAIN->g:Landroid/widget/ScrollView;
            const/4 v1, 0x0
            invoke-virtual {v0, v1, v1}, Landroid/widget/ScrollView;->scrollTo(II)V
            return-void
            :close
            const/4 v0, 0x0
            iput-boolean v0, p0, $MAIN->m:Z
            iget-object v1, p0, $MAIN->ginFavPreviousSection:Ljava/lang/String;
            if-eqz v1, :default_section
            iput-object v1, p0, $MAIN->k:Ljava/lang/String;
            :default_section
            const/4 v1, 0x0
            iput-object v1, p0, $MAIN->ginFavPreviousSection:Ljava/lang/String;
            iget-object v1, p0, $MAIN->ginFavPreviousQuery:Ljava/lang/String;
            if-eqz v1, :no_query_restore
            iget-object v2, p0, $MAIN->l:Ljava/lang/String;
            invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v2
            if-nez v2, :no_query_restore
            iput-object v1, p0, $MAIN->l:Ljava/lang/String;
            iget-object v2, p0, $MAIN->x:Landroid/widget/EditText;
            invoke-virtual {v2, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
            :no_query_restore
            iget-object v1, p0, $MAIN->w:Landroid/widget/LinearLayout;
            iget v2, p0, $MAIN->ginFavPreviousSearchVisibility:I
            invoke-virtual {v1, v2}, Landroid/view/View;->setVisibility(I)V
            invoke-virtual {p0}, $MAIN->H()V
            invoke-virtual {p0}, $MAIN->V()V
            iget-object v1, p0, $MAIN->ginFavPreviousFocus:Ljava/lang/Object;
            if-eqz v1, :no_restore_focus
            iget-object v2, p0, $MAIN->a:Landroid/widget/LinearLayout;
            invoke-virtual {v2, v1}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :no_restore_focus
            invoke-virtual {v1}, Landroid/view/View;->requestFocus()Z
            :no_restore_focus
            const/4 v1, 0x0
            iput-object v1, p0, $MAIN->ginFavPreviousFocus:Ljava/lang/Object;
            iget-object v1, p0, $MAIN->g:Landroid/widget/ScrollView;
            iget v2, p0, $MAIN->ginFavPreviousScroll:I
            new-instance v3, Lw1/r;
            const/4 v0, 0x2
            invoke-direct {v3, p0, v2, v0}, Lw1/r;-><init>(${MAIN}II)V
            invoke-virtual {v1, v3}, Landroid/view/View;->postOnAnimation(Ljava/lang/Runnable;)V
            return-void
        """)
        helper("ginFavoritesHeader", 5, """
            iget-boolean v0, p0, $MAIN->m:Z
            if-eqz v0, :done
            new-instance v0, Landroid/widget/Button;
            invoke-direct {v0, p0}, Landroid/widget/Button;-><init>(Landroid/content/Context;)V
            const-string v1, "←  Favorites"
            invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
            const-string v1, "Back from favorites"
            invoke-virtual {v0, v1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V
            const/4 v1, 0x1
            invoke-virtual {v0, v1}, Landroid/view/View;->setFocusable(Z)V
            new-instance v1, Lw1/u;
            const/4 v2, 0x4
            invoke-direct {v1, p0, v2}, Lw1/u;-><init>(${MAIN}I)V
            invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View${'$'}OnClickListener;)V
            iget-object v1, p0, $MAIN->b:Landroid/widget/LinearLayout;
            invoke-virtual {v1, v0}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V
            :done
            return-void
        """)
        val empty = ImmutableMethod(MAIN, "ginFavoritesEmptyMessage", emptyList(), "Ljava/lang/String;", 1, emptySet(), emptySet(), MutableMethodImplementation(2)).toMutable()
        empty.addInstructionsWithLabels(0, """
            iget-object v0, p0, $MAIN->l:Ljava/lang/String;
            if-eqz v0, :no_query
            invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
            move-result v0
            if-nez v0, :no_query
            const-string v0, "No favorites match your search."
            return-object v0
            :no_query
            const-string v0, "Long-press a match or channel to save it."
            return-object v0
        """.trimIndent())
        check(owner.methods.add(empty))
        val emptyIndexes = render.instructions.withIndex().filter { (_, i) ->
            val r = (i as? ReferenceInstruction)?.reference
            r is com.android.tools.smali.dexlib2.iface.reference.StringReference && r.string == "Long-press a match or channel to save it."
        }
        check(emptyIndexes.size == 1) { "Unexpected empty favorites message" }
        val emptyIndex = emptyIndexes.single().index
        check(emptyIndex > clearHits.single().index)
        render.replaceInstruction(emptyIndex, "invoke-virtual/range {p0 .. p0}, $MAIN->ginFavoritesEmptyMessage()Ljava/lang/String;")
        render.addInstructions(emptyIndex + 1, "move-result-object v0")
        val starIndex = starHits.single().index
        val starEnd = (starIndex + 1 until star.instructions.size).first { star.instructions[it].opcode == Opcode.RETURN_VOID }
        star.replaceInstruction(starIndex, "invoke-virtual {v2}, $MAIN->ginFavoritesToggle()V")
        star.removeInstructions(starIndex + 1, starEnd - starIndex)
        star.addInstructions(starIndex + 1, "return-void")
        render.addInstructions(clearHits.single().index + 1, "invoke-virtual/range {p0 .. p0}, $MAIN->ginFavoritesHeader()V")
        val xs = render.instructions.toList()
        val feed = xs.indices.single { i ->
            val f = (xs[i] as? ReferenceInstruction)?.reference as? FieldReference
            xs[i].opcode == Opcode.IGET_OBJECT && f?.definingClass == MAIN && f.name == "j" && f.type == "Lorg/json/JSONArray;"
        }
        val branch = (feed + 1 until minOf(feed + 8, xs.size)).first { xs[it].opcode == Opcode.IF_NEZ }
        val pcs = xs.runningFold(0) { pc, insn -> pc + insn.codeUnits }
        val targetPc = pcs[branch] + (xs[branch] as OffsetInstruction).codeOffset
        val target = pcs.indexOf(targetPc)
        check(target > branch) { "Unexpected feed branch target" }
        render.addInstructionsWithLabels(feed, """
            iget-boolean v0, v8, $MAIN->m:Z
            if-nez v0, :favorites_feed
        """, ExternalLabel("favorites_feed", render.getInstruction(target)))
        val old = back.getInstruction(0)
        back.addInstructionsWithLabels(0, """
            iget-object v0, p0, $MAIN->K0:Landroid/widget/LinearLayout;
            if-nez v0, :original
            iget-boolean v0, p0, $MAIN->m:Z
            if-eqz v0, :original
            invoke-virtual {p0}, $MAIN->ginFavoritesToggle()V
            return-void
        """, ExternalLabel("original", old))
    }
}
