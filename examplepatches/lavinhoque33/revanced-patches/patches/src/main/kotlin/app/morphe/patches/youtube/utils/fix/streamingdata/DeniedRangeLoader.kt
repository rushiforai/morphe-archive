/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-27.
 */

package app.morphe.patches.youtube.utils.fix.streamingdata

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DENIAL_CHECK = "Lapp/morphe/extension/shared/spoof/StreamAccessDeniedException;" +
    "->isStreamDenial(Ljava/lang/Throwable;)Z"

internal fun BytecodePatchContext.planDeniedRangeLoader(): (() -> Unit)? {
    val loader = mutableClassDefByOrNull("Lcju;")?.methods?.singleOrNull {
        it.toString() == "Lcju;->eg(Lclr;Ljava/io/IOException;I)Lafls;" && !AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: return null
    val body = loader.implementation ?: return null
    if (body.registerCount != 30) return null

    val code = body.instructions
    val fallback = code.indices.singleOrNull {
        code[it].opcode == Opcode.INVOKE_INTERFACE &&
            code[it].getReference<MethodReference>()?.toString() == "Lcjv;->i(Lcjq;ZLuqe;Lclo;)Z"
    } ?: return null

    // After constructing the load error, v3 still holds p2 and both paths overwrite v4.
    val insert = fallback - 2
    val exception = code.getOrNull(insert - 3) as? TwoRegisterInstruction ?: return null
    if (exception.opcode != Opcode.MOVE_OBJECT_FROM16 || exception.registerA != 3 || exception.registerB != 28) {
        return null
    }
    val count = code[insert - 2] as? TwoRegisterInstruction ?: return null
    if (count.opcode != Opcode.MOVE_FROM16 || count.registerA != 4 || count.registerB != 29) return null
    val init = code[insert - 1]
    if (init.opcode != Opcode.INVOKE_DIRECT ||
        init.getReference<MethodReference>()?.toString() != "Luqe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V"
    ) return null

    val source = code[insert] as? TwoRegisterInstruction ?: return null
    if (source.opcode != Opcode.IGET_OBJECT || source.registerA != 4 || source.registerB != 0 ||
        source.getReference<FieldReference>()?.toString() != "Lcju;->e:Lcjv;"
    ) return null

    // Reuse the fatal action load itself so the stock event dispatch and cleanup still run.
    val fatal = code.indices.singleOrNull {
        code[it].opcode == Opcode.SGET_OBJECT &&
            code[it].getReference<FieldReference>()?.toString() == "Lclu;->e:Lafls;"
    } ?: return null
    if (fatal <= fallback || (code[fatal] as? OneRegisterInstruction)?.registerA != 4) return null
    val report = code.getOrNull(fatal + 1) as? FiveRegisterInstruction ?: return null
    if (report.opcode != Opcode.INVOKE_VIRTUAL || report.registerCount != 1 || report.registerC != 4 ||
        report.getReference<MethodReference>()?.toString() != "Lafls;->b()Z"
    ) return null

    return {
        loader.addInstructionsWithLabels(
            insert,
            """
                invoke-static {v3}, $DENIAL_CHECK
                move-result v4
                if-nez v4, :fatal
            """,
            ExternalLabel("fatal", code[fatal]),
        )
    }
}
