package com.topgboard.voicefirst.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

val autoCollapseVoiceFirstPatch = bytecodePatch(
    name = "Auto-Collapse to Voice-First Pill",
    description = "Automatically opens Gboard into the collapsed voice-first toolbar whenever a normal text field opens and starts Rambler dictation immediately (hot mic, no tap on the mic needed), skipping passwords, PINs, numbers, emails, and URIs.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(voiceFirstExtensionCarrierPatch, ramblerInVoiceToolbarPatch)

    execute {
        // Discover AccessoryInputModeManager (zyd)
        val zydClass = findClassByPredicate("AccessoryInputModeManager (zyd)") { cls ->
            cls.containsString("com/google/android/libraries/inputmethod/accessory/AccessoryInputModeManager") &&
                cls.methods.any { m ->
                    m.returnType == "Z" &&
                        m.parameterTypes.size == 5 &&
                        m.parameterTypes[1].toString() == "Landroid/view/inputmethod/EditorInfo;" &&
                        m.parameterTypes[2].toString() == "Z" &&
                        m.parameterTypes[3].toString() == "Ljava/util/Map;"
                }
        }

        // Discover onStartInputView handler: n(Laeuk;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Ladbe;)Z
        val startInputMethod = zydClass.findMethod("AccessoryInputModeManager.onStartInputView") { m ->
            m.returnType == "Z" &&
                m.parameterTypes.size == 5 &&
                m.parameterTypes[1].toString() == "Landroid/view/inputmethod/EditorInfo;" &&
                m.parameterTypes[2].toString() == "Z" &&
                m.parameterTypes[3].toString() == "Ljava/util/Map;"
        }
        val aeukType = startInputMethod.parameterTypes[0].toString()

        // Discover private A(Laeuk;Landroid/view/inputmethod/EditorInfo;)V call inside n(...)
        val startInsns = startInputMethod.implementation!!.instructions
        val callAIdx = startInsns.indexOfFirst {
            it.opcode == Opcode.INVOKE_DIRECT &&
                it.methodRefOrNull()?.let { ref ->
                    ref.definingClass == zydClass.type &&
                        ref.parameterTypes.map { p -> p.toString() } == listOf(aeukType, "Landroid/view/inputmethod/EditorInfo;") &&
                        ref.returnType == "V"
                } == true
        }
        check(callAIdx >= 0) { "Call to A(aeuk, EditorInfo) not found in ${zydClass.type}->${startInputMethod.name}" }
        val callAInvoke = startInsns[callAIdx] as FiveRegisterInstruction
        val aeukReg = callAInvoke.registerD
        val editorInfoReg = callAInvoke.registerE

        // Discover voice-availability checks inside A(aeuk, EditorInfo)
        val methodARef = startInsns[callAIdx].methodRefOrNull()!!
        val methodA = zydClass.findMethod("zyd.A") { m ->
            m.name == methodARef.name && m.parameterTypes.size == 2
        }
        val aInsns = methodA.implementation!!.instructions
        val aeukSupportsVoiceRef = aInsns.firstOrNull {
            it.opcode == Opcode.INVOKE_INTERFACE &&
                it.methodRefOrNull()?.let { ref ->
                    ref.definingClass == aeukType && ref.parameterTypes.isEmpty() && ref.returnType == "Z"
                } == true
        }?.methodRefOrNull() ?: error("aeuk.D() not found in ${zydClass.type}->${methodA.name}")

        val aeukGetContextRef = aInsns.firstOrNull {
            it.opcode == Opcode.INVOKE_INTERFACE &&
                it.methodRefOrNull()?.let { ref ->
                    ref.definingClass == aeukType && ref.parameterTypes.isEmpty() && ref.returnType == "Landroid/content/Context;"
                } == true
        }?.methodRefOrNull() ?: error("aeuk.a() not found in ${zydClass.type}->${methodA.name}")

        val aniqCheckRef = aInsns.firstOrNull {
            it.opcode == Opcode.INVOKE_STATIC &&
                it.methodRefOrNull()?.let { ref ->
                    ref.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;", "Landroid/view/inputmethod/EditorInfo;", "Z") &&
                        ref.returnType == "Z"
                } == true
        }?.methodRefOrNull() ?: error("aniq.c(Context, EditorInfo, Z) not found in ${zydClass.type}->${methodA.name}")

        val afcvIncognitoRef = aInsns.firstOrNull {
            it.opcode == Opcode.INVOKE_STATIC &&
                it.methodRefOrNull()?.let { ref ->
                    ref.parameterTypes.isEmpty() && ref.returnType == "Z" &&
                        ref.definingClass != aInsns.first().methodRefOrNull()?.definingClass
                } == true
        }?.methodRefOrNull() ?: error("afcv.f() not found in ${zydClass.type}->${methodA.name}")

        // Wait: make sure afcvIncognitoRef is the call right before aniqCheckRef!
        val aniqIdx = aInsns.indexOfFirst { it.methodRefOrNull() == aniqCheckRef }
        val afcvRefExact = (maxOf(0, aniqIdx - 4) until aniqIdx).firstNotNullOfOrNull { idx ->
            val ref = aInsns[idx].methodRefOrNull()
            if (aInsns[idx].opcode == Opcode.INVOKE_STATIC && ref != null && ref.parameterTypes.isEmpty() && ref.returnType == "Z") {
                ref
            } else {
                null
            }
        } ?: afcvIncognitoRef

        // Discover aabw.p() (start VOICE toolbar) and aabw.y() (is keyboard currently expanded / no widget active)
        val zyrClass = findClassByPredicate("AccessoryInputMode enum") { cls ->
            cls.containsString("RAMBLER") && cls.containsString("VOICE") && cls.containsString("STYLUS")
        }
        val zyrClinit = zyrClass.findMethod("<clinit>") { it.name == "<clinit>" }
        val zyrVoiceField = run {
            val ins = zyrClinit.implementation!!.instructions
            var f: String? = null
            for (i in ins.indices) {
                if (ins[i].stringLiteralOrNull() == "VOICE") {
                    for (j in i + 1 until minOf(ins.size, i + 8)) {
                        val ref = ins[j].fieldRefOrNull()
                        if (ins[j].opcode == Opcode.SPUT_OBJECT && ref?.definingClass == zyrClass.type) {
                            f = ref.toString()
                            break
                        }
                    }
                }
                if (f != null) break
            }
            f ?: error("VOICE enum field not found")
        }
        val aabwClass = findClassByString("AccessoryInputModeNotification")
        val aabwStartVoice = aabwClass.findMethod("aabw.p()") { m ->
            val insns = m.implementation?.instructions ?: return@findMethod false
            m.returnType == "V" && m.parameterTypes.isEmpty() &&
                insns.any { it.fieldRefOrNull()?.toString() == zyrVoiceField } &&
                insns.any {
                    it.opcode == Opcode.INVOKE_STATIC &&
                        it.methodRefOrNull()?.let { ref ->
                            ref.definingClass == aabwClass.type &&
                                ref.parameterTypes.map { p -> p.toString() } == listOf(zyrClass.type, "Z") &&
                                ref.returnType == "V"
                        } == true
                }
        }
        // aabw.y(): static ()Z that delegates to z(zyr) where z(zyr) checks zyr == null || zyr == VK_OVER_STYLUS
        val aabwIsExpanded = findAabwIsExpandedMethod(aabwClass, zyrClass.type)
        // aabw.B(): static ()Z, true when the current accessory mode is already VOICE
        // (retained across keyboard hide/reopen, so a reopen must schedule the hot mic
        // without re-starting the mode).
        val aabwIsVoice = findAabwIsMethod(aabwClass, zyrVoiceField)

        // Discover adbd.ah()Ladca; on zyd's superclass chain: the keyboard-context dispatcher
        // the hot-mic launch event is sent through (same route a real mic tap takes).
        val ahRef = findAdcaGetterRef(zydClass)

        // In zyd.n(p1=aeuk, p2=editorInfo, p3=isAppInput, ...):
        // Right after `invoke-direct {v1, v2, v3}, Lzyd;->A(...)V`:
        // v0 and v5 are dead scratch registers (v5 is immediately overwritten by `iget-boolean v5, v1, Lzyd;->k:Z`).
        // p3 (`isAppInput`) is register (editorInfoReg + 1).
        val isAppInputReg = editorInfoReg + 1
        val afterAInst = startInsns[callAIdx + 1]
        startInputMethod.addInstructionsWithLabels(
            callAIdx + 1,
            """
            invoke-static {v$editorInfoReg, v$isAppInputReg}, ${Constants.RUNTIME_CLASS}->shouldAutoCollapseForField(Landroid/view/inputmethod/EditorInfo;Z)Z
            move-result v0
            invoke-static {v0, v$isAppInputReg}, ${Constants.RUNTIME_CLASS}->hotMicEligible(ZZ)Z
            move-result v0
            if-eqz v0, :vf_skip_autocollapse
            invoke-interface {v$aeukReg}, $aeukSupportsVoiceRef
            move-result v0
            if-eqz v0, :vf_skip_autocollapse
            invoke-interface {v$aeukReg}, $aeukGetContextRef
            move-result-object v0
            invoke-static {}, $afcvRefExact
            move-result v5
            invoke-static {v0, v$editorInfoReg, v5}, $aniqCheckRef
            move-result v0
            if-eqz v0, :vf_skip_autocollapse
            invoke-static {}, $aabwIsExpanded
            move-result v0
            if-eqz v0, :vf_check_voice
            invoke-static {}, ${aabwClass.type}->${aabwStartVoice.name}()V
            goto :vf_schedule_hotmic
            :vf_check_voice
            invoke-static {}, $aabwIsVoice
            move-result v0
            if-eqz v0, :vf_skip_autocollapse
            :vf_schedule_hotmic
            invoke-virtual {p0}, $ahRef
            move-result-object v0
            invoke-static {v0}, ${Constants.RUNTIME_CLASS}->scheduleHotMic(Ljava/lang/Object;)V
            """.trimIndent(),
            ExternalLabel("vf_skip_autocollapse", afterAInst),
        )
    }
}

context(context: BytecodePatchContext)
private fun findAdcaGetterRef(startClass: MutableClass): String = with(context) {
    // adbd.ah()Ladca; is the only no-arg Ladca-returning method on the superclass chain.
    var supType = startClass.superclass
        ?: error("${startClass.type} has no superclass for adca getter search")
    val visited = mutableSetOf<String>()
    while (visited.add(supType)) {
        val supClass = mutableClassDefByOrNull(supType) ?: break
        val getter = supClass.methods.firstOrNull { m ->
            m.returnType == "Ladca;" && m.parameterTypes.isEmpty()
        }
        if (getter != null) {
            return "$supType->${getter.name}()Ladca;"
        }
        supType = supClass.superclass ?: break
    }
    error("adca getter (ah()Ladca;) not found on superclass chain of ${startClass.type}")
}

private fun findAabwIsExpandedMethod(
    aabwClass: app.morphe.patcher.util.proxy.mutableTypes.MutableClass,
    zyrType: String,
): String {
    // Find static z(Lzyr;)Z (returns true if zyr == null || zyr == VK_OVER_STYLUS)
    val helperZ = aabwClass.methods.firstOrNull { m ->
        m.returnType == "Z" &&
            m.parameterTypes.map { it.toString() } == listOf(zyrType) &&
            m.implementation?.instructions?.size?.let { it in 3..12 } == true
    } ?: error("aabw.z(zyr) not found in ${aabwClass.type}")
    val helperZRef = "${aabwClass.type}->${helperZ.name}($zyrType)Z"

    val yMethod = aabwClass.methods.firstOrNull { m ->
        m.returnType == "Z" &&
            m.parameterTypes.isEmpty() &&
            m.implementation?.instructions?.any { it.methodRefOrNull()?.toString() == helperZRef } == true
    } ?: error("aabw.y() not found in ${aabwClass.type}")
    return "${aabwClass.type}->${yMethod.name}()Z"
}
