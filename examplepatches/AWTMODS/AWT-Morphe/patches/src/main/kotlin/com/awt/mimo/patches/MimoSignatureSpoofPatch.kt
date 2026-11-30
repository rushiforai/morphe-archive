package com.awt.mimo.patches

import app.morphe.patcher.patch.patch
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction  // Key import
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.awt.mimo.patches.Constants.COMPATIBILITY_MIMO

@Suppress("unused")
val mimoSignatureSpoofPatch = patch(
    name = "Signature spoof",
    description = "Redirects PackageManager.getPackageInfo(...) through the " +
        "universal SignatureSpoof helper so the original release signing " +
        "certificate is returned, bypassing license/signature checks. " +
        "REQUIRES the universal 'Signature spoof' patch to be enabled as well.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MIMO)

    execute {
        val method = SignatureCheckFingerprint.methodOrNull
            ?: error("Signature check method not found. Adjust SignatureCheckFingerprint.")

        replaceGetPackageInfoInvoke(method)
    }
}

private fun replaceGetPackageInfoInvoke(method: Method) {
    val impl = method.implementation as? MutableMethodImplementation
        ?: error("Method has no implementation: ${method.definingClass}->${method.name}")

    // Traverse in reverse order to avoid index issues after replacement
    for (i in impl.instructions.indices.reversed()) {
        val insn = impl.instructions[i]
        if (insn.opcode != Opcode.INVOKE_VIRTUAL) continue

        val old = insn as? BuilderInstruction35c ?: continue
        val ref = old.reference as? MethodReference ?: continue

        if (ref.definingClass != "Landroid/content/pm/PackageManager;") continue
        if (ref.name != "getPackageInfo") continue

        // Use replaceInstruction instead of direct assignment
        impl.replaceInstruction(
            i,
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                old.registerCount,
                old.registerC,
                old.registerD,
                old.registerE,
                old.registerF,
                old.registerG,
                ImmutableMethodReference(
                    "Lapp/morphe/extension/signature/SignatureSpoof;",
                    ref.name,
                    ref.parameterTypes,
                    ref.returnType,
                ),
            ),
        )
    }
}