package app.template.patches.playz

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_PLAYZ_TV_26
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val ACT = "Lcom/playz/tv/activities/MainActivity;"
private const val APP = "Lcom/playz/tv/app/ProApplication;"
private const val CAT = "Luc/f;"
private const val CHILD = "Luc/i;"
private const val NAV = "Lvc/c;"
private const val SV = "Landroidx/appcompat/widget/SearchView;"
private val categoryBack = Fingerprint(definingClass = CAT, name = "R", returnType = "Z", parameters = emptyList())
private val backCallback = Fingerprint(definingClass = "Lk1/a0;", name = "a", returnType = "V", parameters = emptyList())
private val navigation = Fingerprint(definingClass = NAV, name = "b", returnType = "V", parameters = listOf("I"))
private fun methodRef(ins: com.android.tools.smali.dexlib2.iface.instruction.Instruction) = (ins as? ReferenceInstruction)?.reference as? MethodReference

@Suppress("unused")
val playzSearchNavigationPatch = bytecodePatch(
    name = "Clear search on navigation",
    description = "Closes search before navigating back and clears it when changing screens.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLAYZ_TV_26)
    execute {
        val activity = mutableClassDefBy(ACT)
        check(activity.fields.any { it.name == "f0" && it.type == SV }) { "Unexpected PlayZ MainActivity search field" }
        val cat = categoryBack.method
        val nav = navigation.method
        val back = backCallback.method
        val backIns = back.implementation!!.instructions.toList()
        val catIns = cat.implementation!!.instructions.toList()
        val navIns = nav.implementation!!.instructions.toList()
        fun hasCall(ins: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>, name: String) = ins.count { methodRef(it)?.let { m -> m.definingClass == ACT && m.name == name } == true }
        val marked = activity.methods.count { it.name in setOf("ginIssue81Clear", "ginIssue81Category", "ginIssue81Nav", "ginIssue81Back") }
        if (marked != 0) {
            check(marked == 4 && hasCall(catIns, "ginIssue81Category") == 1 && hasCall(navIns, "ginIssue81Nav") == 1 && hasCall(backIns, "ginIssue81Back") == 1) { "Older or incomplete issue 81 patch detected; patch a fresh stock APK" }
            return@execute
        }
        val backIdx = backIns.indices.single { i -> methodRef(backIns[i])?.let { it.definingClass == ACT && it.name == "w" && it.returnType == "V" && it.parameterTypes.isEmpty() } == true }
        check(backIns[backIdx].opcode == Opcode.INVOKE_VIRTUAL && (backIns[backIdx] as? FiveRegisterInstruction)?.registerC == 0)
        check(activity.fields.any { it.name == "e0" && it.type == "Landroid/view/MenuItem;" })
        val childIdx = catIns.indices.single { i -> methodRef(catIns[i])?.let { it.definingClass == CHILD && it.name == "R" && it.returnType == "Z" && it.parameterTypes.isEmpty() } == true }
        check(catIns[childIdx + 1].opcode == Opcode.MOVE_RESULT && (catIns[childIdx + 1] as OneRegisterInstruction).registerA == 0)
        check(catIns[childIdx + 3].opcode == Opcode.IF_NEZ) { "Unexpected category exit condition" }
        val ctorIdx = navIns.indices.single { i -> methodRef(navIns[i])?.let { it.definingClass == "Lk1/a;" && it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Lk1/h0;") } == true }
        check(navIns[ctorIdx + 1].opcode == Opcode.CONST_4) { "Unexpected navigation transaction anchor" }
        check(classDefBy(APP).fields.any { it.name == "v" && it.type == "Lh/i;" })
        check(classDefBy(CAT).fields.any { it.name == "u0" && it.type == APP })
        check(classDefBy(NAV).fields.any { it.name == "c" && it.type == "Lh/i;" })
        check(classDefBy(SV).methods.any { it.name == "p" && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;") })
        fun addHelper(name: String, params: List<String>, regs: Int, body: String) {
            val helper = ImmutableMethod(ACT, name, params.map { ImmutableMethodParameter(it, emptySet(), null) }, "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, emptySet(), emptySet(), MutableMethodImplementation(regs)).toMutable()
            helper.addInstructionsWithLabels(0, body.trimIndent())
            check(activity.methods.add(helper))
        }
        addHelper("ginIssue81Clear", listOf("Lh/i;"), 4, """
            instance-of v0, p0, $ACT
            if-eqz v0, :done
            check-cast p0, $ACT
            iget-object v0, p0, $ACT->f0:$SV
            if-eqz v0, :collapse
            invoke-virtual {v0}, $SV->getQuery()Ljava/lang/CharSequence;
            move-result-object v1
            invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
            move-result v1
            if-nez v1, :collapse
            const-string v1, ""
            invoke-virtual {v0, v1}, $SV->p(Ljava/lang/CharSequence;)V
            :collapse
            iget-object v2, p0, $ACT->e0:Landroid/view/MenuItem;
            if-eqz v2, :done
            invoke-interface {v2}, Landroid/view/MenuItem;->isActionViewExpanded()Z
            move-result v1
            if-eqz v1, :done
            invoke-interface {v2}, Landroid/view/MenuItem;->collapseActionView()Z
            :done
            return-void
        """)
        addHelper("ginIssue81Back", listOf(ACT), 5, """
            iget-object v0, p0, $ACT->e0:Landroid/view/MenuItem;
            if-eqz v0, :navigate
            invoke-interface {v0}, Landroid/view/MenuItem;->isActionViewExpanded()Z
            move-result v1
            if-eqz v1, :navigate
            sget v1, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v2, 0x1e
            if-lt v1, v2, :close
            invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
            move-result-object v1
            if-eqz v1, :close
            invoke-virtual {v1}, Landroid/view/Window;->getDecorView()Landroid/view/View;
            move-result-object v1
            if-eqz v1, :close
            invoke-virtual {v1}, Landroid/view/View;->getRootWindowInsets()Landroid/view/WindowInsets;
            move-result-object v2
            if-eqz v2, :close
            invoke-static {}, Landroid/view/WindowInsets${'$'}Type;->ime()I
            move-result v3
            invoke-virtual {v2, v3}, Landroid/view/WindowInsets;->isVisible(I)Z
            move-result v2
            if-eqz v2, :close
            const-string v2, "input_method"
            invoke-virtual {p0, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
            move-result-object v2
            check-cast v2, Landroid/view/inputmethod/InputMethodManager;
            if-eqz v2, :hide_fallback
            invoke-virtual {v1}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;
            move-result-object v1
            if-eqz v1, :hide_fallback
            const/4 v3, 0x0
            invoke-virtual {v2, v1, v3}, Landroid/view/inputmethod/InputMethodManager;->hideSoftInputFromWindow(Landroid/os/IBinder;I)Z
            move-result v1
            if-eqz v1, :hide_fallback
            return-void
            :hide_fallback
            iget-object v1, p0, $ACT->f0:$SV
            if-eqz v1, :hide_done
            invoke-virtual {v1}, $SV->clearFocus()V
            :hide_done
            return-void
            :close
            invoke-static {p0}, $ACT->ginIssue81Clear(Lh/i;)V
            invoke-interface {v0}, Landroid/view/MenuItem;->isActionViewExpanded()Z
            move-result v1
            if-nez v1, :navigate
            return-void
            :navigate
            invoke-virtual {p0}, $ACT->w()V
            return-void
        """)
        addHelper("ginIssue81Category", listOf(CAT, "Z"), 3, """
            if-eqz p1, :done
            iget-object v0, p0, $CAT->u0:$APP
            if-eqz v0, :done
            iget-object v0, v0, $APP->v:Lh/i;
            invoke-static {v0}, $ACT->ginIssue81Clear(Lh/i;)V
            :done
            return-void
        """)
        addHelper("ginIssue81Nav", listOf(NAV), 2, """
            iget-object v0, p0, $NAV->c:Lh/i;
            invoke-static {v0}, $ACT->ginIssue81Clear(Lh/i;)V
            return-void
        """)
        back.replaceInstruction(backIdx, "invoke-static {v0}, $ACT->ginIssue81Back($ACT)V")
        cat.addInstructions(childIdx + 2, "invoke-static {p0, v0}, $ACT->ginIssue81Category(${CAT}Z)V")
        nav.addInstructions(ctorIdx + 1, "invoke-static {p0}, $ACT->ginIssue81Nav($NAV)V")
    }
}
