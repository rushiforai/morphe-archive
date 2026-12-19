package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val POLISH76 = "Lapp/template/extension/InterfacePolish76;"
private object Notifications76 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/k13;", name = "onViewCreated", parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"))
private object Subscriptions76 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/tf4;", name = "onViewCreated", parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"))
private object UserList76 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/vx4;", name = "onViewCreated", parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"))
private object SearchFilter76 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/u4;", name = "onViewCreated", parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"))
private object SettingsToolbar76 : Fingerprint(definingClass = "Lcom/shabakaty/cinemana/ui/settings/SettingsActivity;", name = "onCreate", parameters = listOf("Landroid/os/Bundle;"))
private object Logout76 : Fingerprint(definingClass = "Lcom/shabakaty/downloader/jg3;", name = "i0", parameters = emptyList())

@Suppress("unused")
val interfacePolish76Patch = patch(
    name = "Minimal interface polish",
    description = "Modern native empty states, retry controls, settings toolbar, advanced search filter and logout confirmation. No changes to data, actions or navigation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)
    extendWith("extensions/extension.mpe")
    execute {
        // Only four original fragment overrides, not a base-class/global UI hook.
        for ((fp, regs) in listOf(Notifications76 to 4, Subscriptions76 to 5, UserList76 to 8, SearchFilter76 to 4)) {
            val m = fp.method
            val code = m.implementation!!.instructions.toList()
            if (m.implementation!!.registerCount != regs || code.take(3).map { it.opcode } !=
                listOf(Opcode.CONST_STRING, Opcode.INVOKE_STATIC, Opcode.INVOKE_SUPER))
                throw PatchException("Native UI lifecycle changed: ${m.definingClass}")
            m.addInstruction(0, "invoke-static/range { p1 .. p1 }, $POLISH76->page(Landroid/view/View;)V")
        }
        val toolbar = SettingsToolbar76.method
        val code = toolbar.implementation!!.instructions.toList()
        // Orientation patch may prepend a hook, so validate the unchanged final call.
        val lastCall = (code.getOrNull(code.lastIndex - 1) as? ReferenceInstruction)?.reference as? MethodReference
        if (toolbar.implementation!!.registerCount != 8 || code.lastOrNull()?.opcode != Opcode.RETURN_VOID ||
            code.count { it.opcode == Opcode.RETURN_VOID } != 1 ||
            lastCall?.definingClass != "Landroidx/navigation/NavController;" || lastCall.name != "i")
            throw PatchException("Settings activity layout changed")
        toolbar.addInstruction(code.lastIndex, "invoke-static/range { p0 .. p0 }, $POLISH76->toolbar(Landroid/app/Activity;)V")
        val logout = Logout76.method
        val body = logout.implementation!!.instructions.toList()
        val show = (body.getOrNull(body.lastIndex - 1) as? ReferenceInstruction)?.reference as? MethodReference
        if (logout.implementation!!.registerCount != 4 || body.lastOrNull()?.opcode != Opcode.RETURN_VOID ||
            body.count { it.opcode == Opcode.RETURN_VOID } != 1 ||
            body.getOrNull(body.lastIndex - 1)?.opcode != Opcode.INVOKE_VIRTUAL ||
            show?.definingClass != "Landroidx/appcompat/app/b\$a;" || show.name != "j" ||
            show.returnType != "Landroidx/appcompat/app/b;" || show.parameterTypes.isNotEmpty())
            throw PatchException("Native logout dialog changed")
        // Native show() result was discarded; v0 is dead at the immediate return.
        logout.addInstructions(body.lastIndex, """
            move-result-object v0
            invoke-static { v0 }, $POLISH76->dialog(Landroid/app/Dialog;)V
        """.trimIndent())
    }
}
