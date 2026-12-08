package id.ikuradachi.patches.crunchyroll.player.download

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import id.ikuradachi.patches.crunchyroll.shared.Constants.COMPATIBILITY_CRUNCHYROLL

private const val ON_LOST_DEBOUNCE_HEX = "0x7d0"

@Suppress("unused")
val downloadKeepAlivePatch = bytecodePatch(
    name = "Keep downloads alive on screen off",
    description = "Keeps offline downloads running with the screen off by holding a bounded partial wake lock, preventing premature foreground service teardown between queued episodes, unpausing DownloadManager at startup, and narrowing network-loss detection to the default network.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRUNCHYROLL)
    category("Player")
    extendWith("extensions/extension.mpe")

    execute {
        patchNotificationsDismissService()
        patchNotificationsDismissServiceWrapper()
        patchDownloadManagerInitialResume()
        patchNetworkChangeRegister()
    }
}

private fun BytecodePatchContext.patchNotificationsDismissService() {
    val startMatch = NotificationsDismissServiceOnStartCommandFingerprint.matchAll(1..1).single()
    val startMethod = startMatch.method
    val startImpl = requireNotNull(startMethod.implementation) {
        "Missing implementation for NotificationsDismissService.onStartCommand"
    }
    val enteredStrIdx = startMatch.instructionMatches[1].index
    val stopForegroundIdx = startMatch.instructionMatches[2].index
    val p0Reg = startImpl.registerCount - 4
    val acquireInvoke = if (p0Reg <= 15) {
        "invoke-static {p0}, $DOWNLOAD_KEEP_ALIVE_HELPER_CLASS->acquireWakeLock(Landroid/content/Context;)V"
    } else {
        "invoke-static/range {p0 .. p0}, $DOWNLOAD_KEEP_ALIVE_HELPER_CLASS->acquireWakeLock(Landroid/content/Context;)V"
    }

    // Apply highest-index edit first so enteredStrIdx remains valid.
    startMethod.addInstruction(
        stopForegroundIdx + 1,
        "invoke-static {}, $DOWNLOAD_KEEP_ALIVE_HELPER_CLASS->releaseWakeLock()V",
    )
    startMethod.addInstruction(enteredStrIdx, acquireInvoke)

    NotificationsDismissServiceOnTaskRemovedFingerprint.matchAll(1..1).single().method.addInstruction(
        0,
        "invoke-static {}, $DOWNLOAD_KEEP_ALIVE_HELPER_CLASS->releaseWakeLock()V",
    )
    NotificationsDismissServiceOnTimeoutSingleFingerprint.matchAll(1..1).single().method.addInstruction(
        0,
        "invoke-static {}, $DOWNLOAD_KEEP_ALIVE_HELPER_CLASS->releaseWakeLock()V",
    )
    NotificationsDismissServiceOnTimeoutDualFingerprint.matchAll(1..1).single().method.addInstruction(
        0,
        "invoke-static {}, $DOWNLOAD_KEEP_ALIVE_HELPER_CLASS->releaseWakeLock()V",
    )

    val serviceClass = startMatch.classDef
    if (serviceClass.methods.none { it.name == "onDestroy" && it.parameterTypes.isEmpty() }) {
        val onDestroyMethod = MutableMethod(
            ImmutableMethod(
                serviceClass.type,
                "onDestroy",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                null,
                null,
                MutableMethodImplementation(1),
            ),
        )
        onDestroyMethod.addInstructions(
            0,
            """
                invoke-static {}, $DOWNLOAD_KEEP_ALIVE_HELPER_CLASS->releaseWakeLock()V
                invoke-super {p0}, Landroid/app/Service;->onDestroy()V
                return-void
            """.trimIndent(),
        )
        serviceClass.methods.add(onDestroyMethod)
    }
}

private fun BytecodePatchContext.patchNotificationsDismissServiceWrapper() {
    val stopMatch = NotificationsDismissServiceWrapperStopIfEmptyFingerprint.matchAll(1..1).single()
    val stopMethod = stopMatch.method
    val stopImpl = requireNotNull(stopMethod.implementation) {
        "Missing implementation for NotificationsDismissServiceWrapper.stopIfEmpty"
    }
    val stopInstructions = stopImpl.instructions

    val mapField = stopMatch.instructionMatches[0].getFieldAccessed()
    val runningField = stopMatch.instructionMatches[1].getFieldAccessed()
    val pendingField = stopMatch.instructionMatches[2].getFieldAccessed()
    val contextField = stopMatch.instructionMatches[3].getFieldAccessed()
    val stopServiceMatch = stopMatch.instructionMatches[4]
    val stopServiceIdx = stopServiceMatch.index
    val putRunningIdx = stopMatch.instructionMatches[5].index

    val stopServiceInstr = stopServiceMatch.getInstruction<FiveRegisterInstruction>()
    check(stopServiceInstr.registerCount == 2) {
        "Unexpected stopService registerCount=${stopServiceInstr.registerCount}"
    }
    val contextReg = stopServiceInstr.registerC
    val intentReg = stopServiceInstr.registerD
    val p0Reg = stopImpl.registerCount - 1
    val specReg = (0..minOf(15, p0Reg - 1)).first { it != contextReg && it != intentReg }
    check(
        contextReg in 0..15 &&
            intentReg in 0..15 &&
            p0Reg in 0..15 &&
            setOf(contextReg, intentReg, specReg, p0Reg).size == 4,
    ) {
        "Unexpected register layout in ${stopMethod.definingClass}.${stopMethod.name}"
    }

    check(putRunningIdx == stopServiceIdx + 2) {
        "Unexpected stopService -> iput-boolean layout ($stopServiceIdx -> $putRunningIdx)"
    }
    check(stopInstructions[stopServiceIdx].location.labels.isEmpty()) {
        "Unexpected branch label on stopService instruction in ${stopMethod.definingClass}.${stopMethod.name}"
    }
    val returnInstr = stopInstructions[putRunningIdx + 1]
    check(returnInstr.opcode == Opcode.RETURN_VOID) {
        "Expected return-void after iput-boolean in ${stopMethod.definingClass}.${stopMethod.name}"
    }

    stopMethod.addInstructionsWithLabels(
        stopServiceIdx,
        """
            const-string v$specReg, "${mapField.name}:${runningField.name}:${pendingField.name}"
            invoke-static {v$contextReg, v$intentReg, p0, v$specReg}, $DOWNLOAD_KEEP_ALIVE_HELPER_CLASS->scheduleOrStopService(Landroid/content/Context;Landroid/content/Intent;Ljava/lang/Object;Ljava/lang/String;)Z
            move-result v$specReg
            if-eqz v$specReg, :keep_running
        """.trimIndent(),
        ExternalLabel("keep_running", returnInstr),
    )
    stopMethod.removeInstruction(stopServiceIdx + 4)

    val clearMatch = NotificationsDismissServiceWrapperClearAllFingerprint.matchAll(1..1).single()
    val clearMethod = clearMatch.method
    val clearInstructions = requireNotNull(clearMethod.implementation).instructions
    val stopTarget = stopMatch.originalMethod
    val clearCallIdx = clearInstructions.indices.single { idx ->
        val instr = clearInstructions[idx]
        instr.opcode == Opcode.INVOKE_VIRTUAL &&
            (instr as ReferenceInstruction).reference == stopTarget
    }
    val flagReg = clearMatch.instructionMatches[1].getInstruction<FiveRegisterInstruction>().registerC
    check(flagReg in 0..15) {
        "Unexpected scratch register v$flagReg in ${clearMethod.definingClass}.${clearMethod.name}"
    }

    // Apply highest-index edit first so clearCallIdx remains valid.
    clearMethod.addInstructions(
        clearCallIdx + 1,
        """
            const/4 v$flagReg, 0x0
            invoke-static {v$flagReg}, $DOWNLOAD_KEEP_ALIVE_HELPER_CLASS->setImmediateStop(Z)V
        """.trimIndent(),
    )
    clearMethod.addInstructions(
        clearCallIdx,
        """
            const/4 v$flagReg, 0x1
            invoke-static {v$flagReg}, $DOWNLOAD_KEEP_ALIVE_HELPER_CLASS->setImmediateStop(Z)V
        """.trimIndent(),
    )

    val putMatch = NotificationsDismissServiceWrapperPutFingerprint.matchAll(1..1).single()
    val putMethod = putMatch.method
    val putImpl = requireNotNull(putMethod.implementation) {
        "Missing implementation for NotificationsDismissServiceWrapper.put"
    }
    val putInstructions = putImpl.instructions
    val isEmptyIdx = putMatch.instructionMatches[2].index
    check(
        putInstructions[isEmptyIdx + 1].opcode == Opcode.MOVE_RESULT &&
            putInstructions[isEmptyIdx + 2].opcode == Opcode.IF_EQZ,
    ) {
        "Unexpected isEmpty() check layout in ${putMethod.definingClass}.${putMethod.name}"
    }
    val resultReg = (putInstructions[isEmptyIdx + 1] as OneRegisterInstruction).registerA
    val putP0Reg = putImpl.registerCount - 2
    check(resultReg in 0..15 && putP0Reg in 0..15) {
        "Expected 4-bit registers in ${putMethod.definingClass}.${putMethod.name}"
    }
    val cond31Instr = requireNotNull(
        (putInstructions[isEmptyIdx + 2] as BuilderOffsetInstruction).target.location.instruction,
    ) {
        "Missing branch target instruction in ${putMethod.definingClass}.${putMethod.name}"
    }
    val startFgsInstr = putInstructions[isEmptyIdx + 3]

    putMethod.addInstructionsWithLabels(
        isEmptyIdx + 3,
        """
            invoke-static {}, $DOWNLOAD_KEEP_ALIVE_HELPER_CLASS->cancelPendingStop()V
            iget-boolean v$resultReg, p0, $runningField
            if-eqz v$resultReg, :start_fgs
            iget-object v$resultReg, p0, $contextField
            invoke-static {v$resultReg}, $DOWNLOAD_KEEP_ALIVE_HELPER_CLASS->acquireWakeLock(Landroid/content/Context;)V
            goto :already_running
        """.trimIndent(),
        ExternalLabel("start_fgs", startFgsInstr),
        ExternalLabel("already_running", cond31Instr),
    )
}

private fun BytecodePatchContext.patchDownloadManagerInitialResume() {
    val dmMatch = ExoDownloadingModuleGetDownloadManagerFingerprint.matchAll(1..1).single()
    val onCreateMatch = DownloadServiceOnCreateFingerprint.matchAll(1..1).single()

    val setDownloadsPausedRef = onCreateMatch.instructionMatches[1].getMethodCalled()
    check(setDownloadsPausedRef.definingClass == dmMatch.originalMethod.returnType) {
        "Unexpected DownloadManager method definingClass: ${setDownloadsPausedRef.definingClass} != ${dmMatch.originalMethod.returnType}"
    }

    val dmMethod = dmMatch.method
    val dmImpl = requireNotNull(dmMethod.implementation) {
        "Missing implementation for ExoDownloadingModule.getDownloadManager"
    }
    val sputIdx = dmMatch.instructionMatches[3].index
    val sputInstr = dmImpl.instructions[sputIdx]
    val dmReg = (sputInstr as OneRegisterInstruction).registerA
    val zeroReg = if (dmReg == 0) 1 else 0
    check(dmReg in 0..15 && zeroReg in 0..15) {
        "Expected 4-bit registers in ${dmMethod.definingClass}.${dmMethod.name}"
    }

    val existingLabels = sputInstr.location.labels.toList()
    dmMethod.addInstructions(
        sputIdx,
        """
            const/4 v$zeroReg, 0x0
            invoke-virtual {v$dmReg, v$zeroReg}, $setDownloadsPausedRef
        """.trimIndent(),
    )

    val entryLocation = dmImpl.instructions[sputIdx].location
    for (label in existingLabels) {
        check(sputInstr.location.labels.remove(label)) {
            "Failed to detach branch label in ${dmMethod.definingClass}.${dmMethod.name}"
        }
        entryLocation.labels.add(label)
    }
}

private fun BytecodePatchContext.patchNetworkChangeRegister() {
    val ctorMatch = NetworkChangeRegisterCtorFingerprint.matchAll(1..1).single()
    val regIdx = ctorMatch.instructionMatches[3].index
    val regInstr = ctorMatch.instructionMatches[3].getInstruction<FiveRegisterInstruction>()
    check(regInstr.registerCount == 3) {
        "Unexpected registerNetworkCallback registerCount=${regInstr.registerCount}"
    }
    ctorMatch.method.replaceInstruction(
        regIdx,
        "invoke-virtual {v${regInstr.registerC}, v${regInstr.registerE}}, Landroid/net/ConnectivityManager;->registerDefaultNetworkCallback(Landroid/net/ConnectivityManager\$NetworkCallback;)V",
    )

    val onLostMatch = NetworkChangeRegisterOnLostFingerprint.matchAll(1..1).single()
    val delayIdx = onLostMatch.instructionMatches[1].index
    val delayReg = onLostMatch.instructionMatches[1].getInstruction<OneRegisterInstruction>().registerA
    onLostMatch.method.replaceInstruction(
        delayIdx,
        "const-wide/16 v$delayReg, $ON_LOST_DEBOUNCE_HEX",
    )
}
