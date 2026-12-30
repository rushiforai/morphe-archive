package com.topgboard.voicefirst.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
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

        // 4d-2. Hide Rambler's status view instead of posting a blank "" status banner when
        // listening starts, so already-visible proactive chips (Clipboard, Autofill, etc.) are
        // never preempted by Hot Mic while any previous error/status banner still clears cleanly.
        patchHideBlankListeningStatus(kyfClass, afvsClass.type)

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

        // 7. Append Faithful mode & Voice backend quick toggles to the [≡] overflow popup menu
        patchOverflowMenuQuickToggles()
    }
}

private const val RUN_RUNNABLE_KEYCODE = -40007

private data class OverflowAccessPointTypes(
    val accessPointDefType: String,
    val builderType: String,
    val concreteBuilderType: String,
    val builderFactoryRef: String,
    val setStringIdRef: String,
    val setIconResIdRef: String,
    val rawLabelFieldRef: String,
    val setClickRunnableRef: String,
    val buildRef: String,
    val immutableListType: String,
    val immutableListCopyOfRef: String,
    val voiceIconResId: Int,
)

context(context: BytecodePatchContext)
private fun patchOverflowMenuQuickToggles() = with(context) {
    // 1. Discover WidgetEntryPointsProvider (Labfk;) and the method constructing the 7-arg popup adapter (Labeu.<init>)
    val providerClass = findClassByString(
        "com/google/android/libraries/inputmethod/companionwidget/WidgetEntryPointsProvider",
    )
    var showPopupMethod: MutableMethod? = null
    var adapterInitIdx = -1
    var adapterInitRef: MethodReference? = null

    for (m in providerClass.methods) {
        val insns = m.implementation?.instructions ?: continue
        for (i in insns.indices) {
            val insn = insns[i]
            if (insn.opcode != Opcode.INVOKE_DIRECT && insn.opcode != Opcode.INVOKE_DIRECT_RANGE) continue
            val ref = insn.methodRefOrNull() ?: continue
            val params = ref.parameterTypes.map { it.toString() }
            if (ref.name == "<init>" &&
                params.size == 7 &&
                params[6] == "Ljava/lang/Runnable;" &&
                params[2] == params[4] &&
                params[3] != params[2]
            ) {
                check(showPopupMethod == null) {
                    "Multiple 7-arg overflow adapter <init> calls found in ${providerClass.type}"
                }
                showPopupMethod = m
                adapterInitIdx = i
                adapterInitRef = ref
            }
        }
    }
    val targetMethod = showPopupMethod
        ?: error("7-arg overflow popup adapter <init> call not found in ${providerClass.type}")
    val initRef = adapterInitRef!!
    val immutableListType = initRef.parameterTypes[2].toString()

    // 2. Dynamically discover AccessPointDef builder + Laubf.copyOf(Collection)
    val types = discoverOverflowAccessPointTypes(immutableListType)

    // 3. Rewrite VoiceFirstRuntime host bridge methods with direct typed bytecode
    val runtimeClass = mutableClassDefBy(Constants.RUNTIME_CLASS)
    val buildBridge = runtimeClass.findMethod("buildAccessPointDefHost") {
        it.name == "buildAccessPointDefHost" && it.parameterTypes.size == 4
    }
    replaceMethodBody(
        runtimeClass,
        buildBridge,
        registerCount = 5,
        smali = """
            invoke-static {}, ${types.builderFactoryRef}
            move-result-object v0
            invoke-virtual {v0, p0}, ${types.setStringIdRef}
            invoke-virtual {v0, p2}, ${types.setIconResIdRef}
            move-object p0, v0
            check-cast p0, ${types.concreteBuilderType}
            iput-object p1, p0, ${types.rawLabelFieldRef}
            invoke-virtual {v0, p3}, ${types.setClickRunnableRef}
            invoke-virtual {v0}, ${types.buildRef}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    val copyBridge = runtimeClass.findMethod("copyToImmutableListHost") {
        it.name == "copyToImmutableListHost" && it.parameterTypes.size == 1
    }
    replaceMethodBody(
        runtimeClass,
        copyBridge,
        registerCount = 2,
        smali = """
            invoke-static {p0}, ${types.immutableListCopyOfRef}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    val voiceIconBridge = runtimeClass.findMethod("getVoiceOverflowIconResIdHost") {
        it.name == "getVoiceOverflowIconResIdHost" && it.parameterTypes.isEmpty()
    }
    replaceMethodBody(
        runtimeClass,
        voiceIconBridge,
        registerCount = 1,
        smali = """
            const v0, 0x${types.voiceIconResId.toString(16)}
            return v0
        """.trimIndent(),
    )

    // 4. Hook the 3rd arg (Laubf access points list) right before Labeu.<init>
    val initInsn = targetMethod.implementation!!.instructions[adapterInitIdx]
    val listArgReg = when (initInsn) {
        is RegisterRangeInstruction -> initInsn.startRegister + 3 // p0=this, arg1=+1, arg2=+2, arg3=+3
        else -> error("Expected invoke-direct/range for ${initRef}, got ${initInsn.opcode}")
    }
    targetMethod.addInstructions(
        adapterInitIdx,
        """
        invoke-static/range {v$listArgReg .. v$listArgReg}, ${Constants.RUNTIME_CLASS}->appendOverflowQuickToggles(Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v$listArgReg
        check-cast v$listArgReg, $immutableListType
        """.trimIndent(),
    )
}

context(context: BytecodePatchContext)
private fun discoverOverflowAccessPointTypes(immutableListType: String): OverflowAccessPointTypes = with(context) {
    // 1. Find Laubf.copyOf(Collection)Laubf;
    val immutableListClass = mutableClassDefBy(immutableListType)
    val copyOfMethods = immutableListClass.methods.filter { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.parameterTypes.map { it.toString() } == listOf("Ljava/util/Collection;") &&
            m.returnType == immutableListType
    }
    check(copyOfMethods.size == 1) {
        "Expected single static copyOf(Collection)$immutableListType on $immutableListType, found: ${copyOfMethods.map { it.name }}"
    }
    val immutableListCopyOfRef = "$immutableListType->${copyOfMethods.single().name}(Ljava/util/Collection;)$immutableListType"

    // 2. Anchor on Rambler feedback access-point provider (Lkns;)
    val feedbackClass = findClassByString(
        "AgenticDictationFeedbackAccessPointProvider\$AgenticDictationFeedbackAccessPointProviderModule.onCreate",
    )
    val feedbackBuildMethod = feedbackClass.findMethod("Rambler feedback AccessPointDef builder") { m ->
        val insns = m.implementation?.instructions ?: return@findMethod false
        insns.any { (it as? NarrowLiteralInstruction)?.narrowLiteral?.let { lit -> (lit ushr 16) == 0x7f08 } == true } &&
            insns.any {
                it.opcode == Opcode.INVOKE_STATIC &&
                    it.methodRefOrNull()?.let { ref ->
                        ref.parameterTypes.isEmpty() && ref.returnType.startsWith("L")
                    } == true
            }
    }
    val fbInsns = feedbackBuildMethod.implementation!!.instructions

    // Find builderFactory (Laadx.m()Laads;) called right before a (String)V and drawable (I)V setter
    val factoryCallIdx = fbInsns.indices.firstOrNull { idx ->
        val ref = fbInsns[idx].methodRefOrNull()
        fbInsns[idx].opcode == Opcode.INVOKE_STATIC &&
            ref != null &&
            ref.parameterTypes.isEmpty() &&
            ref.returnType.startsWith("L") &&
            (idx + 1 until minOf(fbInsns.size, idx + 8)).any { j ->
                val sRef = fbInsns[j].methodRefOrNull()
                fbInsns[j].opcode == Opcode.INVOKE_VIRTUAL &&
                    sRef != null &&
                    sRef.definingClass == ref.returnType &&
                    sRef.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;") &&
                    sRef.returnType == "V"
            }
    } ?: error("AccessPointDef.builder() call not found in ${feedbackClass.type}->${feedbackBuildMethod.name}")

    val builderFactoryRef = fbInsns[factoryCallIdx].methodRefOrNull()!!
    val accessPointDefType = builderFactoryRef.definingClass
    val builderType = builderFactoryRef.returnType

    val setStringIdRef = (factoryCallIdx + 1 until minOf(fbInsns.size, factoryCallIdx + 8)).firstNotNullOfOrNull { idx ->
        val ref = fbInsns[idx].methodRefOrNull()
        if (fbInsns[idx].opcode == Opcode.INVOKE_VIRTUAL &&
            ref != null &&
            ref.definingClass == builderType &&
            ref.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;") &&
            ref.returnType == "V"
        ) {
            ref.toString()
        } else {
            null
        }
    } ?: error("setStringId(String) not found on $builderType in ${feedbackClass.type}->${feedbackBuildMethod.name}")

    // Unambiguously find setIconResId(int) AND Rambler waveform icon resource ID from const 0x7f08xxxx -> setter(I)V
    val iconSetterIdx = (factoryCallIdx + 1 until minOf(fbInsns.size, factoryCallIdx + 16)).firstOrNull { idx ->
        val lit = (fbInsns[idx] as? NarrowLiteralInstruction)?.narrowLiteral ?: return@firstOrNull false
        if ((lit ushr 16) != 0x7f08) return@firstOrNull false
        val nextRef = fbInsns.getOrNull(idx + 1)?.methodRefOrNull() ?: return@firstOrNull false
        fbInsns[idx + 1].opcode == Opcode.INVOKE_VIRTUAL &&
            nextRef.definingClass == builderType &&
            nextRef.parameterTypes.map { p -> p.toString() } == listOf("I") &&
            nextRef.returnType == "V"
    } ?: error("setIconResId(int) with 0x7f08xxxx drawable not found in ${feedbackClass.type}->${feedbackBuildMethod.name}")
    val voiceIconResId = (fbInsns[iconSetterIdx] as NarrowLiteralInstruction).narrowLiteral
    val setIconResIdRef = fbInsns[iconSetterIdx + 1].methodRefOrNull()!!.toString()

    // 3. Verify concrete builder type (Laaep;) from AccessPointDef.m()
    val accessPointDefClass = mutableClassDefBy(accessPointDefType)
    val factoryMethod = accessPointDefClass.findMethod("AccessPointDef.builder()") {
        it.name == builderFactoryRef.name && it.parameterTypes.isEmpty() && it.returnType == builderType
    }
    val concreteBuilderType = factoryMethod.implementation!!.instructions
        .firstOrNull { it.opcode == Opcode.NEW_INSTANCE }
        ?.let { ((it as ReferenceInstruction).reference as TypeReference).type }
        ?: error("Concrete builder NEW_INSTANCE not found in $builderFactoryRef")
    val concreteBuilderClass = mutableClassDefBy(concreteBuilderType)

    // 4. Find setClickRunnable(Runnable)V (wrapping RUN_RUNNABLE_KEYCODE = -40007) and concrete build()Laadx;
    val builderClass = mutableClassDefBy(builderType)
    val clickMethods = builderClass.methods.filter { m ->
        m.returnType == "V" &&
            m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Runnable;") &&
            m.implementation?.instructions?.any {
                (it as? NarrowLiteralInstruction)?.narrowLiteral == RUN_RUNNABLE_KEYCODE
            } == true
    }
    check(clickMethods.size == 1) {
        "Expected single setClickRunnable(Runnable)V on $builderType, found: ${clickMethods.map { it.name }}"
    }
    val setClickRunnableRef = "$builderType->${clickMethods.single().name}(Ljava/lang/Runnable;)V"

    val buildMethods = builderClass.methods.filter { m ->
        m.returnType == accessPointDefType &&
            m.parameterTypes.isEmpty() &&
            m.implementation != null
    }
    check(buildMethods.size == 1) {
        "Expected single concrete build()$accessPointDefType on $builderType, found: ${buildMethods.map { it.name }}"
    }
    val buildRef = "$builderType->${buildMethods.single().name}()$accessPointDefType"

    // 5. Discover rawLabelFieldRef on concreteBuilderType (Laaep.d:Ljava/lang/String;) by dataflow:
    //    AccessPointDef.y(Context) -> z() -> Laaeq.<init>(..., argK, ...) -> Laaep.a() iget-object p0, field
    val labelDisplayMethod = accessPointDefClass.findMethod("AccessPointDef.getLabel(Context)") { m ->
        m.returnType == "Ljava/lang/String;" &&
            m.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;") &&
            m.implementation?.instructions?.any {
                it.methodRefOrNull()?.toString() == "Landroid/content/Context;->getString(I)Ljava/lang/String;"
            } == true
    }
    val rawLabelGetterRef = labelDisplayMethod.implementation!!.instructions.firstNotNullOfOrNull { insn ->
        val ref = insn.methodRefOrNull()
        if (insn.opcode == Opcode.INVOKE_VIRTUAL &&
            ref != null &&
            ref.definingClass == accessPointDefType &&
            ref.parameterTypes.isEmpty() &&
            ref.returnType == "Ljava/lang/String;"
        ) {
            ref
        } else {
            null
        }
    } ?: error("Raw label getter z() not found in ${accessPointDefClass.type}->${labelDisplayMethod.name}")

    val concreteBuildMethod = concreteBuilderClass.findMethod("ConcreteBuilder.autoBuild()") { m ->
        m.returnType == accessPointDefType && m.parameterTypes.isEmpty() && m.implementation != null
    }
    val cbInsns = concreteBuildMethod.implementation!!.instructions
    val defCtorIdx = cbInsns.indexOfFirst {
        (it.opcode == Opcode.INVOKE_DIRECT || it.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
            it.methodRefOrNull()?.let { ref ->
                ref.name == "<init>" && ref.parameterTypes.size >= 5
            } == true
    }
    check(defCtorIdx >= 0) {
        "Concrete AccessPointDef <init> call not found in ${concreteBuilderClass.type}->${concreteBuildMethod.name}"
    }
    val defCtorInsn = cbInsns[defCtorIdx]
    val defCtorRef = defCtorInsn.methodRefOrNull()!!
    val defClass = mutableClassDefBy(defCtorRef.definingClass)

    val defRawGetter = defClass.findMethod("ConcreteDef.getRawLabel()") { m ->
        m.name == rawLabelGetterRef.name && m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/String;"
    }
    val defRawField = defRawGetter.implementation!!.instructions.firstNotNullOfOrNull { insn ->
        val ref = insn.fieldRefOrNull()
        if (insn.opcode == Opcode.IGET_OBJECT &&
            ref != null &&
            ref.definingClass == defClass.type &&
            ref.type == "Ljava/lang/String;"
        ) {
            ref.toString()
        } else {
            null
        }
    } ?: error("Raw label field read not found in ${defClass.type}->${defRawGetter.name}")

    val defCtor = defClass.findMethod("ConcreteDef.<init>") { m ->
        m.name == "<init>" && m.parameterTypes.map { it.toString() } == defCtorRef.parameterTypes.map { it.toString() }
    }
    val defCtorInsns = defCtor.implementation!!.instructions
    val rawLabelIput = defCtorInsns.firstOrNull { insn ->
        insn.opcode == Opcode.IPUT_OBJECT && insn.fieldRefOrNull()?.toString() == defRawField
    } as? TwoRegisterInstruction
        ?: error("IPUT_OBJECT for $defRawField not found in ${defClass.type}.<init>")
    val firstParamReg = defCtor.implementation!!.registerCount - defCtorRef.parameterTypes.size // after `this`
    val rawLabelArgIdx = rawLabelIput.registerA - firstParamReg
    check(rawLabelArgIdx in defCtorRef.parameterTypes.indices) {
        "Computed rawLabelArgIdx=$rawLabelArgIdx out of bounds for ${defCtorRef}"
    }

    val builderArgReg = when (defCtorInsn) {
        is RegisterRangeInstruction -> defCtorInsn.startRegister + 1 + rawLabelArgIdx
        else -> error("Expected invoke-direct/range for $defCtorRef, got ${defCtorInsn.opcode}")
    }
    val rawLabelFieldRef = (defCtorIdx - 1 downTo 0).firstNotNullOfOrNull { idx ->
        val insn = cbInsns[idx]
        val ref = insn.fieldRefOrNull()
        if (insn.opcode == Opcode.IGET_OBJECT &&
            (insn as TwoRegisterInstruction).registerA == builderArgReg &&
            ref != null &&
            ref.definingClass == concreteBuilderType &&
            ref.type == "Ljava/lang/String;"
        ) {
            ref.toString()
        } else {
            null
        }
    } ?: error("Raw label field on $concreteBuilderType feeding arg $rawLabelArgIdx (v$builderArgReg) not found")

    return OverflowAccessPointTypes(
        accessPointDefType = accessPointDefType,
        builderType = builderType,
        concreteBuilderType = concreteBuilderType,
        builderFactoryRef = builderFactoryRef.toString(),
        setStringIdRef = setStringIdRef,
        setIconResIdRef = setIconResIdRef,
        rawLabelFieldRef = rawLabelFieldRef,
        setClickRunnableRef = setClickRunnableRef,
        buildRef = buildRef,
        immutableListType = immutableListType,
        immutableListCopyOfRef = immutableListCopyOfRef,
        voiceIconResId = voiceIconResId,
    )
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
private fun patchHideBlankListeningStatus(
    kyfClass: app.morphe.patcher.util.proxy.mutableTypes.MutableClass,
    afvsType: String,
) = with(context) {
    var targetMethod: MutableMethod? = null
    var emptyStrIdx = -1
    var prioSgetIdx = -1
    var showInvokeIdx = -1
    var statusCtrlType = ""

    for (m in kyfClass.methods) {
        if (m.returnType != "V" || m.parameterTypes.isNotEmpty()) continue
        val insns = m.implementation?.instructions ?: continue
        for (i in insns.indices) {
            val insn = insns[i]
            if (insn.opcode != Opcode.INVOKE_VIRTUAL) continue
            val ref = insn.methodRefOrNull() ?: continue
            if (ref.returnType == "V" &&
                ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/CharSequence;", afvsType)
            ) {
                val invoke = insn as FiveRegisterInstruction
                val strReg = invoke.registerD
                val prioReg = invoke.registerE
                val foundEmptyIdx = (i - 1 downTo maxOf(0, i - 6)).firstOrNull { j ->
                    insns[j].stringLiteralOrNull() == "" &&
                        (insns[j] as? OneRegisterInstruction)?.registerA == strReg
                } ?: continue
                val foundPrioIdx = (i - 1 downTo maxOf(0, i - 6)).firstOrNull { j ->
                    insns[j].opcode == Opcode.SGET_OBJECT &&
                        insns[j].fieldRefOrNull()?.type == afvsType &&
                        (insns[j] as? OneRegisterInstruction)?.registerA == prioReg
                } ?: continue
                check(targetMethod == null) {
                    "Multiple blank-status methods found in ${kyfClass.type}"
                }
                targetMethod = m
                emptyStrIdx = foundEmptyIdx
                prioSgetIdx = foundPrioIdx
                showInvokeIdx = i
                statusCtrlType = ref.definingClass
            }
        }
    }

    val blankStatusMethod = targetMethod
        ?: error("Blank listening status method not found in ${kyfClass.type}")
    val insns = blankStatusMethod.implementation!!.instructions
    val showInvoke = insns[showInvokeIdx] as FiveRegisterInstruction
    val statusObjReg = showInvoke.registerC
    val strReg = showInvoke.registerD
    val prioReg = showInvoke.registerE
    check(statusObjReg in 0..15 && strReg in 0..15) {
        "${kyfClass.type}->${blankStatusMethod.name} status registers v$statusObjReg/v$strReg exceed v15"
    }
    checkRegisterDeadFrom(
        insns,
        showInvokeIdx + 1,
        strReg,
        "${kyfClass.type}->${blankStatusMethod.name} hide-status arg v$strReg",
    )
    checkRegisterDeadFrom(
        insns,
        showInvokeIdx + 1,
        prioReg,
        "${kyfClass.type}->${blankStatusMethod.name} removed priority reg v$prioReg",
    )

    // Discover StatusViewController.hide(boolean) (uxj.b(Z)V)
    val statusCtrlClass = mutableClassDefBy(statusCtrlType)
    val hideMethods = statusCtrlClass.methods.filter { m ->
        m.returnType == "V" && m.parameterTypes.map { it.toString() } == listOf("Z")
    }
    check(hideMethods.size == 1) {
        "Expected single (Z)V hide method on $statusCtrlType, found: ${hideMethods.map { it.name }}"
    }
    val hideStatusRef = "$statusCtrlType->${hideMethods.single().name}(Z)V"

    // Replace uxj.e("", priority) with uxj.b(true)
    blankStatusMethod.replaceInstruction(emptyStrIdx, "const/4 v$strReg, 0x1")
    blankStatusMethod.replaceInstruction(prioSgetIdx, "nop")
    blankStatusMethod.replaceInstruction(
        showInvokeIdx,
        "invoke-virtual {v$statusObjReg, v$strReg}, $hideStatusRef",
    )

    // Also nop the immediately following local helper (aj()) that forces the status view VISIBLE.
    val nextInsn = insns.getOrNull(showInvokeIdx + 1)
    val nextRef = nextInsn?.methodRefOrNull()
    check(
        nextInsn != null &&
            nextInsn.opcode == Opcode.INVOKE_DIRECT &&
            nextRef != null &&
            nextRef.definingClass == kyfClass.type &&
            nextRef.parameterTypes.isEmpty() &&
            nextRef.returnType == "V",
    ) {
        "Expected status-reveal helper invoke-direct after blank status call in ${kyfClass.type}->${blankStatusMethod.name}"
    }
    blankStatusMethod.replaceInstruction(showInvokeIdx + 1, "nop")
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
