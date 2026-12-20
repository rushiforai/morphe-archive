package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TOOLBAR105 = "Landroidx/appcompat/widget/Toolbar;"
private object AstraNativeTitle105 : Fingerprint(
    definingClass = TOOLBAR105,
    name = "setTitle",
    parameters = listOf("Ljava/lang/CharSequence;"),
    returnType = "V",
)

@Suppress("unused")
val astraIdentityPatch = patch(
    name = "Astra identity",
    description = "Adds a theme-colored Astra suffix to Cinemana's branded main toolbar and rounds its background without changing native navigation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)
    dependsOn(settingsLayoutPatch)
    extendWith("extensions/extension.mpe")
    execute {
        val method = AstraNativeTitle105.method
        val impl = method.implementation ?: throw PatchException("Native toolbar title implementation missing")
        val code = impl.instructions.toList()
        val store = code.getOrNull(code.size - 2)
        val title = (store as? ReferenceInstruction)?.reference as? FieldReference
        val regs = store as? TwoRegisterInstruction
        val textCall = code.getOrNull(code.size - 3)
        val text = (textCall as? ReferenceInstruction)?.reference as? MethodReference
        val args = textCall as? FiveRegisterInstruction
        if (impl.registerCount != 5 || code.lastOrNull()?.opcode != Opcode.RETURN_VOID ||
            code.count { it.opcode == Opcode.RETURN_VOID } != 1 ||
            store?.opcode != Opcode.IPUT_OBJECT || title?.definingClass != TOOLBAR105 ||
            title?.name != "O" || title?.type != "Ljava/lang/CharSequence;" ||
            regs?.registerA != 4 || regs?.registerB != 3 ||
            textCall?.opcode != Opcode.INVOKE_VIRTUAL || text?.definingClass != "Landroid/widget/TextView;" ||
            text?.name != "setText" || text?.parameterTypes?.map { it.toString() } != listOf("Ljava/lang/CharSequence;") ||
            args?.registerCount != 2 || args?.registerC != 0 || args?.registerD != 4
        ) throw PatchException("Cinemana 5.3.3 toolbar title changed")
        // p0 remains v3. Let original setTitle store its unmodified title first.
        method.addInstruction(code.lastIndex,
            "invoke-static/range { p0 .. p0 }, Lapp/template/extension/AstraIdentity105;->afterTitle(Landroid/view/View;)V")
    }
}
