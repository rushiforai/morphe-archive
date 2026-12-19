package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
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
