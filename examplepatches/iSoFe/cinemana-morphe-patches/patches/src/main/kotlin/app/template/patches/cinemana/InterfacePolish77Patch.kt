package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val UI77 = "Lapp/template/extension/InterfacePolish77;"
private object Filter77 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/u4;", name = "onViewCreated", parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"))
private object Notifications77 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/k13;", name = "onViewCreated", parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"))
private object Subscriptions77 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/tf4;", name = "onViewCreated", parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"))
private object Lists77 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/vx4;", name = "onViewCreated", parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"))
private object Search77 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/yy3;", name = "onViewCreated", parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"))
private object Sheet77 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/on;", name = "onViewCreated", parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"))
private object DetailSheet77 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/d15;", name = "o2", parameters = emptyList())
private object Popup77 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/se3;", name = "invoke", parameters = emptyList())
private object AppSettingsDialog77 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/lb;", name = "t", parameters = listOf("Ljava/lang/Object;"))
private object SubscriptionDialog77 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/sf4;", name = "invoke", parameters = listOf("Ljava/lang/Object;"))
private object UserListDialog77 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/ux4;", name = "invoke", parameters = listOf("Ljava/lang/Object;"))
private object ToastInt77 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/vj\$a;", name = "a", parameters = listOf("Lcom/shabakaty/downloader/vj;", "I"))
private object ToastString77 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/vj\$a;", name = "b", parameters = listOf("Lcom/shabakaty/downloader/vj;", "Ljava/lang/String;"))
private object ToastUtil77 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/wt2;", name = "m", parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"))

@Suppress("unused")
val interfacePolish77Patch = patch(
    name = "Modern menus and landscape filters",
    description = "Split landscape tablet filters, native menu and dialog surfaces, scoped loading indicators and compatible native toasts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)
    extendWith("extensions/extension.mpe")
    execute {
        // Stage76 may have prepended its entry hook. Insert AFTER the original super
        // call, while p0 and p1 still hold fragment and root, without changing it.
        for ((fp, regs) in listOf(Filter77 to 4, Notifications77 to 4, Subscriptions77 to 5, Lists77 to 8, Search77 to 5, Sheet77 to 5)) {
            val m = fp.method
            val body = m.implementation!!.instructions.toList()
            val calls = body.withIndex().filter { (_, i) ->
                i.opcode == Opcode.INVOKE_SUPER &&
                    ((i as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.name == "onViewCreated" && it.parameterTypes == listOf("Landroid/view/View;", "Landroid/os/Bundle;")
                    } == true
            }
            if (m.implementation!!.registerCount != regs || calls.size != 1 ||
                calls.single().index !in 2..3 || body.take(calls.single().index).takeLast(2).map { it.opcode } !=
                listOf(Opcode.CONST_STRING, Opcode.INVOKE_STATIC))
                throw PatchException("Native UI lifecycle changed: ${m.definingClass}")
            m.addInstruction(calls.single().index + 1, "invoke-static/range { p0 .. p1 }, $UI77->page(Ljava/lang/Object;Landroid/view/View;)V")
        }

        // The shared bottom sheet class is also used by Downloads and casting.
        // Mark only the two detail-page native sheet instances at construction.
        val detail = DetailSheet77.method
        val constructors = detail.implementation!!.instructions.toList().withIndex().filter { (_, i) ->
            i.opcode == Opcode.INVOKE_DIRECT &&
                ((i as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == "Lcom/shabakaty/downloader/on;" && it.name == "<init>" && it.parameterTypes.isEmpty()
                } == true
        }
        if (detail.implementation!!.registerCount != 20 || constructors.size != 2 ||
            constructors.any { (it.value as? FiveRegisterInstruction)?.let { r -> r.registerCount != 1 || r.registerC != 1 } != false })
            throw PatchException("Detail sheet creation changed")
        for (call in constructors.asReversed()) detail.addInstruction(call.index + 1, "invoke-static { v1 }, $UI77->markSheet(Ljava/lang/Object;)V")

        // Native filter category dropdown only. The helper checks the exact anchor
        // ID so other PowerSpinner instances retain their existing behavior/style.
        val popup = Popup77.method
        val pc = popup.implementation!!.instructions.toList()
        val shows = pc.withIndex().filter { (_, i) ->
            i.opcode == Opcode.INVOKE_VIRTUAL &&
                ((i as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == "Landroid/widget/PopupWindow;" && it.name == "showAsDropDown" &&
                        it.parameterTypes == listOf("Landroid/view/View;", "I", "I")
                } == true
        }
        val showRegs = shows.singleOrNull()?.value as? FiveRegisterInstruction
        if (popup.implementation!!.registerCount != 5 || showRegs == null || showRegs.registerCount != 4 ||
            showRegs.registerC != 1 || showRegs.registerD != 0)
            throw PatchException("Native popup anchor changed")
        popup.addInstruction(shows.single().index, "invoke-static { v1, v0 }, $UI77->popup(Landroid/widget/PopupWindow;Landroid/view/View;)V")

        // Remaining known settings/list confirmation call sites. v0 is unused
        // after show: next native instruction is SGET_OBJECT, then RETURN_OBJECT.
        for ((fp, regs) in listOf(AppSettingsDialog77 to 6, SubscriptionDialog77 to 9, UserListDialog77 to 9)) {
            val m = fp.method
            val body = m.implementation!!.instructions.toList()
            val calls = body.withIndex().filter { (_, i) ->
                i.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((i as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/appcompat/app/b\$a;" && it.name == "j" &&
                            it.returnType == "Landroidx/appcompat/app/b;" && it.parameterTypes.isEmpty()
                    } == true
            }
            if (m.implementation!!.registerCount != regs || calls.size != 1 ||
                calls.single().index != body.lastIndex - 2 ||
                body.takeLast(2).map { it.opcode } != listOf(Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT))
                throw PatchException("Native confirmation changed: ${m.definingClass}")
            m.addInstructions(calls.single().index + 1, """
                move-result-object v0
                invoke-static { v0 }, $UI77->dialog(Landroid/app/Dialog;)V
            """.trimIndent())
        }

        // Preserve Toast.show, original text, duration and Android policy.
        // Presentation helper is no-op for OS-managed toasts and non-allowlisted owners.
        for ((fp, expected) in listOf(ToastInt77 to listOf(3,3), ToastString77 to listOf(2), ToastUtil77 to listOf(1))) {
            val m = fp.method
            val calls = m.implementation!!.instructions.toList().withIndex().filter { (_, i) ->
                i.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((i as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroid/widget/Toast;" && it.name == "show" && it.parameterTypes.isEmpty()
                    } == true
            }
            if (calls.map { (it.value as? FiveRegisterInstruction)?.let { r -> if (r.registerCount == 1) r.registerC else -1 } } != expected)
                throw PatchException("Native toast call changed: ${m.definingClass}")
            for (call in calls.asReversed()) {
                val reg = (call.value as FiveRegisterInstruction).registerC
                m.addInstruction(call.index, "invoke-static { v$reg }, $UI77->toast(Landroid/widget/Toast;)V")
            }
        }
    }
}
