package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object ProfileCreated69 : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/jg3;",
    name = "onViewCreated",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

@Suppress("unused")
val accountLayoutPatch = patch(
    name = "Minimal account layout",
    description = "Modern full-width account cards and outline icons, keeping native account actions and unified native settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)
    dependsOn(settingsLayoutPatch)
    extendWith("extensions/extension.mpe")
    execute {
        val method = ProfileCreated69.method
        val impl = method.implementation ?: throw PatchException("Native account lifecycle has no code")
        val body = impl.instructions.toList()

        // Cinemana 5.3.3 jg3.onViewCreated uses four registers:
        // p0=v1, p1=v2 (View), p2=v3 (Bundle).
        // The original move-result-object at code unit 11 overwrites v2 with
        // the binding, then iget-object replaces it with xv2 (LiveData).
        // Calling install(p1) at return therefore fails Android verification.
        val expected = listOf(
            Opcode.CONST_STRING, Opcode.INVOKE_STATIC, Opcode.INVOKE_SUPER,
            Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST,
            Opcode.IGET_OBJECT, Opcode.CONST_STRING, Opcode.INVOKE_VIRTUAL,
            Opcode.RETURN_VOID,
        )
        val superCall = body.getOrNull(2) as? FiveRegisterInstruction
        val superRef = (body.getOrNull(2) as? ReferenceInstruction)?.reference as? MethodReference
        val checkCall = body.getOrNull(1) as? FiveRegisterInstruction
        val checkRef = (body.getOrNull(1) as? ReferenceInstruction)?.reference as? MethodReference
        if (impl.registerCount != 4 || body.map { it.opcode } != expected ||
            (body[0] as? OneRegisterInstruction)?.registerA != 0 ||
            checkCall?.registerCount != 2 || checkCall?.registerC != 2 || checkCall?.registerD != 0 ||
            checkRef?.definingClass != "Lcom/shabakaty/downloader/j32;" || checkRef?.name != "e" ||
            checkRef?.returnType != "V" ||
            superCall?.registerCount != 3 || superCall?.registerC != 1 ||
            superCall?.registerD != 2 || superCall?.registerE != 3 ||
            superRef?.definingClass != "Lcom/shabakaty/downloader/hj;" ||
            superRef?.name != "onViewCreated" || superRef?.returnType != "V" ||
            superRef?.parameterTypes?.map { it.toString() } != listOf("Landroid/view/View;", "Landroid/os/Bundle;") ||
            (body[4] as? OneRegisterInstruction)?.registerA != 2
        ) throw PatchException("Stage71 account view register/lifecycle changed; refusing unsafe patch")

        // Native superclass has initialized the view. Insert before the
        // original binding access, while p1 still has type android.view.View.
        // No new registers, no original instruction changes.
        method.addInstruction(3,
            "invoke-static/range { p1 .. p1 }, Lapp/template/extension/AccountLayout69;->install(Landroid/view/View;)V")
    }
}
