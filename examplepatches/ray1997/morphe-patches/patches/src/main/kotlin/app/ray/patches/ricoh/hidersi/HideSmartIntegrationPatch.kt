package app.ray.patches.ricoh.hidersi

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.ray.patches.shared.Constants.COMPATIBILITY_RICOH
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Copies the sorted menu-item array without the RICOH Smart Integration entry, keeping the
 * original order. `v0` holds the array, `v1` is free after the sort and doubles as the register
 * holding the entry to drop; `v2` to `v5` are scratch.
 */
private const val MENU_ARRAY_COMPACTION = """
    const/4 v2, 0x0
    const/4 v3, 0x0
    sget-object v1, Lci1;->v:Lci1;
    array-length v4, v0
    :cond_top
    if-ge v3, v4, :cond_done
    aget-object v5, v0, v3
    if-eq v5, v1, :cond_skip
    aput-object v5, v0, v2
    add-int/lit8 v2, v2, 0x1
    :cond_skip
    add-int/lit8 v3, v3, 0x1
    goto :cond_top
    :cond_done
    invoke-static {v0, v2}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;
    move-result-object v0
    check-cast v0, [Lci1;
"""

/** The array builders declare only `v0` and `v1`; the compaction loop needs up to `v5`. */
private fun widenRegisters(method: MutableMethod) {
    val implementation = method.implementation
        ?: throw PatchException("The menu array method has no body")
    if (implementation.registerCount >= 6) return
    // The patcher wraps the dexlib2 implementation in a proxy subclass, so the private
    // registerCount field lives on one of the superclasses.
    var type: Class<*>? = implementation.javaClass
    var field: java.lang.reflect.Field? = null
    while (type != null && field == null) {
        field = type.declaredFields.find { it.name == "registerCount" && it.type == Int::class.javaPrimitiveType }
        type = type.superclass
    }
    val registerCount = field ?: throw PatchException("No registerCount field on ${implementation.javaClass.name}")
    registerCount.isAccessible = true
    registerCount.setInt(implementation, 6)
}

@Suppress("unused")
val hideSmartIntegrationPatch = bytecodePatch(
    name = "Hide RICOH Smart Integration",
    description = "Removes the RICOH Smart Integration tile from the home menu, the MFP top-menu " +
        "item lists and the sign-up suggestion in Other settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RICOH)

    execute {
        // 1. Drop the RICOH Smart Integration entry from both menu-item arrays. That removes the
        //    home tile, the RSI menu page it opens, and the RSI rows in the top-menu lists.
        for (fingerprint in listOf(MenuArrayPFingerprint, MenuArrayZFingerprint)) {
            val method = fingerprint.method
            if (method.returnType != "[Lci1;" || method.parameterTypes.isNotEmpty()) {
                throw PatchException("Unexpected menu array method ${method.name}${method.returnType}")
            }
            val instructions = method.implementation?.instructions
                ?: throw PatchException("The menu array method has no body")
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (returnIndex != instructions.lastIndex) {
                throw PatchException("The menu array method does not end with a return")
            }
            widenRegisters(method)
            method.addInstructionsWithLabels(returnIndex, MENU_ARRAY_COMPACTION)
        }

        // 2. Always hide the RSI sign-up notification row in Other settings. The method loads
        //    GONE into a register and applies it behind a support check; make it unconditional
        //    by turning that check into a plain jump to its own target.
        val promoMethod = SignUpPromoRowFingerprint.method
        val promoInstructions = promoMethod.implementation?.instructions
            ?: throw PatchException("The sign-up row method has no body")
        val loadIndex = promoInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.IGET_OBJECT &&
                instruction is Instruction22c &&
                (instruction.reference as? FieldReference)?.let {
                    it.definingClass == "Llw2;" && it.name == "bindUseRSISignUpNotificationVisibility"
                } == true
        }
        if (loadIndex < 0) {
            throw PatchException("The sign-up row visibility load is missing")
        }
        val guardIndex = (loadIndex - 1 downTo maxOf(0, loadIndex - 6))
            .firstOrNull { promoInstructions[it].opcode == Opcode.IF_NEZ }
            ?: throw PatchException("The sign-up row has no support check to skip")
        val guard = promoInstructions[guardIndex] as BuilderInstruction21t
        promoMethod.replaceInstruction(guardIndex, BuilderInstruction10t(Opcode.GOTO, guard.target))
    }
}
