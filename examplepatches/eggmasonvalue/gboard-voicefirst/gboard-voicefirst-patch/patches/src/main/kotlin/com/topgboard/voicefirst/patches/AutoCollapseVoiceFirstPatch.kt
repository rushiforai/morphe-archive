package com.topgboard.voicefirst.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

private const val VF_HOT_MIC_ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val HOT_MIC_PREF_KEY = "vf_hot_mic"
private const val LAUNCH_JETSON_IME_KEYCODE = -10217
private const val STOP_JETSON_KEYCODE = -10042

internal val hotMicResourcesPatch = resourcePatch(
    description = "Inject the Hot Mic switch into the Rambler voice typing settings.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    execute {
        addHotMicStrings()
        addHotMicSwitch("res/xml/setting_rambler_voice_typing.xml", rambler = true)
        addHotMicSwitch("res/xml/setting_jetson_voice.xml", rambler = false)
    }
}

val autoCollapseVoiceFirstPatch = bytecodePatch(
    name = "Auto-Collapse to Voice-First Pill",
    description = "Automatically opens Gboard into the collapsed voice-first toolbar whenever a normal text field opens and starts Rambler dictation immediately (hot mic, no tap on the mic needed) unless media playback or a call is active, skipping passwords, PINs, numbers, emails, and URIs. Adds a Hot Mic toggle in Rambler voice typing settings and the overflow menu.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(hotMicResourcesPatch, voiceFirstExtensionCarrierPatch, ramblerInVoiceToolbarPatch)

    execute {
        // 1. Discover AccessoryInputModeManager
        val modeMgrClass = findClassByPredicate("AccessoryInputModeManager") { cls ->
            cls.containsString("com/google/android/libraries/inputmethod/accessory/AccessoryInputModeManager") &&
                cls.methods.any { m ->
                    m.returnType == "Z" &&
                        m.parameterTypes.size == 5 &&
                        m.parameterTypes[1].toString() == "Landroid/view/inputmethod/EditorInfo;" &&
                        m.parameterTypes[2].toString() == "Z" &&
                        m.parameterTypes[3].toString() == "Ljava/util/Map;"
                }
        }

        val startInputMethod = modeMgrClass.findMethod("AccessoryInputModeManager.onStartInputView") { m ->
            m.returnType == "Z" &&
                m.parameterTypes.size == 5 &&
                m.parameterTypes[1].toString() == "Landroid/view/inputmethod/EditorInfo;" &&
                m.parameterTypes[2].toString() == "Z" &&
                m.parameterTypes[3].toString() == "Ljava/util/Map;"
        }
        val delegateInterfaceType = startInputMethod.parameterTypes[0].toString()

        val startInsns = startInputMethod.implementation!!.instructions
        val callAIdx = startInsns.indexOfFirst {
            it.opcode == Opcode.INVOKE_DIRECT &&
                it.methodRefOrNull()?.let { ref ->
                    ref.definingClass == modeMgrClass.type &&
                        ref.parameterTypes.map { p -> p.toString() } == listOf(delegateInterfaceType, "Landroid/view/inputmethod/EditorInfo;") &&
                        ref.returnType == "V"
                } == true
        }
        check(callAIdx >= 0) { "Call to A(delegate, EditorInfo) not found in ${modeMgrClass.type}->${startInputMethod.name}" }
        val callAInvoke = startInsns[callAIdx] as FiveRegisterInstruction
        val delegateReg = callAInvoke.registerD
        val editorInfoReg = callAInvoke.registerE
        val isAppInputReg = editorInfoReg + 1

        // 2. Discover voice-availability checks inside A(delegate, EditorInfo)
        val methodARef = startInsns[callAIdx].methodRefOrNull()!!
        val methodA = modeMgrClass.findMethod("AccessoryInputModeManager.A") { m ->
            m.name == methodARef.name && m.parameterTypes.size == 2
        }
        val aInsns = methodA.implementation!!.instructions
        val delegateSupportsVoiceRef = aInsns.firstOrNull {
            it.opcode == Opcode.INVOKE_INTERFACE &&
                it.methodRefOrNull()?.let { ref ->
                    ref.definingClass == delegateInterfaceType && ref.parameterTypes.isEmpty() && ref.returnType == "Z"
                } == true
        }?.methodRefOrNull() ?: error("supportsVoice() not found in ${modeMgrClass.type}->${methodA.name}")

        val delegateGetContextRef = aInsns.firstOrNull {
            it.opcode == Opcode.INVOKE_INTERFACE &&
                it.methodRefOrNull()?.let { ref ->
                    ref.definingClass == delegateInterfaceType && ref.parameterTypes.isEmpty() && ref.returnType == "Landroid/content/Context;"
                } == true
        }?.methodRefOrNull() ?: error("getContext() not found in ${modeMgrClass.type}->${methodA.name}")

        val canUseVoiceRef = aInsns.firstOrNull {
            it.opcode == Opcode.INVOKE_STATIC &&
                it.methodRefOrNull()?.let { ref ->
                    ref.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;", "Landroid/view/inputmethod/EditorInfo;", "Z") &&
                        ref.returnType == "Z"
                } == true
        }?.methodRefOrNull() ?: error("canUseVoice(Context, EditorInfo, Z) not found in ${modeMgrClass.type}->${methodA.name}")

        val canUseIdx = aInsns.indexOfFirst { it.methodRefOrNull() == canUseVoiceRef }
        val isIncognitoRef = (maxOf(0, canUseIdx - 4) until canUseIdx).firstNotNullOfOrNull { idx ->
            val ref = aInsns[idx].methodRefOrNull()
            if (aInsns[idx].opcode == Opcode.INVOKE_STATIC && ref != null && ref.parameterTypes.isEmpty() && ref.returnType == "Z") {
                ref
            } else {
                null
            }
        } ?: error("isIncognito() not found before $canUseVoiceRef in ${modeMgrClass.type}->${methodA.name}")

        // 3. Discover AccessoryInputMode enum + AccessoryInputModeNotification methods
        val modeEnumClass = findClassByPredicate("AccessoryInputMode enum") { cls ->
            cls.containsString("RAMBLER") && cls.containsString("VOICE") && cls.containsString("STYLUS")
        }
        val modeEnumClinit = modeEnumClass.findMethod("<clinit>") { it.name == "<clinit>" }
        val voiceEnumField = run {
            val ins = modeEnumClinit.implementation!!.instructions
            var f: String? = null
            for (i in ins.indices) {
                if (ins[i].stringLiteralOrNull() == "VOICE") {
                    for (j in i + 1 until minOf(ins.size, i + 8)) {
                        val ref = ins[j].fieldRefOrNull()
                        if (ins[j].opcode == Opcode.SPUT_OBJECT && ref?.definingClass == modeEnumClass.type) {
                            f = ref.toString()
                            break
                        }
                    }
                }
                if (f != null) break
            }
            f ?: error("VOICE enum field not found")
        }
        val notifClass = findClassByString("AccessoryInputModeNotification")
        val startVoiceMethod = notifClass.findMethod("AccessoryInputModeNotification.startVoice()") { m ->
            val insns = m.implementation?.instructions ?: return@findMethod false
            m.returnType == "V" && m.parameterTypes.isEmpty() &&
                insns.any { it.fieldRefOrNull()?.toString() == voiceEnumField } &&
                insns.any {
                    it.opcode == Opcode.INVOKE_STATIC &&
                        it.methodRefOrNull()?.let { ref ->
                            ref.definingClass == notifClass.type &&
                                ref.parameterTypes.map { p -> p.toString() } == listOf(modeEnumClass.type, "Z") &&
                                ref.returnType == "V"
                        } == true
                }
        }
        val isExpandedRef = findIsExpandedMethod(notifClass, modeEnumClass.type)
        val isVoiceActiveRef = findAabwIsMethod(notifClass, voiceEnumField)

        // 4. Dynamically discover hot-mic launch types from VoiceImeUtils + RamblerUndoStateMachine
        val hotMicTypes = discoverHotMicTypes()
        val dispatcherGetterRef = findDispatcherGetterRef(modeMgrClass, hotMicTypes.dispatcherType)

        // 5. Rewrite VoiceFirstRuntime hot-mic host bridges with zero hardcoded R8 names
        rewriteHotMicRuntimeBridges(isVoiceActiveRef, hotMicTypes)

        // 6. Verify scratch register liveness in AccessoryInputModeManager.onStartInputView
        checkRegisterDeadFrom(
            startInsns,
            callAIdx + 1,
            0,
            "${modeMgrClass.type}->${startInputMethod.name} auto-collapse scratch v0",
        )
        checkRegisterDeadFrom(
            startInsns,
            callAIdx + 1,
            5,
            "${modeMgrClass.type}->${startInputMethod.name} auto-collapse scratch v5",
        )

        val afterAInst = startInsns[callAIdx + 1]
        startInputMethod.addInstructionsWithLabels(
            callAIdx + 1,
            """
            invoke-static {v$editorInfoReg, v$isAppInputReg}, ${Constants.RUNTIME_CLASS}->shouldAutoCollapseForField(Landroid/view/inputmethod/EditorInfo;Z)Z
            move-result v0
            invoke-static {v0, v$isAppInputReg}, ${Constants.RUNTIME_CLASS}->hotMicEligible(ZZ)Z
            move-result v0
            if-eqz v0, :vf_skip_autocollapse
            invoke-interface {v$delegateReg}, $delegateSupportsVoiceRef
            move-result v0
            if-eqz v0, :vf_skip_autocollapse
            invoke-interface {v$delegateReg}, $delegateGetContextRef
            move-result-object v0
            invoke-static {}, $isIncognitoRef
            move-result v5
            invoke-static {v0, v$editorInfoReg, v5}, $canUseVoiceRef
            move-result v0
            if-eqz v0, :vf_skip_autocollapse
            invoke-static {}, $isExpandedRef
            move-result v0
            if-eqz v0, :vf_check_voice
            invoke-static {}, ${notifClass.type}->${startVoiceMethod.name}()V
            goto :vf_schedule_hotmic
            :vf_check_voice
            invoke-static {}, $isVoiceActiveRef
            move-result v0
            if-eqz v0, :vf_skip_autocollapse
            :vf_schedule_hotmic
            invoke-virtual {p0}, $dispatcherGetterRef
            move-result-object v0
            invoke-static {v0}, ${Constants.RUNTIME_CLASS}->scheduleHotMic(Ljava/lang/Object;)V
            """.trimIndent(),
            ExternalLabel("vf_skip_autocollapse", afterAInst),
        )

        // 7. Cancel pending hot-mic launches when AccessoryInputModeManager deactivates (onDeactivate)
        patchCancelHotMicOnDeactivate(modeMgrClass)

        // 8. Prevent hot-mic LAUNCH_JETSON_IME (-10217) from toggling OFF an already-listening session
        patchPreventHotMicToggleOff()
    }
}

private fun patchCancelHotMicOnDeactivate(modeMgrClass: MutableClass) {
    val superType = modeMgrClass.superclass
        ?: error("${modeMgrClass.type} has no superclass for onDeactivate discovery")

    val removeCallbacksHelperNames = modeMgrClass.methods.filter { m ->
        m.returnType == "V" && m.parameterTypes.isEmpty() &&
            m.implementation?.instructions?.any {
                it.methodRefOrNull()?.toString() == "Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V"
            } == true
    }.map { it.name }.toSet()
    check(removeCallbacksHelperNames.isNotEmpty()) {
        "No removeCallbacks helper method found on ${modeMgrClass.type}"
    }

    val candidates = modeMgrClass.methods.filter { m ->
        val insns = m.implementation?.instructions ?: return@filter false
        m.returnType == "V" && m.parameterTypes.isEmpty() &&
            insns.any {
                it.opcode == Opcode.INVOKE_SUPER &&
                    it.methodRefOrNull()?.let { ref ->
                        ref.definingClass == superType &&
                            ref.name == m.name &&
                            ref.parameterTypes.isEmpty() &&
                            ref.returnType == "V"
                    } == true
            } &&
            insns.any {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    it.methodRefOrNull()?.let { ref ->
                        ref.definingClass == modeMgrClass.type &&
                            ref.name in removeCallbacksHelperNames &&
                            ref.parameterTypes.isEmpty() &&
                            ref.returnType == "V"
                    } == true
            }
    }
    check(candidates.size == 1) {
        "Expected single onDeactivate()V on ${modeMgrClass.type}, found: ${candidates.map { it.name }}"
    }
    candidates.single().addInstructions(
        0,
        "invoke-static {}, ${Constants.RUNTIME_CLASS}->cancelHotMic()V",
    )
}

context(context: BytecodePatchContext)
private fun patchPreventHotMicToggleOff() = with(context) {
    val extClass = findClassByPredicate("AgenticDictationExtension") { cls ->
        cls.containsString("com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationExtension") &&
            cls.methods.any { m ->
                m.returnType == "V" &&
                    m.parameterTypes.size == 1 &&
                    m.implementation?.instructions?.any {
                        (it as? NarrowLiteralInstruction)?.narrowLiteral == STOP_JETSON_KEYCODE
                    } == true
            }
    }
    val stopMethods = extClass.methods.filter { m ->
        m.returnType == "V" &&
            m.parameterTypes.size == 1 &&
            m.implementation?.instructions?.any {
                (it as? NarrowLiteralInstruction)?.narrowLiteral == STOP_JETSON_KEYCODE
            } == true
    }
    check(stopMethods.size == 1) {
        "Expected single toggle/stop method using $STOP_JETSON_KEYCODE on ${extClass.type}, found: ${stopMethods.map { it.name }}"
    }
    val stopMethod = stopMethods.single()
    val paramType = stopMethod.parameterTypes[0].toString()
    val insns = stopMethod.implementation!!.instructions

    val stopConstIdx = insns.indexOfFirst {
        (it as? NarrowLiteralInstruction)?.narrowLiteral == STOP_JETSON_KEYCODE
    }
    val ifEqzIdx = (stopConstIdx - 1 downTo maxOf(0, stopConstIdx - 12)).firstOrNull { idx ->
        insns[idx].opcode == Opcode.IF_EQZ &&
            idx >= 2 &&
            insns[idx - 1].opcode == Opcode.MOVE_RESULT &&
            insns[idx - 2].opcode == Opcode.INVOKE_VIRTUAL &&
            insns[idx - 2].methodRefOrNull()?.let { ref ->
                ref.definingClass == paramType &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType == "Z"
            } == true
    } ?: error("Active-session isListening()Z branch before $STOP_JETSON_KEYCODE not found in ${extClass.type}->${stopMethod.name}")

    val activeReg = (insns[ifEqzIdx] as OneRegisterInstruction).registerA
    check(activeReg in 0..15) {
        "${extClass.type}->${stopMethod.name} active-session reg v$activeReg is not a low register"
    }
    val stopBranchStartIdx = ifEqzIdx + 1
    checkRegisterDeadFrom(
        insns,
        stopBranchStartIdx,
        activeReg,
        "${extClass.type}->${stopMethod.name} hot-mic toggle-off guard scratch v$activeReg",
    )

    val targetStockStop = insns[stopBranchStartIdx]
    stopMethod.addInstructionsWithLabels(
        stopBranchStartIdx,
        """
        invoke-static {}, ${Constants.RUNTIME_CLASS}->isHotMicDispatchInFlight()Z
        move-result v$activeReg
        if-eqz v$activeReg, :vf_stock_stop
        return-void
        """.trimIndent(),
        ExternalLabel("vf_stock_stop", targetStockStop),
    )
}

private data class HotMicDispatchTypes(
    val keyDataType: String,
    val keyDataCtorRef: String,
    val eventType: String,
    val eventFactoryRef: String,
    val eventSourceFieldRef: String,
    val sentinelFieldRef: String,
    val dispatcherType: String,
    val dispatcherSendRef: String,
)

/**
 * Discovers KeyData (agmh), Event (adat), Event.d(KeyData), Event.l, VoiceImeUtils.e,
 * Dispatcher (adcf), and Dispatcher.T(Event) directly from VoiceImeUtils.<clinit> and
 * RamblerUndoStateMachine chip dispatch ("latestUndoRange is null, cannot prepare chip.").
 */
context(context: BytecodePatchContext)
private fun discoverHotMicTypes(): HotMicDispatchTypes = with(context) {
    val voiceImeUtilsClass = findClassByString("com/google/android/apps/inputmethod/libs/voiceime/VoiceImeUtils")
    val clinit = voiceImeUtilsClass.findMethod("VoiceImeUtils.<clinit>") { it.name == "<clinit>" }
    val clinitInsns = clinit.implementation!!.instructions

    val launchConstIdx = clinitInsns.indexOfFirst {
        (it as? NarrowLiteralInstruction)?.narrowLiteral == LAUNCH_JETSON_IME_KEYCODE
    }
    check(launchConstIdx >= 0) { "LAUNCH_JETSON_IME (-10217) const not found in ${voiceImeUtilsClass.type}.<clinit>" }

    val keyDataNewIdx = (launchConstIdx - 1 downTo maxOf(0, launchConstIdx - 4)).firstOrNull {
        clinitInsns[it].opcode == Opcode.NEW_INSTANCE
    } ?: error("KeyData NEW_INSTANCE not found before LAUNCH_JETSON_IME in ${voiceImeUtilsClass.type}.<clinit>")
    val keyDataType = ((clinitInsns[keyDataNewIdx] as ReferenceInstruction).reference as TypeReference).type

    val keyDataCtorRef = (launchConstIdx + 1 until minOf(clinitInsns.size, launchConstIdx + 10))
        .firstNotNullOfOrNull { idx ->
            val ref = clinitInsns[idx].methodRefOrNull()
            if (clinitInsns[idx].opcode == Opcode.INVOKE_DIRECT &&
                ref != null &&
                ref.definingClass == keyDataType &&
                ref.name == "<init>" &&
                ref.parameterTypes.size == 4
            ) {
                ref.toString()
            } else {
                null
            }
        } ?: error("KeyData 4-arg <init> not found in ${voiceImeUtilsClass.type}.<clinit>")

    val sentinelFields = clinitInsns.mapNotNull { it.fieldRefOrNull() }.filter {
        it.definingClass == voiceImeUtilsClass.type && it.type == "Ljava/lang/Object;"
    }.distinct()
    check(sentinelFields.size == 1) {
        "Expected single Object sentinel field on ${voiceImeUtilsClass.type}, found: $sentinelFields"
    }
    val sentinelFieldRef = sentinelFields.single().toString()

    // From Rambler undo chip dispatch ("latestUndoRange is null, cannot prepare chip."):
    // find Event.d(KeyData)Event and Dispatcher.T(Event)V.
    val chipConsumerClass = findClassByString("latestUndoRange is null, cannot prepare chip.")
    val acceptMethod = chipConsumerClass.findMethod("undo chip consumer accept") {
        it.containsString("latestUndoRange is null, cannot prepare chip.")
    }
    val acceptInsns = acceptMethod.implementation!!.instructions

    val eventFactoryRef = acceptInsns.firstNotNullOfOrNull { insn ->
        val ref = insn.methodRefOrNull()
        if (insn.opcode == Opcode.INVOKE_STATIC &&
            ref != null &&
            ref.parameterTypes.map { p -> p.toString() } == listOf(keyDataType) &&
            ref.returnType != "V"
        ) {
            ref
        } else {
            null
        }
    } ?: error("Event factory (KeyData)->Event not found in ${chipConsumerClass.type}->${acceptMethod.name}")
    val eventType = eventFactoryRef.returnType

    val dispatcherSendRef = acceptInsns.firstNotNullOfOrNull { insn ->
        val ref = insn.methodRefOrNull()
        if (insn.opcode == Opcode.INVOKE_INTERFACE &&
            ref != null &&
            ref.parameterTypes.map { p -> p.toString() } == listOf(eventType) &&
            ref.returnType == "V"
        ) {
            ref
        } else {
            null
        }
    } ?: error("Dispatcher send (Event)->V not found in ${chipConsumerClass.type}->${acceptMethod.name}")
    val dispatcherType = dispatcherSendRef.definingClass

    val eventClass = mutableClassDefBy(eventType)
    val objectFields = eventClass.instanceFields.filter { it.type == "Ljava/lang/Object;" }
    check(objectFields.size == 1) {
        "Expected single Object source field on $eventType, found: ${objectFields.map { it.name }}"
    }
    val eventSourceFieldRef = "$eventType->${objectFields.single().name}:Ljava/lang/Object;"

    return HotMicDispatchTypes(
        keyDataType = keyDataType,
        keyDataCtorRef = keyDataCtorRef,
        eventType = eventType,
        eventFactoryRef = eventFactoryRef.toString(),
        eventSourceFieldRef = eventSourceFieldRef,
        sentinelFieldRef = sentinelFieldRef,
        dispatcherType = dispatcherType,
        dispatcherSendRef = dispatcherSendRef.toString(),
    )
}

context(context: BytecodePatchContext)
private fun rewriteHotMicRuntimeBridges(
    isVoiceActiveRef: String,
    types: HotMicDispatchTypes,
) = with(context) {
    val runtimeClass = mutableClassDefBy(Constants.RUNTIME_CLASS)

    val isActiveBridge = runtimeClass.findMethod("isVoiceToolbarActiveHost") {
        it.name == "isVoiceToolbarActiveHost" && it.parameterTypes.isEmpty()
    }
    replaceMethodBody(
        runtimeClass,
        isActiveBridge,
        registerCount = 1,
        smali = """
            invoke-static {}, $isVoiceActiveRef
            move-result v0
            return v0
        """.trimIndent(),
    )

    val dispatchBridge = runtimeClass.findMethod("dispatchLaunchJetsonHost") {
        it.name == "dispatchLaunchJetsonHost" && it.parameterTypes.size == 1
    }
    replaceMethodBody(
        runtimeClass,
        dispatchBridge,
        registerCount = 6,
        smali = """
            check-cast p0, ${types.dispatcherType}
            new-instance v0, ${types.keyDataType}
            const/16 v1, $LAUNCH_JETSON_IME_KEYCODE
            const/4 v2, 0x0
            const/4 v3, 0x0
            const v4, 0x7fffffff
            invoke-direct {v0, v1, v2, v3, v4}, ${types.keyDataCtorRef}
            invoke-static {v0}, ${types.eventFactoryRef}
            move-result-object v0
            sget-object v1, ${types.sentinelFieldRef}
            iput-object v1, v0, ${types.eventSourceFieldRef}
            invoke-interface {p0, v0}, ${types.dispatcherSendRef}
            return-void
        """.trimIndent(),
    )
}

context(context: BytecodePatchContext)
private fun findDispatcherGetterRef(startClass: MutableClass, dispatcherType: String): String = with(context) {
    var supType = startClass.superclass
        ?: error("${startClass.type} has no superclass for $dispatcherType getter search")
    val visited = mutableSetOf<String>()
    while (visited.add(supType)) {
        val supClass = mutableClassDefByOrNull(supType) ?: break
        val getter = supClass.methods.firstOrNull { m ->
            m.returnType == dispatcherType && m.parameterTypes.isEmpty()
        }
        if (getter != null) {
            return "$supType->${getter.name}()$dispatcherType"
        }
        supType = supClass.superclass ?: break
    }
    error("$dispatcherType getter not found on superclass chain of ${startClass.type}")
}

private fun findIsExpandedMethod(
    notifClass: MutableClass,
    modeEnumType: String,
): String {
    val helperZ = notifClass.methods.firstOrNull { m ->
        m.returnType == "Z" &&
            m.parameterTypes.map { it.toString() } == listOf(modeEnumType) &&
            m.implementation?.instructions?.size?.let { it in 3..12 } == true
    } ?: error("isExpanded helper not found in ${notifClass.type}")
    val helperZRef = "${notifClass.type}->${helperZ.name}($modeEnumType)Z"

    val yMethod = notifClass.methods.firstOrNull { m ->
        m.returnType == "Z" &&
            m.parameterTypes.isEmpty() &&
            m.implementation?.instructions?.any { it.methodRefOrNull()?.toString() == helperZRef } == true
    } ?: error("isExpanded() not found in ${notifClass.type}")
    return "${notifClass.type}->${yMethod.name}()Z"
}

context(context: ResourcePatchContext)
private fun addHotMicStrings() = with(context) {
    document("res/values/strings.xml").use { doc ->
        val resources = doc.documentElement
        val existing = mutableSetOf<String>()
        val strings = resources.getElementsByTagName("string")
        for (i in 0 until strings.length) {
            (strings.item(i) as? Element)?.getAttribute("name")?.let { existing.add(it) }
        }
        for ((name, value) in listOf(
            "vf_hot_mic_title" to "Hot mic",
            "vf_hot_mic_summary" to "Start listening when opening a text field (skips while media or a call is active)",
        )) {
            if (name !in existing) {
                val el = doc.createElement("string")
                el.setAttribute("name", name)
                el.textContent = value
                resources.appendChild(el)
            }
        }
    }
}

context(context: ResourcePatchContext)
private fun addHotMicSwitch(path: String, rambler: Boolean) = with(context) {
    val file = get(path, false)
    check(file.exists()) { "Settings XML not found: $path" }
    document(path).use { doc ->
        val screen = doc.documentElement
        val all = screen.getElementsByTagName("*")
        for (i in 0 until all.length) {
            val el = all.item(i) as? Element ?: continue
            val key = el.getAttributeNS(VF_HOT_MIC_ANDROID_NS, "key")
                .ifBlank { el.getAttribute("android:key") }
            if (key == HOT_MIC_PREF_KEY) return@use
        }
        val row = doc.createElement("SwitchPreferenceCompat")
        row.setAttributeNS(VF_HOT_MIC_ANDROID_NS, "android:key", HOT_MIC_PREF_KEY)
        row.setAttributeNS(VF_HOT_MIC_ANDROID_NS, "android:title", "@string/vf_hot_mic_title")
        row.setAttributeNS(VF_HOT_MIC_ANDROID_NS, "android:summary", "@string/vf_hot_mic_summary")
        row.setAttributeNS(VF_HOT_MIC_ANDROID_NS, "android:persistent", "true")
        row.setAttributeNS(VF_HOT_MIC_ANDROID_NS, "android:defaultValue", "true")

        if (rambler) {
            var anchorSwitch: Element? = null
            val categories = screen.getElementsByTagName("*")
            for (i in 0 until categories.length) {
                val el = categories.item(i) as? Element ?: continue
                if (!el.tagName.endsWith("PreferenceCategory")) continue
                for (j in 0 until el.childNodes.length) {
                    val child = el.childNodes.item(j) as? Element ?: continue
                    if (child.tagName == "SwitchPreferenceCompat") {
                        anchorSwitch = child
                        break
                    }
                }
                if (anchorSwitch != null) break
            }
            val anchor = anchorSwitch
                ?: error("Stock SwitchPreferenceCompat not found in $path")
            val parent = anchor.parentNode
                ?: error("Stock SwitchPreferenceCompat has no parent in $path")
            parent.insertBefore(row, anchor.nextSibling)
        } else {
            var category: Element? = null
            for (j in 0 until screen.childNodes.length) {
                val child = screen.childNodes.item(j) as? Element ?: continue
                if (child.tagName.endsWith("PreferenceCategory")) {
                    category = child
                    break
                }
            }
            val cat = category ?: error("PreferenceCategory not found in $path")
            screen.insertBefore(row, cat)
        }
    }
}
