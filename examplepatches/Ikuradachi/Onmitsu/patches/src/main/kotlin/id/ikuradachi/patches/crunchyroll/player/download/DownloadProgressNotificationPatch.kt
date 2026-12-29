package id.ikuradachi.patches.crunchyroll.player.download

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import id.ikuradachi.patches.crunchyroll.shared.Constants.COMPATIBILITY_CRUNCHYROLL

@Suppress("unused")
val downloadProgressNotificationPatch = bytecodePatch(
    name = "Show download progress in notification",
    description = "Displays real download progress on episode season notifications instead of an indeterminate bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRUNCHYROLL)
    category("Player")
    extendWith("extensions/extension.mpe")

    execute {
        patchSeasonNotification()
        patchProgressTick()
    }
}

private fun BytecodePatchContext.patchSeasonNotification() {
    val match = SeasonNotificationInvokeFingerprint.matchAll(1..1).single()
    val method = match.method
    val impl = requireNotNull(method.implementation) {
        "Missing implementation for season notification invoke"
    }

    val queueField = match.originalClassDef.instanceFields.single { it.type == "Ljava/util/List;" }
    val progressField = match.instructionMatches[4].getFieldAccessed()
    val indeterminateField = match.instructionMatches[5].getFieldAccessed()

    val notifyCallIdx = match.instructionMatches[5].index + 1
    val notifyInstr = impl.instructions[notifyCallIdx]
    check(notifyInstr.opcode == Opcode.INVOKE_VIRTUAL) {
        "Expected invoke-virtual after indeterminate field write, got ${notifyInstr.opcode}"
    }
    check(notifyInstr.location.labels.isEmpty()) {
        "Unexpected branch label on notification notify call"
    }
    val notifyFiveReg = notifyInstr as FiveRegisterInstruction
    check(notifyFiveReg.registerCount == 3) {
        "Expected 3-register notify call, got ${notifyFiveReg.registerCount}"
    }

    val viewReg = notifyFiveReg.registerC
    val notifIdReg = notifyFiveReg.registerD
    val builderReg = notifyFiveReg.registerE
    val notifyClassName = ((notifyInstr as ReferenceInstruction).reference as MethodReference).definingClass
    val contextField = classDefBy(notifyClassName).instanceFields.single {
        it.type == "Landroid/content/Context;"
    }

    // Both registers are dead after the preceding progress field writes.
    val scratch1Reg = match.instructionMatches[5].getInstruction<TwoRegisterInstruction>().registerA
    val scratch2Reg = match.instructionMatches[4].getInstruction<TwoRegisterInstruction>().registerA
    val p0Reg = impl.registerCount - 2

    check(
        listOf(viewReg, notifIdReg, builderReg, scratch1Reg, scratch2Reg, p0Reg).all { it in 0..15 } &&
            scratch1Reg != scratch2Reg &&
            scratch1Reg !in setOf(viewReg, notifIdReg, builderReg, p0Reg) &&
            scratch2Reg !in setOf(viewReg, notifIdReg, builderReg, p0Reg),
    ) {
        "Unexpected register layout in ${method.definingClass}.${method.name}: " +
            "view=v$viewReg notifId=v$notifIdReg builder=v$builderReg s1=v$scratch1Reg s2=v$scratch2Reg p0=v$p0Reg"
    }

    method.addInstructionsWithLabels(
        notifyCallIdx,
        """
            iget-object v$scratch1Reg, p0, $queueField
            iget-object v$scratch2Reg, v$viewReg, $contextField
            invoke-static {v$scratch2Reg, v$notifIdReg, v$scratch1Reg}, $DOWNLOAD_PROGRESS_HELPER_CLASS->onSeasonNotification(Landroid/content/Context;ILjava/util/List;)I
            move-result v$scratch1Reg
            if-lez v$scratch1Reg, :keep_stock
            iput v$scratch1Reg, v$builderReg, $progressField
            const/4 v$scratch2Reg, 0x0
            iput-boolean v$scratch2Reg, v$builderReg, $indeterminateField
        """.trimIndent(),
        ExternalLabel("keep_stock", notifyInstr),
    )
}

private fun BytecodePatchContext.patchProgressTick() {
    val match = DownloadProgressTickFingerprint.matchAll(1..1).single()
    val method = match.method
    val impl = requireNotNull(method.implementation) {
        "Missing implementation for download progress tick"
    }
    check(impl.registerCount >= 5) {
        "Expected at least 5 registers in ${method.definingClass}.${method.name}, got ${impl.registerCount}"
    }

    val localVideoType = match.originalMethod.parameterTypes.single().toString()
    val localVideoClass = classDefBy(localVideoType)
    val idMethod = localVideoClass.methods.single {
        it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    }
    val percentMethod = localVideoClass.methods.single {
        it.parameterTypes.isEmpty() && it.returnType == "D"
    }
    val stateMethod = localVideoClass.methods.single {
        it.parameterTypes.isEmpty() &&
            it.returnType.startsWith("L") &&
            it.returnType != "Ljava/lang/String;" &&
            classDefByOrNull(it.returnType)?.superclass == "Ljava/lang/Enum;"
    }

    val insertIdx = match.instructionMatches[0].index + 2
    check(impl.instructions[insertIdx].location.labels.isEmpty()) {
        "Unexpected branch label at tick insertion index $insertIdx"
    }

    // Convert double to float first so v0..v2 suffice without bumping registerCount.
    method.addInstructions(
        insertIdx,
        """
            invoke-virtual {p1}, $percentMethod
            move-result-wide v0
            double-to-float v0, v0
            invoke-virtual {p1}, $idMethod
            move-result-object v1
            invoke-virtual {p1}, $stateMethod
            move-result-object v2
            invoke-static {v1, v0, v2}, $DOWNLOAD_PROGRESS_HELPER_CLASS->onProgressTick(Ljava/lang/String;FLjava/lang/Object;)V
        """.trimIndent(),
    )
}
