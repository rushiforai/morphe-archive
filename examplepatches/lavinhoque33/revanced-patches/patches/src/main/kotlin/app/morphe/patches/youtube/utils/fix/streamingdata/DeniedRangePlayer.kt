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
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val IS_STREAM_DENIAL = "Lapp/morphe/extension/shared/spoof/StreamAccessDeniedException;" +
    "->isStreamDenial(Ljava/lang/Throwable;)Z"
private const val MAP_SOURCE_ERROR = "Layw;->cI(Lafxk;Ljava/io/IOException;Lchn;Lchs;" +
    "Lcom/google/android/libraries/youtube/innertube/model/media/VideoStreamingData;JZZ)Lafxn;"

internal fun BytecodePatchContext.planDeniedRangePlayer(): (() -> Unit)? {
    val error = classDefByOrNull("Lafxn;") ?: return null
    for (name in listOf("e", "f")) {
        if (error.fields.none {
                it.name == name && it.type == "Z" && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                    !AccessFlags.STATIC.isSet(it.accessFlags) && !AccessFlags.FINAL.isSet(it.accessFlags)
            }
        ) return null
    }

    val mapper = mutableClassDefByOrNull("Layw;")?.methods?.singleOrNull {
        it.toString() == MAP_SOURCE_ERROR && !AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: return null
    val body = mapper.implementation ?: return null
    if (body.registerCount != 22) return null

    val code = body.instructions
    val access = code.indices.singleOrNull {
        code[it].opcode == Opcode.INSTANCE_OF && code[it].getReference<TypeReference>()?.type == "Lafxr;"
    } ?: return null
    val test = code[access] as TwoRegisterInstruction
    val branch = code.getOrNull(access + 1) ?: return null
    if (test.registerA != 1 || test.registerB != 14 || branch.opcode != Opcode.IF_EQZ ||
        (branch as OneRegisterInstruction).registerA != 1 ||
        code.getOrNull(access + 2)?.getReference<StringReference>()?.string != "net.accessdisallowed"
    ) return null

    val build = code.indices.singleOrNull {
        code[it].getReference<MethodReference>()?.toString() == "Lafxj;->a()Lafxn;"
    } ?: return null
    val result = code.getOrNull(build + 1) ?: return null
    val fatalCheck = code.getOrNull(build + 2) ?: return null
    if (build <= access || result.opcode != Opcode.MOVE_RESULT_OBJECT ||
        (result as OneRegisterInstruction).registerA != 13 || fatalCheck.opcode != Opcode.IF_EQZ ||
        (fatalCheck as OneRegisterInstruction).registerA != 6 ||
        code.getOrNull(build + 3)?.getReference<MethodReference>()?.toString() != "Lafxn;->p()V"
    ) return null

    return {
        // cL passes true in v21 for fatal source errors. Never promote load-error telemetry.
        // The builder in v0 is dead; v13 holds its result and v14 still holds the IOException.
        mapper.addInstructionsWithLabels(build + 2, """
            if-eqz v21, :stock
            invoke-static {v14}, $IS_STREAM_DENIAL
            move-result v0
            if-eqz v0, :stock
            iput-boolean v0, v13, Lafxn;->e:Z
            iput-boolean v0, v13, Lafxn;->f:Z
        """, ExternalLabel("stock", fatalCheck))

        // Extend the native access-disallowed test without moving its incoming branch target.
        mapper.addInstructionsWithLabels(access + 1, """
            if-nez v1, :classify
            if-eqz v21, :classify
            invoke-static {v14}, $IS_STREAM_DENIAL
            move-result v1
        """, ExternalLabel("classify", branch))
    }
}
