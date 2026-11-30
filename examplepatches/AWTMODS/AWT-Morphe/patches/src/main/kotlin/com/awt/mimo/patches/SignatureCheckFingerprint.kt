package com.awt.mimo.patches

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object SignatureCheckFingerprint : Fingerprint(
    custom = { method, _ ->
        method.implementation?.instructions?.any { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                (insn as? ReferenceInstruction)?.reference?.let { ref ->
                    ref is MethodReference &&
                        ref.definingClass == "Landroid/content/pm/PackageManager;" &&
                        ref.name == "getPackageInfo"
                } == true
        } == true
    }
)