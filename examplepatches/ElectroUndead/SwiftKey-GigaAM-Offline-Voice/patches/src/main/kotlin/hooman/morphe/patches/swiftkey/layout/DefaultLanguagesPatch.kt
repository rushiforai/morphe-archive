package hooman.morphe.patches.swiftkey.layout

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

// On a fresh install SwiftKey enables only the packs whose DB record is already
// enabled (device locale pack), so a Russian phone gets Russian alone and the
// spacebar shows no English (US). Lak0/o;.b() rebuilds the enabled-languages map
// from the installed packs on every launch; inject the English (US) entry into
// that map on every build (skipped while the stock map is still empty), using
// the real catalog pack and the stock Lak0/o;.a() helper. Because the seeding
// makes the pre-seeding current layout (QWERTY) resolve to the injected English
// entry, Lob0/y4;.n() is additionally hooked once (marker pref) to reselect the
// first stock layout as current. Names below are the R8 names of 9.13.21.4
// (the only compatibleWith target); the shape checks make the patch fail closed
// if they ever differ.
//
// Insertion point: Lak0/o;.b() exits its pack loop with a conditional branch
// straight to the return instruction, so code inserted before the return is
// unreachable (the branch bypasses it). Insert before that exit branch instead,
// guarded by the same hasNext register: on loop exit the registers are the same
// as at the return (v0 score, v2 result map, v3 Lxj0/i; manager, p0 this).
@Suppress("unused")
val defaultLanguagesPatch = bytecodePatch(
    name = "English (US) по умолчанию",
    description = "По умолчанию при чистой установке добавляет English (US) рядом с языком телефона, чтобы сразу переключаться свайпом по пробелу. Текущая раскладка остаётся стоковой (язык телефона).",
    default = true,
) {
    compatibleWith(swiftKeyCompatibility)
    execute {
        val cls = mutableClassDefBy("Lak0/o;")
        val method = cls.methods.singleOrNull {
            it.name == "b" &&
                it.returnType == "Ljava/util/LinkedHashMap;" &&
                it.parameterTypes.isEmpty() &&
                AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                AccessFlags.FINAL.isSet(it.accessFlags) &&
                it.implementation != null
        } ?: throw PatchException("SwiftKey enabled-languages builder Lak0/o;.b() not found; refusing to patch.")

        val insns = method.implementation!!.instructions.toList()
        val returnIndex = insns.size - 1
        fun refAt(i: Int) = (insns.getOrNull(i) as? ReferenceInstruction)?.reference

        // Exit branch: IF_EQZ whose next instruction calls y.next(), and whose
        // preceding instruction is the move-result of y.hasNext().
        val exitCandidates = insns.indices.filter { i ->
            insns[i].opcode == Opcode.IF_EQZ &&
                insns.getOrNull(i - 1)?.opcode == Opcode.MOVE_RESULT &&
                (refAt(i + 1) as? MethodReference)?.definingClass ==
                    "Lcom/touchtype/common/languagepacks/y;" &&
                (refAt(i + 1) as? MethodReference)?.name == "next"
        }
        val exitIndex = exitCandidates.singleOrNull()
            ?: throw PatchException("SwiftKey enabled-languages builder exit branch not identified; refusing to patch.")

        val shapeOk = method.implementation!!.registerCount == 13 &&
            method.implementation!!.tryBlocks.isEmpty() &&
            insns.last().opcode == Opcode.RETURN_OBJECT &&
            insns.any {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.let { f ->
                    f.definingClass == "Lak0/o;" && f.name == "a" && f.type == "Lxj0/i;"
                } == true
            } &&
            (insns.getOrNull(returnIndex - 2) as? ReferenceInstruction)?.reference?.toString() ==
                "Lak0/o;->a(Ljava/util/LinkedHashMap;Lak0/m;Lcom/touchtype/common/languagepacks/k;Lxj0/j;I)V" &&
            insns.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                    "Lxj0/i;->o()Lcom/touchtype/common/languagepacks/z;"
            }
        if (!shapeOk) {
            throw PatchException("SwiftKey enabled-languages builder differs from the verified shape; refusing to patch.")
        }

        val branchInsn = method.getInstruction(exitIndex)
        val returnInsn = method.getInstruction(returnIndex)
        // At the exit branch: v6 = y.hasNext() result (0 == loop finished),
        // v0 = locale score, v2 = result map, v3 = Lxj0/i; manager, p0 = this.
        // v1 and v4..v11 are dead on the exit path.
        method.addInstructionsWithLabels(exitIndex, """
            if-nez v6, :orig
            invoke-virtual {v2}, Ljava/util/LinkedHashMap;->size()I
            move-result v10
            if-eqz v10, :done
            iget-object v4, v3, Lxj0/i;->q:Lcom/touchtype/common/languagepacks/q;
            invoke-virtual {v4}, Lcom/touchtype/common/languagepacks/q;->c()Lcom/touchtype/common/languagepacks/z;
            move-result-object v4
            invoke-virtual {v4}, Ljava/util/AbstractList;->iterator()Ljava/util/Iterator;
            move-result-object v4
            :outer
            invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z
            move-result v10
            if-eqz v10, :done
            invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v6
            check-cast v6, Lcom/touchtype/common/languagepacks/k;
            iget-object v7, v6, Lcom/touchtype/common/languagepacks/k;->p:Ljava/util/Locale;
            if-eqz v7, :pnull
            invoke-virtual {v7}, Ljava/util/Locale;->toString()Ljava/lang/String;
            move-result-object v7
            goto :plog
            :pnull
            const-string v7, "p=null"
            :plog
            const-string v1, "en_US"
            invoke-virtual {v1, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v10
            if-eqz v10, :outer
            invoke-virtual {v3, v6}, Lxj0/i;->k(Lcom/touchtype/common/languagepacks/k;)Lak0/m;
            move-result-object v8
            if-nez v8, :have_layout
            sget-object v8, Lak0/m;->N1:Lak0/m;
            :have_layout
            invoke-virtual {v3, v6}, Lxj0/i;->p(Lcom/touchtype/common/languagepacks/k;)Lxj0/j;
            move-result-object v9
            invoke-static {v2, v8, v6, v9, v0}, Lak0/o;->a(Ljava/util/LinkedHashMap;Lak0/m;Lcom/touchtype/common/languagepacks/k;Lxj0/j;I)V
            goto :done
        """.trimIndent(),
            ExternalLabel("orig", branchInsn),
            ExternalLabel("done", returnInsn))

        // With English (US) injected, Lob0/y4;.n() restores the pre-seeding
        // current layout (QWERTY singleton) as current, so the keyboard would
        // start in English. Once, after the first seeded n(), select the first
        // stock layout instead. Marker lives in the lh0/q; "protected_prefs"
        // reached via y4.d (Lob0/m;) -> b (Llh0/q;) -> a (SharedPreferences).
        val y4Cls = mutableClassDefBy("Lob0/y4;")
        val y4n = y4Cls.methods.singleOrNull {
            it.name == "n" &&
                it.returnType == "V" &&
                it.parameterTypes.map { t -> t.toString() } == listOf("Ljava/util/LinkedHashMap;") &&
                AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                AccessFlags.FINAL.isSet(it.accessFlags) &&
                it.implementation != null
        } ?: throw PatchException("SwiftKey languages-list setter Lob0/y4;.n() not found; refusing to patch.")
        val y4nInsns = y4n.implementation!!.instructions.toList()
        if (y4n.implementation!!.registerCount != 14 ||
            y4nInsns.last().opcode != Opcode.RETURN_VOID ||
            !y4nInsns.any {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.let { f ->
                    f.definingClass == "Lob0/y4;" && f.name == "e" && f.type == "I"
                } == true
            }
        ) throw PatchException("SwiftKey languages-list setter differs from the verified shape; refusing to patch.")
        // Insert right after the iput that stores the restored current index
        // (011b). Every path reaching the following instructions falls through
        // the iput; verify no branch targets the insertion instruction itself,
        // otherwise inserted code would be bypassed (branches retarget to the
        // original instruction object).
        val iputCandidates = y4nInsns.indices.filter { i ->
            y4nInsns[i].opcode == Opcode.IPUT &&
                ((y4nInsns[i] as? ReferenceInstruction)?.reference as? FieldReference)?.let { f ->
                    f.definingClass == "Lob0/y4;" && f.name == "e" && f.type == "I"
                } == true &&
                y4nInsns.getOrNull(i - 1)?.opcode == Opcode.MOVE_RESULT &&
                y4nInsns.getOrNull(i + 1)?.opcode == Opcode.IF_NE
        }
        val iputIndex = iputCandidates.singleOrNull()
            ?: throw PatchException("SwiftKey languages-list setter index store not identified; refusing to patch.")
        val insertIndex = iputIndex + 1
        // At the insert point: v12 = this, v1 = layouts list, v2 = inner map,
        // v3 = pack set, v13 = restored index. v4 (found flag), v6 (-1) and
        // v7 (0) are still live for the following original code; v0, v5, v8,
        // v9, v10, v11 are dead here.
        y4n.addInstructionsWithLabels(insertIndex, """
            iget-object v11, v12, Lob0/y4;->d:Lob0/m;
            iget-object v11, v11, Lob0/m;->b:Llh0/q;
            iget-object v11, v11, Llh0/q;->a:Landroid/content/SharedPreferences;
            const-string v0, "en_us_current_fixed"
            const/4 v5, 0x0
            invoke-interface {v11, v0, v5}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
            move-result v0
            if-nez v0, :done
            iget v0, v12, Lob0/y4;->e:I
            const/4 v5, -0x1
            if-eq v0, v5, :done
            invoke-virtual {v1}, Ljava/util/ArrayList;->size()I
            move-result v0
            const/4 v5, 0x2
            if-lt v0, v5, :done
            invoke-virtual {v12}, Lob0/y4;->e()Lak0/m;
            move-result-object v9
            sget-object v8, Lak0/m;->N1:Lak0/m;
            if-ne v9, v8, :done
            invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;
            move-result-object v5
            :loop
            invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z
            move-result v0
            if-eqz v0, :done
            invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v10
            check-cast v10, Lak0/m;
            if-eq v10, v8, :loop
            invoke-virtual {v1, v10}, Ljava/util/ArrayList;->indexOf(Ljava/lang/Object;)I
            move-result v0
            iput v0, v12, Lob0/y4;->e:I
            iget-object v9, v12, Lob0/y4;->d:Lob0/m;
            invoke-virtual {v9, v10}, Lob0/m;->b(Lak0/m;)V
            const-string v5, "en_us_current_fixed"
            const/4 v0, 0x1
            invoke-interface {v11}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
            move-result-object v9
            invoke-interface {v9, v5, v0}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
            move-result-object v9
            invoke-interface {v9}, Landroid/content/SharedPreferences${'$'}Editor;->commit()Z
            move-result v0
        """.trimIndent(), ExternalLabel("done", y4n.getInstruction(insertIndex)))
    }
}
