package app.template.patches.tflix

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val MAIN = "Lcom/tflix/rebuilt/MainActivity;"
private val welcomeDialog = Fingerprint(definingClass = MAIN, name = "F", returnType = "V", parameters = emptyList(), filters = listOf(string("communityPrompt"), string("Join TFLIX")))
private val welcomeMenu = Fingerprint(definingClass = MAIN, name = "V", returnType = "V", parameters = emptyList())

/** Set both reads' default to false while retaining the real preference and toggle listener. */
private fun defaultOff(method: MutableMethod) {
    val xs = method.instructions.toList()
    val keys = xs.indices.filter { ((xs[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == "communityPrompt" }
    check(keys.size == 1) { "Unexpected welcome preference key count" }
    val i = keys.single()
    check(xs[i + 1].opcode == Opcode.CONST_4 && (xs[i + 1] as NarrowLiteralInstruction).narrowLiteral == 1)
    val r = (xs[i + 1] as OneRegisterInstruction).registerA
    val call = xs[i + 2]
    val ref = (call as? ReferenceInstruction)?.reference as? MethodReference
    check(call.opcode == Opcode.INVOKE_INTERFACE && ref?.definingClass == "Landroid/content/SharedPreferences;" && ref.name == "getBoolean")
    check(xs[i + 3].opcode == Opcode.MOVE_RESULT)
    // Keep the default register's original value for later code (notably the menu's listener case).
    method.replaceInstruction(i + 1, "const/4 v$r, 0x0")
    method.addInstructions(i + 4, "const/4 v$r, 0x1")
}

internal fun BytecodePatchContext.applyTflixWelcomeDefault(disableByDefault: Boolean) {
    val owner = welcomeMenu.classDef
    val name = "ginTflixWelcomeDefault" + if (disableByDefault) "1" else "0"
    val existing = owner.methods.filter { it.name.startsWith("ginTflixWelcomeDefault") }
    if (existing.isNotEmpty()) {
        check(existing.size == 1 && existing[0].name == name) { "Welcome default already patched differently; patch stock to change it" }
        return
    }
    if (disableByDefault) {
        defaultOff(welcomeDialog.method)
        defaultOff(welcomeMenu.method)
    }
    val marker = ImmutableMethod(owner.type, name, emptyList(), "V", 0x9, emptySet(), emptySet(), MutableMethodImplementation(0)).toMutable()
    marker.addInstructions(0, "return-void")
    check(owner.methods.add(marker))
}
