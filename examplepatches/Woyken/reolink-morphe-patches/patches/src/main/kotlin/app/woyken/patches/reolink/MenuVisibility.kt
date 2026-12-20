package app.woyken.patches.reolink

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SET_MENU_VISIBLE = "setMenuVisible"

/**
 * `ConsolePreviewFragment.reloadMenus()` reads a field such as `cloudButton`
 * or `groupTalk` and then calls `setMenuVisible(view, text, visible)`.
 *
 * Insert `const/4 v<visible>, 0` immediately before that call. The view is
 * still part of the layout and still gets bound, but the app's own visibility
 * pass always hides it. This survives the fragment being recreated because
 * the call site is patched, not the current view instance.
 */
internal fun hideMenuEntry(method: MutableMethod, fieldName: String) {
    val instructions = method.implementation!!.instructions.toList()

    val fieldIndex = instructions.indexOfFirst { instruction ->
        val ref = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        instruction.opcode == Opcode.IGET_OBJECT && ref?.name == fieldName
    }
    check(fieldIndex >= 0) { "$fieldName read not found in ${method.name}" }

    val invokeIndex = (fieldIndex + 1..minOf(fieldIndex + 40, instructions.lastIndex)).firstOrNull { index ->
        val instruction = instructions[index]
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_DIRECT && ref?.name == SET_MENU_VISIBLE
    } ?: error("$SET_MENU_VISIBLE after $fieldName not found in ${method.name}")

    val invoke = instructions[invokeIndex] as? FiveRegisterInstruction
        ?: error("$SET_MENU_VISIBLE has an unexpected shape")
    check(invoke.registerCount == 4) { "unexpected $SET_MENU_VISIBLE arity ${invoke.registerCount}" }

    // FiveRegisterInstruction names its registers C..G: C=this, D=view,
    // E=text, F=visible. Replacing D would blank the view instead.
    check(invoke.registerCount == 4)
    method.addInstructions(invokeIndex, "const/4 v${invoke.registerF}, 0x0")
}
