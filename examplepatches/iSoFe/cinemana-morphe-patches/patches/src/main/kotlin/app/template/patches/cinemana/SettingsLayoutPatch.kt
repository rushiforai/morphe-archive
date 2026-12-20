package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MODERN75 = "Lapp/template/extension/SettingsLayout75;"
private object AppearanceContext85 : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/r9;",
    name = "attachBaseContext",
    parameters = listOf("Landroid/content/Context;"),
)
private object SettingsCreated75 : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/hj;",
    name = "onViewCreated",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)
private object SubscriptionItem75 : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/p52;",
    name = "<init>",
    parameters = listOf("Lcom/shabakaty/downloader/gl0;", "Landroid/view/View;"),
)
private object SeekDialog75 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/jb;", name = "Z", parameters = emptyList())
private object PlayerSeekList91 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/ld3;", name = "invoke", parameters = emptyList())
private object PlayerSeekRow91 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/ed3;", name = "e", parameters = listOf("Ljava/util/ArrayList;", "I"))
private object HistoryDialog75 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/jb;", name = "j", parameters = emptyList())
private object SubtitleChoice75 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/vg4;", name = "j2", parameters = listOf("Lcom/shabakaty/downloader/vg4;", "Ljava/lang/Object;", "Ljava/util/List;", "Lcom/shabakaty/downloader/hn1;", "Lcom/shabakaty/downloader/tm1;"))
private object SubtitleReset75 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/vg4;", name = "B", parameters = emptyList())
private object SubtitleColorA75 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/vg4;", name = "X", parameters = emptyList())
private object SubtitleColorB75 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/vg4;", name = "b0", parameters = emptyList())
private object SubtitleColorC75 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/vg4;", name = "y1", parameters = emptyList())

@Suppress("unused")
val settingsLayoutPatch = patch(
    name = "Modern settings and subscriptions",
    description = "Minimal full-width settings, filter, subtitles, profile forms and larger subscription posters. Keeps native controls, dialogs and actions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)
    extendWith("extensions/extension.mpe")
    execute {
        // Original AppCompat activity: the delegate has prepared p1 before the
        // Activity super call. Wrap only this context; never mutate system configuration.
        val attach = AppearanceContext85.method
        val ins85 = attach.implementation!!.instructions.toList()
        val super85 = (ins85.getOrNull(4) as? ReferenceInstruction)?.reference as? MethodReference
        val args85 = ins85.getOrNull(4) as? FiveRegisterInstruction
        if (attach.implementation!!.registerCount != 3 ||
            ins85.map { it.opcode } != listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
                Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_SUPER, Opcode.RETURN_VOID) ||
            (ins85[3] as? OneRegisterInstruction)?.registerA != 2 ||
            super85 == null || super85.definingClass != "Landroid/app/Activity;" || super85.name != "attachBaseContext" ||
            args85 == null || args85.registerCount != 2 || args85.registerC != 1 || args85.registerD != 2)
            throw PatchException("Cinemana activity font context changed")
        attach.addInstructions(4, """
            invoke-static/range { p0 .. p1 }, Lapp/template/extension/Appearance85;->wrap(Landroid/app/Activity;Landroid/content/Context;)Landroid/content/Context;
            move-result-object p1
        """.trimIndent())

        // Pass the original view at entry, before native code reuses p1. Java checks the
        // exact fragment class before posting any work. Does not change native lifecycle.
        val created = SettingsCreated75.method
        val code = created.implementation!!.instructions.toList()
        if (created.implementation!!.registerCount != 10 || code.take(3).map { it.opcode } !=
            listOf(Opcode.CONST_STRING, Opcode.INVOKE_STATIC, Opcode.INVOKE_SUPER))
            throw PatchException("Cinemana settings lifecycle changed")
        created.addInstruction(0, "invoke-static/range { p0 .. p1 }, $MODERN75->page(Ljava/lang/Object;Landroid/view/View;)V")

        // Original 5.3.3 p52 constructor has 15 registers; p2=v14 is never overwritten.
        val item = SubscriptionItem75.method
        val body = item.implementation!!.instructions.toList()
        if (item.implementation!!.registerCount != 15 || body.lastOrNull()?.opcode != Opcode.RETURN_VOID ||
            body.count { it.opcode == Opcode.RETURN_VOID } != 1)
            throw PatchException("Native subscription binding changed")
        item.addInstruction(body.lastIndex, "invoke-static/range { p2 .. p2 }, $MODERN75->subscription(Landroid/view/View;)V")

        // jb.Z builds a List<Integer>, reads the currently selected seconds, then
        // formats labels and passes the same list to its unmodified native listener.
        val seek90 = SeekDialog75.method
        val seekCode90 = seek90.implementation!!.instructions.toList()
        fun call90(index: Int, owner: String, name: String, result: String): Boolean {
            val ref = (seekCode90.getOrNull(index) as? ReferenceInstruction)?.reference as? MethodReference
            return ref != null && ref.definingClass == owner && ref.name == name && ref.returnType == result
        }
        val list90 = seekCode90.indices.filter { call90(it, "Lcom/shabakaty/downloader/iq6;", "p", "Ljava/util/List;") }
        val get90 = seekCode90.indices.filter { call90(it, "Lcom/shabakaty/downloader/rb;", "l", "I") }
        if (seek90.implementation!!.registerCount != 13 || list90.size != 1 || get90.size != 1)
            throw PatchException("Native seek choice structure changed")
        val l90 = list90.single()
        val a90 = get90.single()
        if (l90 >= a90 || seekCode90[l90].opcode != Opcode.INVOKE_STATIC ||
            seekCode90.getOrNull(l90 + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT ||
            (seekCode90[l90 + 1] as? OneRegisterInstruction)?.registerA != 0 ||
            seekCode90[a90].opcode != Opcode.INVOKE_VIRTUAL ||
            seekCode90.getOrNull(a90 + 1)?.opcode != Opcode.MOVE_RESULT ||
            (seekCode90[a90 + 1] as? OneRegisterInstruction)?.registerA != 1 ||
            !call90(a90 + 2, "Ljava/lang/Integer;", "valueOf", "Ljava/lang/Integer;"))
            throw PatchException("Native seek choice registers changed")
        seek90.addInstructions(a90 + 2, """
            invoke-static { v0, v1 }, Lapp/template/extension/SeekChoices90;->forNative(Ljava/util/List;I)Ljava/util/List;
            move-result-object v0
        """.trimIndent())

        // The player uses a second independent native list (ld3.invoke), shared
        // by both the redesigned menu and the untouched fallback bottom sheet.
        // Replace precisely its eight constant/call pairs with a bounded iterator.
        val player91 = PlayerSeekList91.method
        val playerCode91 = player91.implementation!!.instructions.toList()
        val defaults91 = listOf(5, 10, 15, 20, 25, 30, 45, 60)
        if (player91.implementation!!.registerCount != 4 || playerCode91.size != 25 ||
            playerCode91.take(5).map { it.opcode } != listOf(Opcode.IGET_OBJECT, Opcode.CHECK_CAST,
                Opcode.INVOKE_STATIC, Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT) ||
            playerCode91.drop(21).map { it.opcode } != listOf(Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT,
                Opcode.INVOKE_VIRTUAL, Opcode.RETURN_OBJECT))
            throw PatchException("Player seek list changed")
        for ((index, seconds) in defaults91.withIndex()) {
            val constant = playerCode91[5 + index * 2]
            val call = playerCode91[6 + index * 2]
            val ref = (call as? ReferenceInstruction)?.reference as? MethodReference
            val args = call as? FiveRegisterInstruction
            if (constant.opcode != (if (index == 0) Opcode.CONST_4 else Opcode.CONST_16) ||
                (constant as? OneRegisterInstruction)?.registerA != 2 ||
                (constant as? NarrowLiteralInstruction)?.narrowLiteral != seconds ||
                call.opcode != Opcode.INVOKE_VIRTUAL || ref == null ||
                ref.definingClass != "Lcom/shabakaty/downloader/ed3;" || ref.name != "e" ||
                ref.returnType != "V" || ref.parameterTypes.map { it.toString() } != listOf("Ljava/util/ArrayList;", "I") ||
                args == null || args.registerCount != 3 || args.registerC != 0 || args.registerD != 1 || args.registerE != 2)
                throw PatchException("Player seek list values/registers changed")
        }
        // v3 (p0) is dead after the receiver read; v0=ed3, v1=ArrayList.
        // Keep original builder, native quantity labels and native click callback.
        for (index in 5..20) player91.replaceInstruction(index, "nop")
        player91.addInstructions(5, """
            iget-object v3, v0, Lcom/shabakaty/downloader/ed3;->c:Lcom/shabakaty/downloader/q10;
            const/4 v2, 0x0
            if-eqz v3, :seek91_context
            invoke-virtual { v3 }, Lcom/shabakaty/downloader/q10;->n()I
            move-result v2
            :seek91_context
            iget-object v3, v0, Lcom/shabakaty/downloader/ed3;->b:Landroid/content/Context;
            invoke-static { v3, v2 }, Lapp/template/extension/SeekChoices90;->forPlayer(Landroid/content/Context;I)Ljava/util/Iterator;
            move-result-object v3
            :seek91_loop
            invoke-interface { v3 }, Ljava/util/Iterator;->hasNext()Z
            move-result v2
            if-eqz v2, :seek91_done
            invoke-interface { v3 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v2
            check-cast v2, Ljava/lang/Integer;
            invoke-virtual { v2 }, Ljava/lang/Integer;->intValue()I
            move-result v2
            invoke-virtual { v0, v1, v2 }, Lcom/shabakaty/downloader/ed3;->e(Ljava/util/ArrayList;I)V
            goto :seek91_loop
            :seek91_done
            nop
        """.trimIndent())

        // Stock seek rows always write false to pl4.e. Mark only the current
        // interval selected, using the same q10 getter as actual playback.
        val row91 = PlayerSeekRow91.method
        val rowCode91 = row91.implementation!!.instructions.toList()
        val flag91 = rowCode91.getOrNull(24)
        val field91 = (flag91 as? ReferenceInstruction)?.reference as? FieldReference
        val flagRegisters91 = flag91 as? TwoRegisterInstruction
        if (row91.implementation!!.registerCount != 11 || rowCode91.size != 30 ||
            flag91?.opcode != Opcode.IPUT_BOOLEAN || field91 == null ||
            field91.definingClass != "Lcom/shabakaty/downloader/pl4;" || field91.name != "e" || field91.type != "Z" ||
            flagRegisters91 == null || flagRegisters91.registerA != 3 || flagRegisters91.registerB != 7 ||
            rowCode91[25].opcode != Opcode.NEW_INSTANCE)
            throw PatchException("Player seek row changed")
        row91.addInstructions(24, """
            const/4 v3, 0x0
            iget-object v0, v8, Lcom/shabakaty/downloader/ed3;->c:Lcom/shabakaty/downloader/q10;
            if-eqz v0, :seek91_mark_done
            invoke-virtual { v0 }, Lcom/shabakaty/downloader/q10;->n()I
            move-result v0
            if-ne v0, v10, :seek91_mark_done
            const/4 v3, 0x1
            :seek91_mark_done
            nop
        """.trimIndent())

        // Only settings-owned native dialogs. Their builder returns an unused Dialog.
        // v0 is dead at return, or overwritten by the following getLayoutParams result
        // (receiver v1) for the three color dialogs. No listeners or options replaced.
        for (fp in listOf(SeekDialog75, HistoryDialog75, SubtitleChoice75, SubtitleReset75,
            SubtitleColorA75, SubtitleColorB75, SubtitleColorC75)) {
            val m = fp.method
            val ins = m.implementation!!.instructions.toList()
            val calls = ins.withIndex().filter { (_, i) ->
                i.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((i as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/appcompat/app/b\$a;" && it.name == "j" &&
                            it.returnType == "Landroidx/appcompat/app/b;" && it.parameterTypes.isEmpty()
                    } == true
            }
            if (calls.size != 1) throw PatchException("Settings dialog call changed: ${m.name}")
            val at = calls.single().index + 1
            val next = ins.getOrNull(at)
            val getter = (next as? ReferenceInstruction)?.reference as? MethodReference
            val receiver = next as? FiveRegisterInstruction
            val safe = next?.opcode == Opcode.RETURN_VOID ||
                (m.implementation!!.registerCount == 7 && next?.opcode == Opcode.INVOKE_VIRTUAL &&
                    receiver?.registerCount == 1 && receiver.registerC == 1 && getter?.name == "getLayoutParams" &&
                    ins.getOrNull(at+1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                    (ins.getOrNull(at+1) as? OneRegisterInstruction)?.registerA == 0)
            if (!safe) throw PatchException("Settings dialog scratch register changed: ${m.name}")
            m.addInstructions(at, """
                move-result-object v0
                invoke-static { v0 }, $MODERN75->dialog(Landroid/app/Dialog;)V
            """.trimIndent())
        }
    }
}
