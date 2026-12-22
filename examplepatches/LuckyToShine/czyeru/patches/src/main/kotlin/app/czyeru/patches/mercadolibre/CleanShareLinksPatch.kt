package app.czyeru.patches.mercadolibre

import app.czyeru.patches.shared.Constants.COMPATIBILITY_MERCADO_LIBRE
import app.czyeru.util.findMutableMethodOf
import app.czyeru.util.readOnly
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SHARE_LINKS = "Lapp/czyeru/extension/mercadolibre/ShareLinks;"

/**
 * Android framework calls that put the text of a share or a copy, and the extension method each one becomes.
 * Framework names are never obfuscated, so this needs no fingerprint of Mercado Libre's own code. [sin verificar] Not checked on the APK: Mercado Libre might build its share text another way, or share meli.la short links, which have nothing to remove. The parameters come from the ClearURLs rule for Mercado Libre.
 */
private val HOOKS = mapOf(
    "Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;" to
        "putExtra(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;",
    "Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/CharSequence;)Landroid/content/Intent;" to
        "putExtra(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/CharSequence;)Landroid/content/Intent;",
    "Landroid/content/ClipData;->newPlainText(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Landroid/content/ClipData;" to
        "newPlainText(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Landroid/content/ClipData;",
)

/** Parts of a class name that mark Mercado Pago, checkout or payment code, which this patch must not touch. */
private val PAYMENT_CODE = listOf("mercadopago", "checkout", "payment", "/px/", "wallet")

private val INVOKES = setOf(
    Opcode.INVOKE_VIRTUAL,
    Opcode.INVOKE_VIRTUAL_RANGE,
    Opcode.INVOKE_STATIC,
    Opcode.INVOKE_STATIC_RANGE,
)

private fun MethodReference.descriptor() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun Instruction.hookTarget(): String? {
    if (opcode !in INVOKES) return null
    val reference = (this as ReferenceInstruction).reference as? MethodReference ?: return null
    return HOOKS[reference.descriptor()]
}

@Suppress("unused")
val cleanShareLinksPatch = bytecodePatch(
    name = "Clean share links",
    description = "Removes tracking parameters, like utm_ ones, from Mercado Libre links when you share or copy them.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MERCADO_LIBRE)

    extendWith("extensions/extension.mpe")

    execute {
        var hooked = 0
        classDefForEach { classDef ->
            // The extension itself calls the same methods, so it must keep calling the real ones.
            if (classDef.type.startsWith("Lapp/czyeru/")) return@classDefForEach
            // Leave payment code as it is: Mercado Pago, checkout and payment classes are never changed.
            if (PAYMENT_CODE.any { it in classDef.type.lowercase() }) return@classDefForEach
            classDef.methods.forEach { method ->
                val instructions = method.readOnly().implementation?.instructions?.toList() ?: return@forEach
                val hits = instructions.withIndex().mapNotNull { (index, insn) ->
                    insn.hookTarget()?.let { index to it }
                }
                if (hits.isEmpty()) return@forEach
                val mutable = mutableClassDefBy(classDef).findMutableMethodOf(method)
                hits.forEach { (index, target) ->
                    // Same registers: the receiver (for putExtra) becomes the first argument.
                    val replacement = when (val insn = instructions[index]) {
                        is RegisterRangeInstruction -> "invoke-static/range " +
                            "{v${insn.startRegister} .. v${insn.startRegister + insn.registerCount - 1}}"
                        is FiveRegisterInstruction -> "invoke-static " +
                            listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                                .take(insn.registerCount).joinToString(prefix = "{", postfix = "}") { "v$it" }
                        else -> throw PatchException("Unexpected invoke instruction $insn.")
                    }
                    mutable.replaceInstruction(index, "$replacement, $SHARE_LINKS->$target")
                    hooked++
                }
            }
        }
        if (hooked == 0) throw PatchException("No share or copy calls found in Mercado Libre.")
    }
}
