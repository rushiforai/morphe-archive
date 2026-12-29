package app.template.patches.helium.fullscreen

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.helium.titaniumCompatibility
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXCLUSIVE_ACCESS_BUBBLE = "Lorg/chromium/chrome/browser/ui/ExclusiveAccessBubble;"
private const val STRING = "Ljava/lang/String;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"

private val INVOKES = setOf(
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE,
    Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE,
)
private val STATIC_INVOKES = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)

private fun MethodReference.params() = parameterTypes.map(CharSequence::toString)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun parameterRegisters(method: Method) =
    method.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1

private fun thisRegister(method: MutableMethod): Int {
    val registers = method.implementation?.registerCount
        ?: throw PatchException("ExclusiveAccessBubble.${method.name} has no implementation")
    return registers - parameterRegisters(method)
}

private fun invokeVirtual(register: Int, method: String) =
    if (register < 16) "invoke-virtual {v$register}, $method"
    else "invoke-virtual/range {v$register .. v$register}, $method"

@Suppress("unused")
val hideFullscreenExitNoticePatch = bytecodePatch(
    name = "Hide fullscreen exit notice",
    description = "Hides the fullscreen exit instruction snackbar.",
    default = false,
) {
    compatibleWith(titaniumCompatibility())

    execute {
        classDefByOrNull(EXCLUSIVE_ACCESS_BUBBLE)
            ?: throw PatchException("ExclusiveAccessBubble not found")
        val bubble = mutableClassDefBy(EXCLUSIVE_ACCESS_BUBBLE)
        val show = bubble.methods.singleOrNull {
            it.name == "show" && it.returnType == "V" && it.parameterTypes.isEmpty() &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: throw PatchException("ExclusiveAccessBubble.show() must be unique")
        val hide = bubble.methods.singleOrNull {
            it.name == "hide" && it.returnType == "V" && it.parameterTypes.isEmpty() &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: throw PatchException("ExclusiveAccessBubble.hide() must be unique")
        // Titanium 159 still ships update(String). Newer Chromium adds a boolean;
        // keep matching any void update whose first argument is the message text.
        val updates = bubble.methods.filter {
            it.name == "update" && it.returnType == "V" &&
                it.parameterTypes.firstOrNull()?.toString() == STRING &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        if (updates.isEmpty()) throw PatchException("ExclusiveAccessBubble.update not found")

        val showInstructions = show.implementation?.instructions?.toList()
            ?: throw PatchException("ExclusiveAccessBubble.show() has no implementation")
        val factory = showInstructions.firstNotNullOfOrNull { insn ->
            insn.methodRef()?.takeIf {
                insn.opcode in STATIC_INVOKES && it.returnType.startsWith("L") &&
                    (CHAR_SEQUENCE in it.params() || STRING in it.params())
            }
        } ?: throw PatchException("ExclusiveAccessBubble.show() snackbar factory not found")
        val snackbarType = factory.returnType

        val hideCall = "${bubble.type}->${hide.name}()V"
        val showThis = thisRegister(show)
        // Drop any leftover snackbar, then skip building a new one. Fullscreen
        // entry and the exit gesture stay on the native ExclusiveAccess path.
        show.addInstructions(
            0,
            """
                ${invokeVirtual(showThis, hideCall)}
                return-void
            """,
        )

        updates.forEach { update ->
            val instructions = update.implementation?.instructions?.toList()
                ?: throw PatchException("ExclusiveAccessBubble.update has no implementation")
            val showIndices = instructions.mapIndexedNotNull { index, insn ->
                val ref = insn.methodRef() ?: return@mapIndexedNotNull null
                if (insn.opcode in INVOKES && ref.returnType == "V" && ref.params() == listOf(snackbarType) &&
                    ref.definingClass != snackbarType) index else null
            }
            if (showIndices.isEmpty()) {
                throw PatchException("ExclusiveAccessBubble.update snackbar show not found")
            }
            val updateThis = thisRegister(update)
            showIndices.sortedDescending().forEach { index ->
                val insn = update.implementation!!.instructions.elementAt(index)
                when (insn) {
                    is RegisterRangeInstruction, is FiveRegisterInstruction -> Unit
                    else -> throw PatchException("Unexpected fullscreen snackbar show instruction: ${insn.opcode}")
                }
                update.replaceInstruction(index, invokeVirtual(updateThis, hideCall))
            }
        }
    }
}
