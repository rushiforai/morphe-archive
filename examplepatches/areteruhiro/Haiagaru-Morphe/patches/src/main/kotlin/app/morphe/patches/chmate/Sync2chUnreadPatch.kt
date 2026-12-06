package app.morphe.patches.chmate

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

internal fun BytecodePatchContext.patchSync2chUnread(version: String) {
    if (version != "0.8.10.242 dev") return
    val importer = mutableClassDefBy("Lo/BatchResultToken;").methods.single {
        it.name == "c" &&
            it.parameterTypes == listOf("Lo/setSkipInvisiable\$r8lambdavCwjfXDiSGcirCy4I008VOiJ_lw;", "I") &&
            it.returnType == "V"
    }
    val write = importer.implementation!!.instructions.withIndex().single { (_, instruction) ->
        instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
            (instruction as ReferenceInstruction).reference.toString() ==
                "Lo/initView;->b(Lo/initView;Ljp/syoboi/a2chMate/client/BoardID;JLjava/lang/String;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Integer;Lo/setShouldShowSkipTime;I)V"
    }
    val first = (write.value as RegisterRangeInstruction).startRegister
    // The native merge already persisted its chosen count. Discard only the stale in-memory value.
    importer.addInstruction(write.index + 1,
        "invoke-static/range {v$first .. v${first + 3}}, Lapp/morphe/extension/chmate/Sync2chUnread;->readApplied(Ljava/lang/Object;Ljava/lang/Object;J)V")
}
