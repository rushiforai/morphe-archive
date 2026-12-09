package com.topgboard.voicefirst.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

val ramblerInVoiceToolbarPatch = bytecodePatch(
    name = "Rambler in Standard Voice Toolbar",
    description = "Routes Rambler into Gboard's rich Standard Voice Toolbar (with drag handle, keyboard toggle, contextual suggestions, backspace, and horizontal Action key) and restores the minimize button on the full-keyboard Rambler bar.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(voiceFirstExtensionCarrierPatch, voiceFirstFlagsPatch)

    execute {
        // 1. Discover AccessoryInputMode (zyr) enum and AccessoryInputModeNotification (aabw)
        val zyrClass = findClassByPredicate("AccessoryInputMode enum") { cls ->
            cls.containsString("RAMBLER") && cls.containsString("VOICE") && cls.containsString("STYLUS")
        }
        val zyrStaticInit = zyrClass.findMethod("zyr.<clinit>") { it.name == "<clinit>" }
        val zyrVoiceField = findEnumFieldByName(zyrStaticInit, zyrClass.type, "VOICE")
        val zyrRamblerField = findEnumFieldByName(zyrStaticInit, zyrClass.type, "RAMBLER")

        val aabwClass = findClassByString("AccessoryInputModeNotification")
        val aabwStartRambler = findAabwStartMethod(aabwClass, zyrClass.type, zyrRamblerField)
        val aabwStartVoice = findAabwStartMethod(aabwClass, zyrClass.type, zyrVoiceField)
        val aabwIsRambler = findAabwIsMethod(aabwClass, zyrRamblerField)
        val aabwIsVoice = findAabwIsMethod(aabwClass, zyrVoiceField)

        // 2. Discover DefaultRamblerUiManager (kxc) & its mode listener (kwz)
        val kxcClass = findClassByPredicate("DefaultRamblerUiManager (kxc)") { cls ->
            cls.containsString("com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultRamblerUiManager") &&
                cls.methods.any { m ->
                    m.returnType == "V" && m.parameterTypes.isEmpty() &&
                        m.implementation?.instructions?.any { it.methodRefOrNull()?.toString() == aabwStartRambler } == true
                }
        }
        val kxcStartMethod = kxcClass.findMethod("DefaultRamblerUiManager.start") { m ->
            m.returnType == "V" && m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.any { it.methodRefOrNull()?.toString() == aabwStartRambler } == true
        }
        // Redirect aabw.u() -> aabw.B() and aabw.m() -> aabw.p() inside kxc.c()
        replaceMethodCalls(kxcStartMethod, aabwIsRambler, aabwIsVoice)
        replaceMethodCalls(kxcStartMethod, aabwStartRambler, aabwStartVoice)

        // Find DefaultRamblerUiManager's aabv mode listener class (kwz)
        val kwzType = kxcClass.methods
            .flatMap { it.implementation?.instructions.orEmpty() }
            .filter { it.opcode == Opcode.NEW_INSTANCE }
            .mapNotNull { ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? TypeReference)?.type }
            .firstOrNull { type ->
                val cls = mutableClassDefByOrNull(type) ?: return@firstOrNull false
                cls.methods.any { m ->
                    m.parameterTypes.map { it.toString() } == listOf(zyrClass.type, zyrClass.type) &&
                        m.implementation?.instructions?.any { it.fieldRefOrNull()?.toString() == zyrRamblerField } == true
                }
            } ?: error("DefaultRamblerUiManager mode listener (kwz) not found")
        val kwzClass = mutableClassDefBy(kwzType)
        val kwzOnChange = kwzClass.findMethod("kwz.onModeChanged") { m ->
            m.parameterTypes.map { it.toString() } == listOf(zyrClass.type, zyrClass.type)
        }
        replaceFieldReads(kwzOnChange, zyrRamblerField, zyrVoiceField)

        // 3. Discover AccessoryInputModeManager (zyd) and redirect t() from aabw.m() -> aabw.p()
        val zydClass = findClassByPredicate("AccessoryInputModeManager (zyd)") { cls ->
            cls.containsString("com/google/android/libraries/inputmethod/accessory/AccessoryInputModeManager") &&
                cls.methods.any { m ->
                    m.returnType == "V" && m.parameterTypes.isEmpty() && m.containsString("android.permission.RECORD_AUDIO")
                }
        }
        val zydVoiceMethod = zydClass.findMethod("AccessoryInputModeManager.enterVoiceWidget") { m ->
            m.returnType == "V" && m.parameterTypes.isEmpty() &&
                m.containsString("android.permission.RECORD_AUDIO")
        }
        replaceMethodCalls(zydVoiceMethod, aabwStartRambler, aabwStartVoice)

        // 4. Discover RamblerUiVkController (kyu), its shared base (kvv), and RamblerWidgetController (kyf)
        val kyuClass = findClassByPredicate("RamblerUiVkController (kyu)") { cls ->
            cls.containsString("com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/RamblerUiVkController") &&
                cls.methods.any { m ->
                    m.returnType == "V" &&
                        m.parameterTypes.map { it.toString() } == listOf("Landroid/view/ViewGroup;", "Z")
                }
        }
        val kvvType = kyuClass.superclass ?: error("RamblerUiVkController has no superclass")
        val kvvClass = mutableClassDefBy(kvvType)
        val kyfClass = findClassByPredicate("RamblerWidgetController (kyf)") { cls ->
            cls.superclass == kvvType &&
                cls.type != kyuClass.type &&
                !cls.containsString("com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/RamblerUiAlToolbarController") &&
                !cls.containsString("rambler_al_in_situ_edu_tooltip") &&
                cls.containsString("widget_modes")
        }

        // 4a. kyf.G(String, int, boolean): tag widget_modes with VOICE (zyr.c) instead of RAMBLER (zyr.d)
        val kyfBuildKey = kyfClass.findMethod("kyf.G(String, int, boolean)") { m ->
            m.containsString("widget_modes")
        }
        replaceFieldReads(kyfBuildKey, zyrRamblerField, zyrVoiceField)

        // 4b. kyf.C(ViewGroup): fallback to Voice Toolbar's ConstraintLayout via VoiceFirstRuntime.findWidgetContainer
        val kyfFindContainer = kyfClass.findMethod("kyf.C(ViewGroup)View") { m ->
            m.returnType == "Landroid/view/View;" &&
                m.parameterTypes.map { it.toString() } == listOf("Landroid/view/ViewGroup;")
        }
        patchKyfFindContainer(kyfFindContainer)

        // 4c. kyf.I() and kyf.d(): keep X cancel key while listening & leave drag handle alone when idle
        val kyuCloseKey = kyuClass.findMethod("kyu.I()SoftKey") { m ->
            m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.NEW_INSTANCE &&
                        mutableClassDefByOrNull(
                            ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? TypeReference)?.type ?: ""
                        )?.methods?.any { rm ->
                            rm.name == "run" && rm.implementation?.instructions?.any { ri ->
                                ri.methodRefOrNull()?.toString() == aabwStartRambler
                            } == true
                        } == true
                } == true
        }
        val aadsType = kyuCloseKey.returnType

        // Redirect kyq.run() (the minimize runnable from kyu.I()) from aabw.m() -> aabw.p()
        val kyqType = kyuCloseKey.implementation!!.instructions
            .filter { it.opcode == Opcode.NEW_INSTANCE }
            .mapNotNull { ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? TypeReference)?.type }
            .first()
        val kyqRun = mutableClassDefBy(kyqType).findMethod("kyq.run") { it.name == "run" }
        replaceMethodCalls(kyqRun, aabwStartRambler, aabwStartVoice)

        val kyfCloseKey = kyfClass.findMethod("kyf.I()SoftKey") { m ->
            m.parameterTypes.isEmpty() && m.returnType == aadsType
        }
        disableAaslCheckInMethod(kyfCloseKey)

        val kyfOnIdle = kyfClass.findMethod("kyf.d()V") { m ->
            m.returnType == "V" && m.parameterTypes.isEmpty() && m.containsString("layout")
        }
        disableAaslCheckInMethod(kyfOnIdle)

        // 4d. Allow Undo / "Full transcript" / Clipboard proactive chips to preempt Rambler's
        // widget status view instead of being rejected by PREEMPTIVE_NON_INTERRUPTIBLE.
        // PREEMPTIVE_WITH_SUPPRESSION still suppresses softkey_holder_fixed_candidates while listening.
        val afvsClass = findClassByPredicate("ViewPriority enum (afvs)") { cls ->
            cls.containsString("PREEMPTIVE_NON_INTERRUPTIBLE") && cls.containsString("PREEMPTIVE_WITH_SUPPRESSION")
        }
        val afvsClinit = afvsClass.findMethod("afvs.<clinit>") { it.name == "<clinit>" }
        val nonInterruptibleField = findEnumFieldByName(afvsClinit, afvsClass.type, "PREEMPTIVE_NON_INTERRUPTIBLE")
        val withSuppressionField = findEnumFieldByName(afvsClinit, afvsClass.type, "PREEMPTIVE_WITH_SUPPRESSION")
        var kyfPriorityReplacements = 0
        for (m in kyfClass.methods) {
            val insns = m.implementation?.instructions ?: continue
            for (i in insns.indices) {
                if (insns[i].opcode == Opcode.SGET_OBJECT && insns[i].fieldRefOrNull()?.toString() == nonInterruptibleField) {
                    val reg = (insns[i] as OneRegisterInstruction).registerA
                    m.replaceInstruction(i, "sget-object v$reg, $withSuppressionField")
                    kyfPriorityReplacements++
                }
            }
        }
        check(kyfPriorityReplacements > 0) { "No PREEMPTIVE_NON_INTERRUPTIBLE reads found in ${kyfClass.type}" }

        // 4e. Suppress Standard Voice Toolbar's idle "Paused" status banner (vyc + vyb) so the
        // center strip stays clean for contextual chips (Undo, Full transcript, Clipboard, Spell-check).
        patchSuppressVoiceToolbarPausedBanner(zyrVoiceField, afvsClass.type)

        // 5. Enable dedicated Action/Enter/Search/Send button on horizontal phone Voice Toolbar
        val voiceFlagsClass = findClassByString("enable_action_key_on_voice_toolbar")
        val actionKeyFlagField = findStaticFieldForFlag(voiceFlagsClass, "enable_action_key_on_voice_toolbar")

        val abdrClass = findClassByPredicate("WidgetAccessPointsPanelHolderController (abdr)") { cls ->
            cls.containsString("com/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanelHolderController") &&
                cls.methods.any { m ->
                    m.returnType == "V" && m.parameterTypes.isEmpty() &&
                        m.implementation?.instructions?.any { it.fieldRefOrNull()?.toString() == actionKeyFlagField } == true
                }
        }
        val abdrUpdate = abdrClass.findMethod("abdr.u()V") { m ->
            m.returnType == "V" && m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.any { it.fieldRefOrNull()?.toString() == actionKeyFlagField } == true
        }
        bypassBooleanFieldBeforeFlagCheck(abdrUpdate, abdrClass.type, actionKeyFlagField)

        val abdaClass = findClassByPredicate("ActionKeyController (abda)") { cls ->
            cls.type != abdrClass.type &&
                cls.methods.any { m ->
                    m.returnType == "V" && m.parameterTypes.isEmpty() &&
                        m.implementation?.instructions?.any { it.fieldRefOrNull()?.toString() == actionKeyFlagField } == true &&
                        m.implementation?.instructions?.any { it.fieldRefOrNull()?.toString() == zyrVoiceField } == true
                }
        }
        val abdaUpdate = abdaClass.findMethod("abda.a()V") { m ->
            m.returnType == "V" && m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.any { it.fieldRefOrNull()?.toString() == actionKeyFlagField } == true
        }
        bypassBooleanFieldAfterFlagCheck(abdaUpdate, abdaClass.type, actionKeyFlagField)

        // 5b. Compact horizontal button widths/margins on portrait Voice Toolbar to widen center suggestions
        patchCompactHorizontalToolbar()

        // 6. Restore full-keyboard Rambler header minimize key next to X close key (PR #108 / 36f172c)
        patchFullKeyboardMinimizeKey(kvvClass, kyuClass, kyuCloseKey, aadsType)
    }
}

private fun findEnumFieldByName(clinit: MutableMethod, enumType: String, enumName: String): String {
    val insns = clinit.implementation!!.instructions
    for (i in insns.indices) {
        if (insns[i].stringLiteralOrNull() == enumName) {
            for (j in i + 1 until minOf(insns.size, i + 8)) {
                val ref = insns[j].fieldRefOrNull()
                if (insns[j].opcode == Opcode.SPUT_OBJECT && ref?.definingClass == enumType && ref.type == enumType) {
                    return ref.toString()
                }
            }
        }
    }
    error("Enum field for $enumName not found in $enumType")
}

private fun findStaticFieldForFlag(flagsClass: app.morphe.patcher.util.proxy.mutableTypes.MutableClass, flagName: String): String {
    val clinit = flagsClass.findMethod("<clinit>") { it.name == "<clinit>" }
    val insns = clinit.implementation!!.instructions
    for (i in insns.indices) {
        if (insns[i].stringLiteralOrNull() == flagName) {
            for (j in i + 1 until minOf(insns.size, i + 8)) {
                val ref = insns[j].fieldRefOrNull()
                if (insns[j].opcode == Opcode.SPUT_OBJECT && ref?.definingClass == flagsClass.type) {
                    return ref.toString()
                }
            }
        }
    }
    error("Static flag field for $flagName not found in ${flagsClass.type}")
}

private fun findAabwStartMethod(
    aabwClass: app.morphe.patcher.util.proxy.mutableTypes.MutableClass,
    zyrType: String,
    enumFieldRef: String,
): String {
    val m = aabwClass.methods.firstOrNull { method ->
        val insns = method.implementation?.instructions ?: return@firstOrNull false
        method.returnType == "V" &&
            method.parameterTypes.isEmpty() &&
            insns.any { it.fieldRefOrNull()?.toString() == enumFieldRef } &&
            insns.any {
                it.opcode == Opcode.INVOKE_STATIC &&
                    it.methodRefOrNull()?.let { ref ->
                        ref.definingClass == aabwClass.type &&
                            ref.parameterTypes.map { p -> p.toString() } == listOf(zyrType, "Z") &&
                            ref.returnType == "V"
                    } == true
            }
    } ?: error("No aabw start method referencing $enumFieldRef")
    return "${aabwClass.type}->${m.name}()V"
}

private fun findAabwIsMethod(
    aabwClass: app.morphe.patcher.util.proxy.mutableTypes.MutableClass,
    enumFieldRef: String,
): String {
    val m = aabwClass.methods.firstOrNull { method ->
        val insns = method.implementation?.instructions ?: return@firstOrNull false
        method.returnType == "Z" &&
            method.parameterTypes.isEmpty() &&
            insns.size in 2..35 &&
            insns.any { it.fieldRefOrNull()?.toString() == enumFieldRef } &&
            insns.none { it.fieldRefOrNull()?.definingClass == enumFieldRef.substringBefore("->") && it.fieldRefOrNull()?.toString() != enumFieldRef }
    } ?: error("No aabw is-active method referencing $enumFieldRef")
    return "${aabwClass.type}->${m.name}()Z"
}

private fun replaceMethodCalls(method: MutableMethod, fromRef: String, toRef: String) {
    val insns = method.implementation!!.instructions
    var replaced = 0
    for (i in insns.indices) {
        if (insns[i].methodRefOrNull()?.toString() == fromRef) {
            method.replaceInstruction(i, "invoke-static {}, $toRef")
            replaced++
        }
    }
    check(replaced > 0) { "No call to $fromRef found in ${method.definingClass}->${method.name}" }
}

private fun replaceFieldReads(method: MutableMethod, fromRef: String, toRef: String) {
    val insns = method.implementation!!.instructions
    var replaced = 0
    for (i in insns.indices) {
        if (insns[i].opcode == Opcode.SGET_OBJECT && insns[i].fieldRefOrNull()?.toString() == fromRef) {
            val reg = (insns[i] as OneRegisterInstruction).registerA
            method.replaceInstruction(i, "sget-object v$reg, $toRef")
            replaced++
        }
    }
    check(replaced > 0) { "No sget-object of $fromRef found in ${method.definingClass}->${method.name}" }
}

context(context: BytecodePatchContext)
private fun patchSuppressVoiceToolbarPausedBanner(zyrVoiceField: String, afvsType: String) = with(context) {
    // Discover UniversalDictationUiManager (vyf), then its widget UI controller (vyc)
    val vyfClass = findClassByString("com/google/android/apps/inputmethod/libs/universaldictation/ui/UniversalDictationUiManager")
    val vycType = vyfClass.methods
        .flatMap { it.implementation?.instructions.orEmpty() }
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull {
            ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? TypeReference)?.type
        }
        .distinct()
        .firstOrNull { type ->
            val cls = mutableClassDefByOrNull(type) ?: return@firstOrNull false
            cls.methods.any { m ->
                m.returnType == "V" &&
                    m.parameterTypes.map { p -> p.toString() } == listOf(
                        "Landroid/content/Context;",
                        "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;",
                        "Z",
                    ) &&
                    m.implementation?.instructions?.any { it.fieldRefOrNull()?.toString() == zyrVoiceField } == true
            }
        } ?: error("VoiceWidgetUi controller (vyc) not found from ${vyfClass.type}")
    val vycClass = mutableClassDefBy(vycType)

    val setStatusMethod = vycClass.findMethod("vyc.setStatus(String, afvs)") { m ->
        m.returnType == "V" &&
            m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", afvsType)
    }
    val setStatusRef = "${vycClass.type}->${setStatusMethod.name}(Ljava/lang/String;$afvsType)V"

    // Suppress "Paused" in vyc.i(Context, SoftKeyboardView, boolean)
    val onWidgetShown = vycClass.findMethod("vyc.onWidgetShown") { m ->
        m.returnType == "V" &&
            m.parameterTypes.map { it.toString() } == listOf(
                "Landroid/content/Context;",
                "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;",
                "Z",
            )
    }
    nopCallsTo(onWidgetShown, setStatusRef)

    // Suppress "Paused" in vyc.a(boolean, boolean) (onDictationEnded)
    val onDictationEnded = vycClass.findMethod("vyc.onDictationEnded") { m ->
        m.returnType == "V" &&
            m.parameterTypes.map { it.toString() } == listOf("Z", "Z")
    }
    nopCallsTo(onDictationEnded, setStatusRef)

    // Suppress "Paused" in vyb.cT()V (status-view hidden callback instantiated by vyc)
    val vybType = vycClass.methods
        .flatMap { it.implementation?.instructions.orEmpty() }
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull {
            ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? TypeReference)?.type
        }
        .distinct()
        .firstOrNull { type ->
            val cls = mutableClassDefByOrNull(type) ?: return@firstOrNull false
            cls.methods.any { m ->
                m.returnType == "V" && m.parameterTypes.isEmpty() &&
                    m.implementation?.instructions?.any { it.methodRefOrNull()?.toString() == setStatusRef } == true
            }
        } ?: error("VoiceWidgetUi status hidden listener (vyb) not found in ${vycClass.type}")
    val vybClass = mutableClassDefBy(vybType)
    val vybOnHidden = vybClass.findMethod("vyb.onHidden") { m ->
        m.returnType == "V" && m.parameterTypes.isEmpty() &&
            m.implementation?.instructions?.any { it.methodRefOrNull()?.toString() == setStatusRef } == true
    }
    vybOnHidden.addInstructions(0, "return-void")
}

private fun nopCallsTo(method: MutableMethod, targetRef: String) {
    val insns = method.implementation!!.instructions
    var replaced = 0
    for (i in insns.indices) {
        if (insns[i].methodRefOrNull()?.toString() == targetRef) {
            method.replaceInstruction(i, "nop")
            replaced++
        }
    }
    check(replaced > 0) { "No call to $targetRef found in ${method.definingClass}->${method.name}" }
}

context(context: BytecodePatchContext)
private fun patchCompactHorizontalToolbar() = with(context) {
    val panelClass = mutableClassDefByOrNull(
        "Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;",
    ) ?: error("WidgetAccessPointsPanel class not found")

    val setItemsMethod = panelClass.findMethod("WidgetAccessPointsPanel.setAccessPoints(List)") { m ->
        m.returnType == "V" && m.parameterTypes.map { it.toString() } == listOf("Ljava/util/List;")
    }
    val insns = setItemsMethod.implementation!!.instructions
    val reqLayoutIdx = insns.indexOfLast {
        it.opcode == Opcode.INVOKE_VIRTUAL && it.methodRefOrNull()?.name == "requestLayout"
    }
    check(reqLayoutIdx >= 0) { "requestLayout() not found in ${panelClass.type}->${setItemsMethod.name}" }
    val thisReg = (insns[reqLayoutIdx] as FiveRegisterInstruction).registerC
    setItemsMethod.addInstructions(
        reqLayoutIdx,
        "invoke-static {v$thisReg}, ${Constants.RUNTIME_CLASS}->compactHorizontalToolbar(Landroid/widget/LinearLayout;)V",
    )
}

private fun patchKyfFindContainer(method: MutableMethod) {
    val insns = method.implementation!!.instructions
    val findIdx = insns.indexOfFirst {
        it.methodRefOrNull()?.toString() == "Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;"
    }
    check(findIdx >= 0) { "findViewById not found in ${method.definingClass}->${method.name}" }
    val invoke = insns[findIdx] as FiveRegisterInstruction
    method.replaceInstruction(
        findIdx,
        "invoke-static {v${invoke.registerC}, v${invoke.registerD}}, ${Constants.RUNTIME_CLASS}->findWidgetContainer(Landroid/view/ViewGroup;I)Landroid/view/View;",
    )
}

private fun disableAaslCheckInMethod(method: MutableMethod) {
    val insns = method.implementation!!.instructions
    val idx = insns.indices.firstOrNull { i ->
        val inst = insns[i]
        inst.opcode == Opcode.INVOKE_STATIC &&
            inst.methodRefOrNull()?.let { ref ->
                ref.parameterTypes.isEmpty() && ref.returnType == "Z"
            } == true &&
            insns.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT
    } ?: -1
    check(idx >= 0) { "aasl.c() call not found in ${method.definingClass}->${method.name}" }
    val moveReg = (insns[idx + 1] as OneRegisterInstruction).registerA
    method.replaceInstruction(idx, "nop")
    method.replaceInstruction(idx + 1, "const/4 v$moveReg, 0x0")
}

private fun bypassBooleanFieldBeforeFlagCheck(method: MutableMethod, ownerType: String, flagFieldRef: String) {
    val insns = method.implementation!!.instructions
    var patched = 0
    for (i in insns.indices) {
        if (insns[i].opcode == Opcode.SGET_OBJECT && insns[i].fieldRefOrNull()?.toString() == flagFieldRef) {
            // Look back up to 3 instructions for `iget-boolean vX, this, ownerType->field:Z`
            for (j in maxOf(0, i - 3) until i) {
                if (insns[j].opcode == Opcode.IGET_BOOLEAN && insns[j].fieldRefOrNull()?.definingClass == ownerType) {
                    val reg = (insns[j] as TwoRegisterInstruction).registerA
                    method.replaceInstruction(j, "const/4 v$reg, 0x1")
                    patched++
                    break
                }
            }
        }
    }
    check(patched > 0) { "No vertical-only boolean field found before $flagFieldRef in ${method.definingClass}->${method.name}" }
}

private fun bypassBooleanFieldAfterFlagCheck(method: MutableMethod, ownerType: String, flagFieldRef: String) {
    val insns = method.implementation!!.instructions
    var patched = 0
    for (i in insns.indices) {
        if (insns[i].opcode == Opcode.SGET_OBJECT && insns[i].fieldRefOrNull()?.toString() == flagFieldRef) {
            // Look forward up to 10 instructions for `iget-boolean vX, this, ownerType->field:Z`
            for (j in i + 1 until minOf(insns.size, i + 10)) {
                if (insns[j].opcode == Opcode.IGET_BOOLEAN && insns[j].fieldRefOrNull()?.definingClass == ownerType) {
                    val reg = (insns[j] as TwoRegisterInstruction).registerA
                    method.replaceInstruction(j, "const/4 v$reg, 0x1")
                    patched++
                    break
                }
            }
        }
    }
    check(patched > 0) { "No vertical-only boolean field found after $flagFieldRef in ${method.definingClass}->${method.name}" }
}

context(context: BytecodePatchContext)
private fun patchFullKeyboardMinimizeKey(
    kvvClass: app.morphe.patcher.util.proxy.mutableTypes.MutableClass,
    kyuClass: app.morphe.patcher.util.proxy.mutableTypes.MutableClass,
    kyuCloseKey: MutableMethod,
    aadsType: String,
) = with(context) {
    // Discover kvv helper methods dynamically from kyu.I() and kvv.O()
    val closeInsns = kyuCloseKey.implementation!!.instructions
    val factoryIdx = closeInsns.indexOfFirst {
        it.opcode == Opcode.INVOKE_VIRTUAL &&
            it.methodRefOrNull()?.let { ref ->
                ref.definingClass == kvvClass.type &&
                    ref.parameterTypes.map { p -> p.toString() } == listOf("I", "Ljava/lang/Runnable;") &&
                    ref.returnType == aadsType
            } == true
    }
    check(factoryIdx >= 0) { "SoftKey factory call not found in ${kyuClass.type}->${kyuCloseKey.name}" }

    val closeIconRef = closeInsns.firstOrNull {
        it.opcode == Opcode.INVOKE_VIRTUAL &&
            it.methodRefOrNull()?.let { ref ->
                ref.definingClass == kvvClass.type && ref.parameterTypes.isEmpty() && ref.returnType == "I"
            } == true
    }?.methodRefOrNull() ?: error("closeIcon() not found in ${kyuClass.type}->${kyuCloseKey.name}")

    val closeKeyRef = closeInsns.firstOrNull {
        it.opcode == Opcode.INVOKE_VIRTUAL &&
            it.methodRefOrNull()?.let { ref ->
                ref.definingClass == kvvClass.type &&
                    ref.parameterTypes.map { p -> p.toString() } == listOf("I") &&
                    ref.returnType == aadsType
            } == true
    }?.methodRefOrNull() ?: error("closeKey(I) not found in ${kyuClass.type}->${kyuCloseKey.name}")

    // Find addAccessPoint(int, aads) and removeAccessPoint(int, String) from kvv
    val teardownMethod = kvvClass.findMethod("kvv.O teardown") { m ->
        m.containsString("push_to_ramble") && m.containsString("ramble_close") && m.parameterTypes.size == 3
    }
    val removeAccessPointRef = teardownMethod.implementation!!.instructions
        .firstOrNull {
            it.opcode == Opcode.INVOKE_STATIC &&
                it.methodRefOrNull()?.let { ref ->
                    ref.parameterTypes.map { p -> p.toString() } == listOf("I", "Ljava/lang/String;") &&
                        ref.returnType == "V"
                } == true
        }?.methodRefOrNull() ?: error("removeAccessPoint(I, String) not found in ${kvvClass.type}")

    val addAccessPointRef = kvvClass.methods
        .flatMap { it.implementation?.instructions.orEmpty() }
        .firstOrNull {
            it.opcode == Opcode.INVOKE_STATIC &&
                it.methodRefOrNull()?.let { ref ->
                    ref.parameterTypes.map { p -> p.toString() } == listOf("I", aadsType) &&
                        ref.returnType == "V"
                } == true
        }?.methodRefOrNull() ?: error("addAccessPoint(I, $aadsType) not found in ${kvvClass.type}")

    // Find softKeyBuilder(int, Runnable) -> aadn and setContentDescription(int) + build()
    val factoryMethod = kvvClass.findMethod("kvv.K factory") { m ->
        m.name == closeInsns[factoryIdx].methodRefOrNull()!!.name &&
            m.parameterTypes.map { p -> p.toString() } == listOf("I", "Ljava/lang/Runnable;")
    }
    val softKeyBuilderRef = factoryMethod.implementation!!.instructions
        .firstOrNull {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                it.methodRefOrNull()?.let { ref ->
                    ref.definingClass == kvvClass.type &&
                        ref.parameterTypes.map { p -> p.toString() } == listOf("I", "Ljava/lang/Runnable;")
                } == true
        }?.methodRefOrNull() ?: error("softKeyBuilder not found in ${kvvClass.type}")
    val buildSoftKeyRef = factoryMethod.implementation!!.instructions
        .firstOrNull {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                it.methodRefOrNull()?.let { ref ->
                    ref.definingClass == softKeyBuilderRef.returnType &&
                        ref.parameterTypes.isEmpty() &&
                        ref.returnType == aadsType
                } == true
        }?.methodRefOrNull() ?: error("buildSoftKey not found")

    // Find setContentDescription(I)V in softKeyBuilder (it's called on aadn inside H(I, Runnable)!)
    val hMethod = kvvClass.findMethod("kvv.H") { m ->
        m.name == softKeyBuilderRef.name &&
            m.parameterTypes.map { p -> p.toString() } == listOf("I", "Ljava/lang/Runnable;")
    }
    val setContentDescRef = hMethod.implementation!!.instructions
        .firstOrNull {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                it.methodRefOrNull()?.let { ref ->
                    ref.definingClass == softKeyBuilderRef.returnType &&
                        ref.parameterTypes.map { p -> p.toString() } == listOf("I") &&
                        ref.returnType == "V"
                } == true
        }?.methodRefOrNull() ?: error("setContentDescription(I) not found")

    // Discover "Minimize keyboard" string ID from Standard Voice Typing's collapse_keyboard button
    val vynClass = findClassByString("collapse_keyboard")
    val vynMethod = vynClass.findMethod("collapse_keyboard builder") { it.containsString("collapse_keyboard") }
    val minimizeDescId = findMinimizeKeyboardStringId(vynMethod)

    // 6a. Patch kyu.I(): label minimize key, place it in start extra key slot, return stock X close key
    val factoryInvoke = closeInsns[factoryIdx] as FiveRegisterInstruction
    val moveResult = closeInsns[factoryIdx + 1] as OneRegisterInstruction
    val isGoto = closeInsns[factoryIdx + 2].opcode == Opcode.GOTO
    val keyReg = "v0"
    val labelReg = "v${factoryInvoke.registerD}"
    val receiverReg = "v${factoryInvoke.registerC}"
    val runnableReg = "v${factoryInvoke.registerE}"

    kyuCloseKey.replaceInstruction(
        factoryIdx,
        "invoke-virtual {$receiverReg, $labelReg, $runnableReg}, $softKeyBuilderRef",
    )
    kyuCloseKey.replaceInstruction(factoryIdx + 1, "move-result-object $keyReg")
    if (!isGoto) {
        kyuCloseKey.replaceInstruction(factoryIdx + 2, "return-object $keyReg")
    }
    kyuCloseKey.addInstructions(
        factoryIdx + 2,
        """
        const $labelReg, 0x${minimizeDescId.toString(16)}
        invoke-virtual {$keyReg, $labelReg}, $setContentDescRef
        invoke-virtual {$keyReg}, $buildSoftKeyRef
        move-result-object $keyReg
        """.trimIndent(),
    )
    val returnIdx = factoryIdx + 6
    if (isGoto) {
        kyuCloseKey.addInstructions(returnIdx, "move-object $receiverReg, $keyReg")
    }
    kyuCloseKey.addInstructionsWithLabels(
        returnIdx,
        """
        invoke-static {}, ${Constants.RUNTIME_CLASS}->placeMinimizeKey()I
        move-result v1
        if-eqz v1, :vf_stock_min_key
        invoke-static {v1, $keyReg}, $addAccessPointRef
        invoke-virtual {$receiverReg}, $closeIconRef
        move-result $keyReg
        invoke-virtual {$receiverReg, $keyReg}, $closeKeyRef
        move-result-object $keyReg
        """.trimIndent(),
        ExternalLabel("vf_stock_min_key", kyuCloseKey.implementation!!.instructions[returnIdx]),
    )

    // 6b. Patch kvv.O() teardown: remove minimize key from its extra slot (p1 is unused/overwritten immediately)
    val firstTeardownInst = teardownMethod.implementation!!.instructions.first()
    teardownMethod.addInstructionsWithLabels(
        0,
        """
        invoke-static {}, ${Constants.RUNTIME_CLASS}->clearMinimizeKey()I
        move-result p1
        if-eqz p1, :vf_no_min_key
        const-string v0, "ramble_close"
        invoke-static {p1, v0}, $removeAccessPointRef
        """.trimIndent(),
        ExternalLabel("vf_no_min_key", firstTeardownInst),
    )

    // 6c. Patch kyu.aj(ViewGroup, Z) header slot hiding: reveal minimize key after hiding other slots
    val hideSlotsMethod = kyuClass.findMethod("kyu.aj(ViewGroup, Z)") { m ->
        m.returnType == "V" &&
            m.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/ViewGroup;", "Z")
    }
    hideSlotsMethod.returnIndices().asReversed().forEach { retIdx ->
        hideSlotsMethod.replaceInstruction(
            retIdx,
            "invoke-static {p1}, ${Constants.RUNTIME_CLASS}->revealMinimizeKey(Landroid/view/ViewGroup;)V",
        )
        hideSlotsMethod.addInstructions(retIdx + 1, "return-void")
    }
}

private fun findMinimizeKeyboardStringId(vynMethod: MutableMethod): Int {
    val insns = vynMethod.implementation!!.instructions
    val startIdx = insns.indexOfFirst { it.stringLiteralOrNull() == "collapse_keyboard" }
    if (startIdx >= 0) {
        // Look for the first 0x7f14xxxx string ID literal right after "collapse_keyboard"
        for (i in startIdx + 1 until minOf(insns.size, startIdx + 25)) {
            val lit = (insns[i] as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
            if ((lit ushr 16) == 0x7f14) {
                return lit
            }
        }
    }
    return 0x7f1416bc
}
