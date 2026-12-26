/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val VOIP_ROTATION_KEY = "features@voip@enable_rotation"
private const val VOIP_VIDEO_FILTER_KEY = "features@voip@display_videocall_filter"
private const val VOIP_RBT_FINISH_KEY = "features@voip@rbt_call_finish_info"
private const val VOIP_CALL_BG_KEY = "voip@setting_call_background@enable"
private const val VOIP_NEW_UI_CALLBACK_KEY = "features@voip@enable_new_ui_btn_callback"

private object VoipEnableRotationFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string(VOIP_ROTATION_KEY)),
)

private object VoipDisplayFilterUiFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string(VOIP_VIDEO_FILTER_KEY)),
)

private object VoipDisplayFilterEngineFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(VOIP_VIDEO_FILTER_KEY)),
    custom = { method, _ -> method.parameterTypes.size == 4 },
)

private object VoipRbtCallFinishFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string(VOIP_RBT_FINISH_KEY)),
)

private object VoipCallBackgroundFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(string(VOIP_CALL_BG_KEY)),
)

private object VoipNewUiCallbackFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string(VOIP_NEW_UI_CALLBACK_KEY)),
)

private object WebRtcGlShaderInitFingerprint : Fingerprint(
    definingClass = "Lorg/webrtc/GlShader;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/opengl/GLES20;", name = "glLinkProgram"),
    ),
)

private object WebRtcGlShaderUseProgramFingerprint : Fingerprint(
    definingClass = "Lorg/webrtc/GlShader;",
    name = "useProgram",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Landroid/opengl/GLES20;", name = "glUseProgram"),
    ),
)

private object WebRtcGlShaderReleaseFingerprint : Fingerprint(
    definingClass = "Lorg/webrtc/GlShader;",
    name = "release",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Landroid/opengl/GLES20;", name = "glDeleteProgram"),
    ),
)

private object WebRtcMediaCodecEncodeTextureFingerprint : Fingerprint(
    definingClass = "Lorg/webrtc/MediaCodecVideoEncoder;",
    name = "encodeTexture",
    returnType = "Z",
    parameters = listOf("Z", "I", "[F", "J", "Z", "I"),
)

private object WebRtcYuvConverterConvertFingerprint : Fingerprint(
    definingClass = "Lorg/webrtc/YuvConverter;",
    name = "convert",
    returnType = "V",
    parameters = listOf("Ljava/nio/ByteBuffer;", "I", "I", "I", "I", "[F"),
)

private object WebRtcCamera1StartCapturingFingerprint : Fingerprint(
    definingClass = "Lorg/webrtc/Camera1Session;",
    name = "startCapturing",
    returnType = "V",
    parameters = emptyList(),
)

internal val enhanceVideoCallsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.ENHANCE_VIDEO_CALLS, selfReportedHook = true)
        check(VoipEnableRotationFingerprint.matchAll(1..1).size == 1)
        check(VoipDisplayFilterUiFingerprint.matchAll(1..1).size == 1)
        check(VoipDisplayFilterEngineFingerprint.matchAll(1..1).size == 1)
        check(VoipRbtCallFinishFingerprint.matchAll(1..1).size == 1)

        fun patchFlag(
            method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
            key: String,
            expectedParams: List<String>,
            helperName: String,
        ) {
            val insns = method.implementation!!.instructions.toList()
            val keyIdx = insns.indices.single { idx ->
                ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == key
            }
            val keyReg = (insns[keyIdx] as OneRegisterInstruction).registerA
            val invokeIdx = (keyIdx + 1 until minOf(keyIdx + 16, insns.size - 1)).first { idx ->
                val ins = insns[idx]
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                val firstArg = (ins as? FiveRegisterInstruction)?.registerC
                    ?: (ins as? RegisterRangeInstruction)?.startRegister
                ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                    ref != null &&
                    ref.returnType == "I" &&
                    ref.parameterTypes.map { it.toString() } == expectedParams &&
                    firstArg == keyReg &&
                    insns[idx + 1].opcode == Opcode.MOVE_RESULT
            }
            val reg = (insns[invokeIdx + 1] as OneRegisterInstruction).registerA
            method.addInstructions(
                invokeIdx + 2,
                """
                    invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->$helperName(I)I
                    move-result v$reg
                """.trimIndent(),
            )
        }

        val rotMethod = VoipEnableRotationFingerprint.method
        val uiFilterMethod = VoipDisplayFilterUiFingerprint.method
        val engineFilterMethod = VoipDisplayFilterEngineFingerprint.method
        val rbtMethod = VoipRbtCallFinishFingerprint.method

        patchFlag(rotMethod, VOIP_ROTATION_KEY, listOf("Ljava/lang/String;", "I"), "enableVideoCallFeature")
        patchFlag(uiFilterMethod, VOIP_VIDEO_FILTER_KEY, listOf("Ljava/lang/String;"), "enableVideoCallFeature")
        patchFlag(engineFilterMethod, VOIP_VIDEO_FILTER_KEY, listOf("Ljava/lang/String;", "I"), "enableVideoCallFilterV2")
        patchFlag(rbtMethod, VOIP_RBT_FINISH_KEY, listOf("Ljava/lang/String;", "I"), "disableCallRbtFinishBanner")

        registerTouched(PatchId.ENHANCE_VIDEO_CALLS, rotMethod)
        registerTouched(PatchId.ENHANCE_VIDEO_CALLS, uiFilterMethod)
        registerTouched(PatchId.ENHANCE_VIDEO_CALLS, engineFilterMethod)
        registerTouched(PatchId.ENHANCE_VIDEO_CALLS, rbtMethod)

        VoipCallBackgroundFingerprint.matchAll(0..2).forEach { match ->
            patchFlag(match.method, VOIP_CALL_BG_KEY, listOf("Ljava/lang/String;", "I"), "enableVideoCallFeature")
            registerTouched(PatchId.ENHANCE_VIDEO_CALLS, match.method)
        }
        VoipNewUiCallbackFingerprint.matchAll(0..2).forEach { match ->
            patchFlag(match.method, VOIP_NEW_UI_CALLBACK_KEY, listOf("Ljava/lang/String;", "I"), "enableVideoCallFeature")
            registerTouched(PatchId.ENHANCE_VIDEO_CALLS, match.method)
        }

        // Hook WebRTC GlShader (<init>, useProgram, release) for GPU Video Call Beauty Studio.
        check(WebRtcGlShaderInitFingerprint.matchAll(1..1).size == 1)
        check(WebRtcGlShaderUseProgramFingerprint.matchAll(1..1).size == 1)
        check(WebRtcGlShaderReleaseFingerprint.matchAll(1..1).size == 1)

        val shaderInit = WebRtcGlShaderInitFingerprint.method
        val shaderInitImpl = checkNotNull(shaderInit.implementation)
        check(shaderInitImpl.registerCount <= 16) {
            "org.webrtc.GlShader.<init> registerCount out of 4-bit range: ${shaderInitImpl.registerCount}"
        }
        val initInsns = shaderInitImpl.instructions.toList()
        val superIdx = initInsns.indexOfFirst { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ins.opcode == Opcode.INVOKE_DIRECT && ref?.name == "<init>"
        }
        check(superIdx >= 0) { "Object.<init> not found in org.webrtc.GlShader.<init>" }
        shaderInit.addInstructions(
            superIdx + 1,
            """
                invoke-static {p0, p2}, $VIDEO_CALL_BEAUTY->rewriteFragmentShader(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """.trimIndent(),
        )
        registerTouched(PatchId.ENHANCE_VIDEO_CALLS, shaderInit)

        val useMethod = WebRtcGlShaderUseProgramFingerprint.method
        val useImpl = checkNotNull(useMethod.implementation)
        check(useImpl.registerCount <= 16) {
            "org.webrtc.GlShader.useProgram registerCount out of 4-bit range: ${useImpl.registerCount}"
        }
        val useIdx = WebRtcGlShaderUseProgramFingerprint.instructionMatches.single().index
        val useInsn = useImpl.instructions[useIdx]
        val useProgramReg = (useInsn as? FiveRegisterInstruction)?.registerC
            ?: (useInsn as? RegisterRangeInstruction)?.startRegister
            ?: error("Unexpected glUseProgram instruction format")
        check(useProgramReg in 0..15) { "glUseProgram register out of 4-bit range: $useProgramReg" }
        // Insert bottom-up: capture `this` (p0) at entry BEFORE D8 reuses p0 for `iget program`,
        // then upload uniforms right after glUseProgram so per-GlShader EGLContext isolation holds.
        useMethod.addInstruction(
            useIdx + 1,
            "invoke-static {v$useProgramReg}, $VIDEO_CALL_BEAUTY->onUseProgram(I)V",
        )
        useMethod.addInstruction(
            0,
            "invoke-static {p0}, $VIDEO_CALL_BEAUTY->beginUseProgram(Ljava/lang/Object;)V",
        )
        registerTouched(PatchId.ENHANCE_VIDEO_CALLS, useMethod)

        val relMethod = WebRtcGlShaderReleaseFingerprint.method
        val relImpl = checkNotNull(relMethod.implementation)
        check(relImpl.registerCount <= 16) {
            "org.webrtc.GlShader.release registerCount out of 4-bit range: ${relImpl.registerCount}"
        }
        relMethod.addInstruction(
            0,
            "invoke-static {p0}, $VIDEO_CALL_BEAUTY->onReleaseShader(Ljava/lang/Object;)V",
        )
        registerTouched(PatchId.ENHANCE_VIDEO_CALLS, relMethod)

        // Hook outgoing WebRTC video encoder matrices (Hardware MediaCodecVideoEncoder.encodeTexture +
        // Software YuvConverter.convert) and Camera1Session.startCapturing so "Mirror outgoing selfie"
        // flips the exact outgoing frame horizontally on both HW & SW paths while leaving local preview
        // and rear camera untouched.
        check(WebRtcMediaCodecEncodeTextureFingerprint.matchAll(1..1).size == 1)
        val hwEncodeMethod = WebRtcMediaCodecEncodeTextureFingerprint.method
        hwEncodeMethod.addInstructions(
            0,
            """
                invoke-static/range {p3 .. p3}, $VIDEO_CALL_BEAUTY->transformOutgoingMatrix([F)[F
                move-result-object p3
            """.trimIndent(),
        )
        registerTouched(PatchId.ENHANCE_VIDEO_CALLS, hwEncodeMethod)

        check(WebRtcYuvConverterConvertFingerprint.matchAll(1..1).size == 1)
        val swYuvMethod = WebRtcYuvConverterConvertFingerprint.method
        swYuvMethod.addInstructions(
            0,
            """
                invoke-static/range {p6 .. p6}, $VIDEO_CALL_BEAUTY->transformOutgoingMatrix([F)[F
                move-result-object p6
            """.trimIndent(),
        )
        registerTouched(PatchId.ENHANCE_VIDEO_CALLS, swYuvMethod)

        WebRtcCamera1StartCapturingFingerprint.matchAll(0..1).forEach { match ->
            val camStart = match.method
            val camImpl = checkNotNull(camStart.implementation)
            val cls = app.morphe.patcher.patch.mutableClassDefBy(camStart.definingClass)
            val info = cls.fields.singleOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.type == "Landroid/hardware/Camera${'$'}CameraInfo;"
            } ?: return@forEach
            fun inspectsPreview(ins: com.android.tools.smali.dexlib2.iface.instruction.Instruction, name: String): Boolean {
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                return ins.opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ref != null && ref.definingClass == "Landroid/hardware/Camera;" &&
                    ref.name == name && ref.parameterTypes.isEmpty() && ref.returnType == "V"
            }
            if (AccessFlags.STATIC.isSet(camStart.accessFlags)) return@forEach
            val startCode = camImpl.instructions.toList()
            val start = startCode.indices.singleOrNull { inspectsPreview(startCode[it], "startPreview") }
                ?: return@forEach
            val stop = cls.methods.singleOrNull { candidate ->
                !AccessFlags.STATIC.isSet(candidate.accessFlags) && candidate.returnType == "V" &&
                    candidate.implementation?.instructions?.any { inspectsPreview(it, "stopPreview") } == true
            } ?: return@forEach
            if (stop == camStart || runCatching {
                    assertRegistersNotWritten(startCode.take(start + 1), intArrayOf(camImpl.registerCount - 1),
                        "VideoCallBeauty camera receiver")
                }.isFailure) return@forEach
            bakeStringStub(VIDEO_CALL_BEAUTY, "bakedCameraInfoField", info.name)
            camStart.addInstruction(
                start + 1,
                "invoke-static/range {p0 .. p0}, $VIDEO_CALL_BEAUTY->onCameraStarted(Ljava/lang/Object;)V",
            )
            stop.addInstruction(0,
                "invoke-static/range {p0 .. p0}, $VIDEO_CALL_BEAUTY->onCameraStopped(Ljava/lang/Object;)V")
            registerTouched(PatchId.ENHANCE_VIDEO_CALLS, camStart)
            registerTouched(PatchId.ENHANCE_VIDEO_CALLS, stop)
        }

        attachZaxorSettings("attachEnhanceVideoCalls")
    }
}
