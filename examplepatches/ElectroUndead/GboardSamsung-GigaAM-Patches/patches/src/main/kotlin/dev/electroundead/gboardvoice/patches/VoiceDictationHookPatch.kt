package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal val voiceDictationHookPatch = bytecodePatch(
    description = "Route Gboard dictation through the standalone GigaAM offline recognizer.",
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    dependsOn(voiceExtensionCarrierPatch)

    execute {
        val facilitator = findClassByLogTag(
            "com/google/android/apps/inputmethod/libs/voiceime/SpeechRecognitionFacilitator",
        )
        val startRecognition = facilitator.findMethodWithString(
            "Failed to get a valid recognizer. This is uncommon.",
            parameterCount = 3,
            returnType = "V",
        )
        checkLocalRegisters(startRecognition)
        startRecognition.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1, p2, p3}, ${VoiceConstants.ON_START_RECOGNITION}
                move-result v0
                if-eqz v0, :gigaam_stock_start
                return-void
                :gigaam_stock_start
                nop
            """.trimIndent(),
        )

        val voiceInputManager = findClassByLogTag(
            "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager",
        )
        val startVoiceInput = voiceInputManager.methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.implementation?.instructions?.any {
                    it.isReference("startVoiceInput() : %s : %s")
                } == true
        }
        if (startVoiceInput != null) {
            checkLocalRegisters(startVoiceInput)
            startVoiceInput.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, ${VoiceConstants.ON_VOICE_BUTTON}
                    move-result v0
                    if-eqz v0, :gigaam_stock_start_voice_input
                    return-void
                    :gigaam_stock_start_voice_input
                    nop
                """.trimIndent(),
            )
        }
        val stopListening = voiceInputManager.findMethodWithString(
            "Cannot stop when UI is closed or Mic is not listening",
            parameterCount = 1,
            returnType = "V",
        )
        val stopVoiceInput = voiceInputManager.findMethodWithString(
            "stopVoiceInput() : %s, with reason: %s",
            parameterCount = 1,
            returnType = "V",
        )
        val stopCall = "invoke-static {}, ${VoiceConstants.ON_STOP_RECOGNITION}"
        stopListening.addInstructions(0, stopCall)
        stopVoiceInput.addInstructions(0, stopCall)

        // Smart Dictation (SD) path used when Advanced Voice / NGA handles dictation.
        val smartDictation = findClassByLogTagOrNull(
            "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation",
        )
        if (smartDictation != null) {
            val sdStart = smartDictation.methods.firstOrNull { method ->
                method.parameterTypes.isEmpty() &&
                    method.implementation?.instructions?.any { it.isReference("Starting %s [SD]") } == true
            }
            if (sdStart != null) {
                val insns = sdStart.implementation?.instructions.orEmpty()
                val startingIdx = insns.indexOfFirst { it.isReference("Starting %s [SD]") }
                val idleResetCallRef = if (startingIdx >= 0) {
                    (startingIdx + 1 until insns.size).firstNotNullOfOrNull { i ->
                        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.takeIf {
                            it.definingClass == smartDictation.type &&
                                it.parameterTypes.isEmpty() &&
                                it.returnType == "V"
                        }
                    }
                } else {
                    null
                }
                val alreadyOpenIdx = insns.indexOfFirst {
                    it.isReference("inputStream is already open, Ignoring call to open [SD]")
                }
                val newMicIdx = if (alreadyOpenIdx >= 0) {
                    (alreadyOpenIdx until insns.size).firstOrNull {
                        insns[it].opcode == Opcode.NEW_INSTANCE
                    } ?: -1
                } else {
                    -1
                }
                val afterMicIdx = findSdAudioOpenTarget(insns, newMicIdx)
                if (newMicIdx >= 0 && afterMicIdx > newMicIdx) {
                    val reg = (insns[newMicIdx] as OneRegisterInstruction).registerA
                    val hoistedConsts = collectHoistedLiteralConsts(insns, newMicIdx, afterMicIdx)
                    val constSetup = hoistedConsts.joinToString("\n") { (r, literal) ->
                        "const/16 v$r, 0x${literal.toString(16)}"
                    }
                    val skipBlock = if (constSetup.isEmpty()) {
                        """
                            invoke-static {}, ${VoiceConstants.IS_SMART_DICTATION_ACTIVE}
                            move-result v$reg
                            if-nez v$reg, :gigaam_sd_skip_mic
                        """.trimIndent()
                    } else {
                        """
                            invoke-static {}, ${VoiceConstants.IS_SMART_DICTATION_ACTIVE}
                            move-result v$reg
                            if-eqz v$reg, :gigaam_sd_open_mic
                            $constSetup
                            goto/16 :gigaam_sd_skip_mic
                            :gigaam_sd_open_mic
                            nop
                        """.trimIndent()
                    }
                    sdStart.addInstructionsWithLabels(
                        newMicIdx,
                        skipBlock,
                        ExternalLabel("gigaam_sd_skip_mic", sdStart.getInstruction(afterMicIdx)),
                    )
                }
                sdStart.addInstructions(
                    0,
                    "invoke-static {p0}, ${VoiceConstants.ON_SMART_DICTATION_START}",
                )
                val idleResetMethod = idleResetCallRef?.let { ref ->
                    smartDictation.methods.firstOrNull { m ->
                        m.name == ref.name && m.parameterTypes.isEmpty() && m.returnType == "V"
                    }
                }
                val idleInsns = idleResetMethod?.implementation?.instructions.orEmpty()
                if (idleResetMethod != null &&
                    idleInsns.size == 4 &&
                    idleInsns[0].opcode == Opcode.IGET_OBJECT &&
                    idleInsns[1].opcode == Opcode.INVOKE_VIRTUAL &&
                    idleInsns[2].opcode == Opcode.INVOKE_VIRTUAL &&
                    idleInsns[3].opcode == Opcode.RETURN_VOID
                ) {
                    val schedulerField = (idleInsns[0] as ReferenceInstruction).reference as FieldReference
                    val durationMethod = (idleInsns[1] as ReferenceInstruction).reference as MethodReference
                    val scheduleMethod = (idleInsns[2] as ReferenceInstruction).reference as MethodReference
                    val replacement = ImmutableMethod(
                        idleResetMethod.definingClass,
                        idleResetMethod.name,
                        idleResetMethod.parameters,
                        idleResetMethod.returnType,
                        idleResetMethod.accessFlags,
                        idleResetMethod.annotations,
                        idleResetMethod.hiddenApiRestrictions,
                        MutableMethodImplementation(2),
                    ).toMutable().apply {
                        addInstructionsWithLabels(
                            0,
                            """
                                invoke-static {}, ${VoiceConstants.IS_SMART_DICTATION_ACTIVE}
                                move-result v0
                                if-nez v0, :gigaam_sd_skip_idle
                                iget-object v0, p0, $schedulerField
                                invoke-virtual {v0}, $durationMethod
                                invoke-virtual {v0}, $scheduleMethod
                                :gigaam_sd_skip_idle
                                return-void
                            """.trimIndent(),
                        )
                    }
                    smartDictation.methods.remove(idleResetMethod)
                    smartDictation.methods.add(replacement)
                }
            }

            val sdOnAudioOpen = smartDictation.findMethodWithStringOrNull(
                "%s started with %s [SD]",
                parameterCount = 1,
                returnType = "V",
            )
            if (sdOnAudioOpen != null) {
                val orationMgrType = findClassByLogTagOrNull(
                    "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/OrationManager",
                )?.type
                val insns = sdOnAudioOpen.implementation?.instructions.orEmpty()
                val orationFieldIdx = if (orationMgrType != null) {
                    insns.indexOfFirst { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                        insn.opcode == Opcode.IGET_OBJECT && ref?.type == orationMgrType
                    }
                } else {
                    -1
                }
                val monitorExitIdx = if (orationFieldIdx >= 0) {
                    (orationFieldIdx + 1 until insns.size).firstOrNull {
                        insns[it].opcode == Opcode.MONITOR_EXIT
                    } ?: -1
                } else {
                    -1
                }
                if (orationFieldIdx >= 0 && monitorExitIdx > orationFieldIdx) {
                    val reg = (insns[orationFieldIdx] as OneRegisterInstruction).registerA
                    sdOnAudioOpen.addInstructionsWithLabels(
                        orationFieldIdx,
                        """
                            invoke-static {}, ${VoiceConstants.IS_SMART_DICTATION_ACTIVE}
                            move-result v$reg
                            if-nez v$reg, :gigaam_sd_skip_oration
                        """.trimIndent(),
                        ExternalLabel("gigaam_sd_skip_oration", sdOnAudioOpen.getInstruction(monitorExitIdx)),
                    )
                }
            }

            val sdStop = smartDictation.methods.firstOrNull { method ->
                method.parameterTypes.size == 1 &&
                    method.implementation?.instructions?.any {
                        it.isReference("Stopping %s with status %s [SD]")
                    } == true
            }
            sdStop?.addInstructions(
                0,
                "invoke-static {p0}, ${VoiceConstants.ON_SMART_DICTATION_STOP}",
            )

            // The framework's Smart Dictation capture runs through
            // MicrophoneInputStream (Labnj). When GigaAM intercepts, keep the
            // stock lifecycle (UI, idle timeout, onSmartDictationStop) but make
            // its capture stream inert so the stock S3 recognizer cannot insert
            // a second transcript.
            val micStreamClass = mutableClassDefByOrNull("Labnj;")
            if (micStreamClass != null) {
                val micStreamCtor = micStreamClass.methods.firstOrNull { m ->
                    m.name == "<init>" && m.parameterTypes.isEmpty() && m.returnType == "V"
                }
                if (micStreamCtor != null && micStreamCtor.implementation?.instructions?.isNotEmpty() == true) {
                    micStreamCtor.addInstructionsWithLabels(
                        1,
                        """
                            invoke-static {}, ${VoiceConstants.IS_SMART_DICTATION_ACTIVE}
                            move-result v0
                            if-eqz v0, :gigaam_sd_stock_mic_stream
                            return-void
                        """.trimIndent(),
                        ExternalLabel(
                            "gigaam_sd_stock_mic_stream",
                            micStreamCtor.getInstruction(1),
                        ),
                    )
                }
                val micStreamRead = micStreamClass.methods.firstOrNull { m ->
                    m.name == "read" &&
                        m.parameterTypes == listOf("[B", "I", "I") &&
                        m.returnType == "I"
                }
                if (micStreamRead != null) {
                    val originalReadStart = micStreamRead.getInstruction(0)
                    micStreamRead.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, ${VoiceConstants.IS_SMART_DICTATION_ACTIVE}
                            move-result v0
                            if-eqz v0, :gigaam_sd_stock_read
                            const/4 v0, -1
                            return v0
                        """.trimIndent(),
                        ExternalLabel("gigaam_sd_stock_read", originalReadStart),
                    )
                }
            }
        }

        val voiceLaunchClass = mutableClassDefByOrNull { classDef ->
            classDef.methods.any { method ->
                method.parameterTypes == listOf("Lojj;") &&
                    method.returnType == "Z" &&
                    method.implementation?.instructions?.any {
                        it.isReference("handleLaunchVoice - Sending dictation start request. [SDG]")
                    } == true
            }
        }
        val voiceLaunchMethod = voiceLaunchClass?.methods?.firstOrNull { method ->
            method.parameterTypes == listOf("Lojj;") &&
                method.returnType == "Z" &&
                method.implementation?.instructions?.any {
                    it.isReference("handleLaunchVoice - Sending dictation start request. [SDG]")
                } == true
        }
        if (voiceLaunchMethod != null) {
            val launchInsns = voiceLaunchMethod.implementation?.instructions.orEmpty()
            val launchLogIdx = launchInsns.indexOfFirst {
                it.isReference("handleLaunchVoice - Sending dictation start request. [SDG]")
            }
            if (launchLogIdx >= 0) {
                val insertIdx = launchLogIdx + 2
                voiceLaunchMethod.addInstructionsWithLabels(
                    insertIdx,
                    """
                        invoke-static {}, ${VoiceConstants.ON_VOICE_BUTTON}
                        move-result v5
                        if-eqz v5, :gigaam_sd_stock_voice_launch
                        const/4 v5, 1
                        return v5
                    """.trimIndent(),
                    ExternalLabel(
                        "gigaam_sd_stock_voice_launch",
                        voiceLaunchMethod.getInstruction(insertIdx),
                    ),
                )
            }
        }

        // Legacy / Regular Dictation ([RD]) mic button handler used when Enhanced Voice Typing is OFF.
        val legacyLaunchClass = mutableClassDefByOrNull { classDef ->
            classDef.methods.any { method ->
                method.returnType == "Z" &&
                    method.implementation?.instructions?.any {
                        it.isReference("consuming LAUNCH_VOICE_IME [RD]")
                    } == true
            }
        }
        val legacyLaunchMethod = legacyLaunchClass?.methods?.firstOrNull { method ->
            method.returnType == "Z" &&
                method.implementation?.instructions?.any {
                    it.isReference("consuming LAUNCH_VOICE_IME [RD]")
                } == true
        }
        if (legacyLaunchMethod != null) {
            val legacyInsns = legacyLaunchMethod.implementation?.instructions.orEmpty()
            val legacyLogIdx = legacyInsns.indexOfFirst {
                it.isReference("consuming LAUNCH_VOICE_IME [RD]")
            }
            if (legacyLogIdx >= 0) {
                val insertIdx = legacyLogIdx + 2
                legacyLaunchMethod.addInstructionsWithLabels(
                    insertIdx,
                    """
                        invoke-static {}, ${VoiceConstants.ON_VOICE_BUTTON}
                        move-result v0
                        if-eqz v0, :gigaam_rd_stock_voice_launch
                        const/4 v0, 1
                        return v0
                    """.trimIndent(),
                    ExternalLabel(
                        "gigaam_rd_stock_voice_launch",
                        legacyLaunchMethod.getInstruction(insertIdx),
                    ),
                )
            }
        }

        val imsClass = findGoogleInputMethodServiceClass()
        val onStartInputView = imsClass.methods.first {
            it.name == "onStartInputView" &&
                it.parameterTypes == listOf("Landroid/view/inputmethod/EditorInfo;", "Z") &&
                it.returnType == "V"
        }
        val onWindowHidden = imsClass.methods.first {
            it.name == "onWindowHidden" &&
                it.parameterTypes.isEmpty() &&
                it.returnType == "V"
        }
        onStartInputView.applyVoidExitLifecycleDelegate(
            VoiceConstants.ON_INPUT_VIEW_STARTED,
            "p0 .. p0",
        )
        onWindowHidden.applyVoidExitLifecycleDelegate(
            VoiceConstants.ON_INPUT_WINDOW_HIDDEN,
            "",
        )

        val softKeyboardView = mutableClassDefByOrNull(
            "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;",
        )
        val dispatchTouch = softKeyboardView?.methods?.firstOrNull {
            it.name == "dispatchTouchEvent" &&
                it.parameterTypes == listOf("Landroid/view/MotionEvent;") &&
                it.returnType == "Z"
        }
        if (dispatchTouch != null) {
            checkLocalRegisters(dispatchTouch)
            dispatchTouch.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p0, p1}, ${VoiceConstants.ON_SOFT_KEYBOARD_TOUCH}
                    move-result v0
                    if-eqz v0, :gigaam_stock_touch
                    const/4 v0, 0x1
                    return v0
                    :gigaam_stock_touch
                    nop
                """.trimIndent(),
            )
        }
    }
}

private fun BytecodePatchContext.findClassByLogTag(tag: String): MutableClass =
    findClassByLogTagOrNull(tag)
        ?: error("GigaAM: class with log tag '$tag' not found")

private fun BytecodePatchContext.findClassByLogTagOrNull(tag: String): MutableClass? =
    mutableClassDefByOrNull { classDef ->
        classDef.methods.any { method ->
            method.name == "<clinit>" &&
                method.implementation?.instructions?.any { it.isReference(tag) } == true
        }
    }

private fun MutableClass.findMethodWithString(
    needle: String,
    parameterCount: Int,
    returnType: String,
): MutableMethod = findMethodWithStringOrNull(needle, parameterCount, returnType)
    ?: error("GigaAM: method containing '$needle' not found in $type")

private fun MutableClass.findMethodWithStringOrNull(
    needle: String,
    parameterCount: Int,
    returnType: String,
): MutableMethod? = methods.firstOrNull { method ->
    method.parameterTypes.size == parameterCount &&
        method.returnType == returnType &&
        method.implementation?.instructions?.any { it.isReference(needle) } == true
}

private fun BytecodePatchContext.findGoogleInputMethodServiceClass(): MutableClass =
    mutableClassDefByOrNull { classDef ->
        classDef.superclass == "Landroid/inputmethodservice/InputMethodService;" &&
            classDef.methods.any { it.name == "onStartInputView" } &&
            classDef.methods.any { it.name == "onWindowHidden" }
    } ?: error("GigaAM: GoogleInputMethodService class not found")

private fun checkLocalRegisters(method: MutableMethod) {
    val impl = checkNotNull(method.implementation) {
        "GigaAM: missing implementation in ${method.definingClass}->${method.name}"
    }
    val paramWords = 1 + method.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
    check(impl.registerCount - paramWords >= 1) {
        "GigaAM: need at least 1 local register in ${method.definingClass}->${method.name}"
    }
}

/**
 * Locates the start of the AudioSessionResult(OPENED) builder right after MicrophoneInputStream
 * open, AudioFocus/logger setup, and AudioSession$start$1 coroutine launch. Falls back to the
 * first no-arg void interface call (AudioSession.d.G/H) if "audio/wav" is absent.
 */
private fun findSdAudioOpenTarget(insns: List<Instruction>, newMicIdx: Int): Int {
    if (newMicIdx < 0) return -1
    val wavIdx = (newMicIdx + 1 until insns.size).firstOrNull { insns[it].isReference("audio/wav") }
    if (wavIdx != null) {
        val protoIdx = (wavIdx + 1 until insns.size).firstOrNull { insns[it].opcode == Opcode.SGET_OBJECT }
        if (protoIdx != null) return protoIdx
    }
    return (newMicIdx + 1 until insns.size).firstOrNull { i ->
        if (insns[i].opcode != Opcode.INVOKE_INTERFACE) return@firstOrNull false
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.parameterTypes.isEmpty() && ref.returnType == "V"
    }?.let { it - 1 } ?: -1
}

/**
 * R8 sometimes hoists a `const/4` (e.g. `1` for proto oneof case) into the skipped coroutine setup
 * right before building AudioSessionResult(OPENED). Re-emitting any such constant on the skip path
 * keeps DEX register types valid on ART verification.
 */
private fun collectHoistedLiteralConsts(
    insns: List<Instruction>,
    startIdx: Int,
    targetIdx: Int,
): List<Pair<Int, Int>> {
    val written = mutableSetOf<Int>()
    val neededBeforeWrite = linkedSetOf<Int>()
    for (i in targetIdx until insns.size) {
        val insn = insns[i]
        when (insn.opcode) {
            Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32, Opcode.RETURN_OBJECT -> break
            Opcode.IPUT, Opcode.IPUT_BOOLEAN, Opcode.IPUT_BYTE, Opcode.IPUT_CHAR,
            Opcode.IPUT_SHORT, Opcode.IPUT_OBJECT, Opcode.IPUT_WIDE,
            -> {
                val two = insn as TwoRegisterInstruction
                if (two.registerA !in written) neededBeforeWrite += two.registerA
                if (two.registerB !in written) neededBeforeWrite += two.registerB
            }
            Opcode.SGET_OBJECT, Opcode.SGET, Opcode.SGET_BOOLEAN,
            Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST,
            Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT, Opcode.NEW_INSTANCE,
            -> written += (insn as OneRegisterInstruction).registerA
            Opcode.IGET, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN,
            Opcode.MOVE, Opcode.MOVE_OBJECT,
            -> {
                val two = insn as TwoRegisterInstruction
                if (two.registerB !in written) neededBeforeWrite += two.registerB
                written += two.registerA
            }
            else -> Unit
        }
    }
    if (neededBeforeWrite.isEmpty()) return emptyList()
    return neededBeforeWrite.mapNotNull { reg ->
        val def = (targetIdx - 1 downTo startIdx).firstOrNull { idx ->
            val insn = insns[idx]
            insn is OneRegisterInstruction && insn.registerA == reg && insn is NarrowLiteralInstruction
        }?.let { insns[it] as NarrowLiteralInstruction }
        def?.let { reg to it.narrowLiteral }
    }
}
