package app.zdrgon.patches.webvideocaster.misc

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.webvideocaster.shared.Constants.COMPATIBILITY_WEB_VIDEO_CASTER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

@Suppress("unused")
val hideSubscriptionErrorBannerPatch = bytecodePatch(
    name = "Hide subscription error banner",
    description = "Hides the 'contact support' error message that pops up on the welcome screen in patched builds, even though nothing is actually broken. Premium and the rest of the app keep working as normal.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEB_VIDEO_CASTER)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        UnexpectedErrorDispatcherFingerprint.method.apply {
            val insns = instructions.toList()
            val supportCodes = setOf("UTHS001", "UTHS002", "UTHS003")
            val toastCalls = insns.indices.filter { index ->
                val insn = insns[index]
                if (insn.opcode != Opcode.INVOKE_STATIC) return@filter false
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@filter false
                if (ref.returnType != "V" ||
                    ref.parameterTypes.map { it.toString() } !=
                    listOf("Landroid/content/Context;", "Ljava/lang/String;")
                ) {
                    return@filter false
                }

                val code = (maxOf(0, index - 3) until index).mapNotNull { j ->
                    val prev = insns[j]
                    if (prev.opcode == Opcode.CONST_STRING) {
                        ((prev as? ReferenceInstruction)?.reference as? StringReference)?.string
                    } else {
                        null
                    }
                }.lastOrNull()
                code in supportCodes
            }
            if (toastCalls.size != 3) {
                throw PatchException(
                    "Expected 3 support-code error messages in the dispatcher, found ${toastCalls.size}.",
                )
            }
            toastCalls.forEach { replaceInstruction(it, "nop") }
        }
        logger.info("Web Video Caster: support-code error messages on the welcome screen are hidden.")
    }
}
