package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val WRITING_TOOLS_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerWritingToolsRuntime;"
private const val GENAI_GRPC_CLIENT_LOGGER =
    "com/google/android/libraries/inputmethod/genai/GenAiGrpcClient"
private const val CONVERSATIONAL_PROMPTER_TYPE =
    "Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;"
private const val NATIVE_PARSE_DRAFTS_METHOD = "nativeParseResponseDrafts"
private const val JARVIS_PROMPT_CONTROLLER_LOGGER =
    "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"
private const val JARVIS_PROMPT_HANDLER_LOGGER =
    "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptHandlerImpl"
private const val WRITING_TOOLS_STYLES_ADAPTER_LOGGER =
    "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsStylesAdapter"
private const val WRITING_TOOLS_PANEL_CONTROLLER_LOGGER =
    "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsPanelInnerControllerV2"
private const val JARVIS_PROMPT_KEYBOARD_TYPE =
    "Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;"
private const val EDIT_TEXT_ON_KEYBOARD_TYPE =
    "Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;"
private const val MATERIAL_BUTTON_TYPE =
    "Lcom/google/android/material/button/MaterialButton;"
private const val PROMPT_REQUEST_BITS = 8192L
private const val SUGGEST_INSTRUCTION_FLAG = "writing_tools_suggest_style_hardcoded_instruction"

internal data class WritingToolsMainPanelBindings(
    val immutableListCopyMethod: String = "n",
    val chipIconMethod: String = "p",
    val adapterCallbackField: String = "a",
    val mainDeliverMethod: String = "s",
    val mainErrorMethod: String = "q",
    val mainStateMethod: String = "P",
    val mainModeField: String = "Z",
    val mainTriggerField: String = "n",
    val mainRequestCtrlField: String = "J",
    val mainRequestCancelMethod: String = "a",
    val mainHandlerMethod: String = "N",
    val mainAdapterField: String = "H",
    val mainDelegateField: String = "k",
    val mainDelegateBeforeMethod: String = "E",
    val mainDelegateAfterMethod: String = "F",
    val promptCloneMethod: String = "r",
    val promptSetterMethod: String = "i",
    val promptBuildMethod: String = "a",
    val promptFetchMethod: String = "h",
)

internal data class WritingToolsByokBindings(
    val executorField: String = "e",
    val executorScheduleMethod: String = "b",
    val messageTextMethod: String = "c",
    val responseClass: String = "ovv",
    val responseEmptyBuilderMethod: String = "r",
    val builderTextMethod: String = "i",
    val builderErrorMethod: String = "c",
    val builderBuildMethod: String = "a",
    val listClass: String = "wyx",
    val listOfMethod: String = "q",
)

internal data class WritingToolsTargets(
    val serverPromptHooked: Boolean,
    val draftRecoveryHookCount: Int,
    val panelUiHooked: Boolean,
    val submitPromptMethodName: String,
    val mainPanelHooked: Boolean = false,
    val mainPanelBindings: WritingToolsMainPanelBindings = WritingToolsMainPanelBindings(),
    val byokBindings: WritingToolsByokBindings = WritingToolsByokBindings(),
    val suggestInstructionHookCount: Int = 0,
)

internal interface WritingToolsClassLookup {
    fun forEachClass(action: (ClassDef) -> Unit)
    fun classDefOrNull(type: String): ClassDef?
    fun mutableClassOrNull(type: String): MutableClass?
    fun superclassOf(type: String): String?
}

internal fun installWritingToolsHooks(context: BytecodePatchContext): WritingToolsTargets =
    installWritingToolsHooks(
        object : WritingToolsClassLookup {
            override fun forEachClass(action: (ClassDef) -> Unit) = context.classDefForEach(action)
            override fun classDefOrNull(type: String): ClassDef? =
                runCatching { context.classDefBy(type) }.getOrNull()
            override fun mutableClassOrNull(type: String): MutableClass? =
                runCatching { context.mutableClassDefBy(type) }.getOrNull()
            override fun superclassOf(type: String): String? =
                runCatching { context.classDefBy(type).superclass }.getOrNull()
        },
    )

internal fun installWritingToolsHooks(lookup: WritingToolsClassLookup): WritingToolsTargets {
    val (serverPromptHooked, byokBindings) = installGenAiServerPromptHooks(lookup)
    val draftRecoveryCount = installDraftRecoveryHooks(lookup)
    val promptUiResult = installPromptPanelUiHooks(lookup)
    val (mainPanelHooked, mainPanelBindings) = installMainPanelHooks(
        lookup,
        promptUiResult.controllerClass,
    )
    return WritingToolsTargets(
        serverPromptHooked = serverPromptHooked,
        draftRecoveryHookCount = draftRecoveryCount,
        panelUiHooked = promptUiResult.hooked,
        submitPromptMethodName = promptUiResult.submitMethodName,
        mainPanelHooked = mainPanelHooked,
        mainPanelBindings = mainPanelBindings,
        byokBindings = byokBindings,
        suggestInstructionHookCount =
            if (mainPanelHooked) installSuggestInstructionHooks(lookup) else 0,
    )
}

/**
 * Gboard's older AI Rewrite panel (Writing Tools V2 off) runs a tapped style without passing
 * through the V2 panel hook. Saved prompts borrow the "suggest" style, so swap in the tapped
 * prompt where Gboard reads that style's fixed instruction from its flag.
 */
private fun installSuggestInstructionHooks(lookup: WritingToolsClassLookup): Int {
    val flagField = lookup.findAllClassesWithString(SUGGEST_INSTRUCTION_FLAG)
        .firstNotNullOfOrNull { cls -> cls.findFlagField(SUGGEST_INSTRUCTION_FLAG) } ?: return 0

    fun Instruction.readsFlag(): Boolean {
        if (opcode != Opcode.SGET_OBJECT) return false
        val field = ref<FieldReference>() ?: return false
        return field.definingClass == flagField.definingClass && field.name == flagField.name
    }

    val readers = mutableListOf<String>()
    lookup.forEachClass { cls ->
        if (cls.methods.any { m -> m.implementation?.instructions?.any { it.readsFlag() } == true }) {
            readers.add(cls.type)
        }
    }

    var hooked = 0
    for (type in readers) {
        val mutableClass = lookup.mutableClassOrNull(type) ?: continue
        for (method in mutableClass.methods) {
            val insns = method.implementation?.instructions ?: continue
            // sget-object flag; invoke get(); move-result-object; check-cast String
            val sites = insns.indices.mapNotNull { idx ->
                if (!insns[idx].readsFlag()) return@mapNotNull null
                val castIdx = (idx + 1..minOf(idx + 4, insns.lastIndex)).firstOrNull { i ->
                    insns[i].opcode == Opcode.CHECK_CAST &&
                        insns[i].ref<TypeReference>()?.type == "Ljava/lang/String;"
                } ?: return@mapNotNull null
                castIdx to (insns[castIdx] as OneRegisterInstruction).registerA
            }
            for ((castIdx, reg) in sites.sortedByDescending { it.first }) {
                method.addInstructions(
                    castIdx + 1,
                    """
                    invoke-static/range {v$reg .. v$reg}, $WRITING_TOOLS_RUNTIME_TYPE->resolveSuggestInstruction(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$reg
                    """.trimIndent(),
                )
                hooked++
            }
        }
    }
    return hooked
}

/** The static field Gboard stores the named flag in: const-string, create call, sput-object. */
private fun ClassDef.findFlagField(flagName: String): FieldReference? {
    for (method in methods) {
        val insns = method.implementation?.instructions?.toList() ?: continue
        val nameIdx = insns.indexOfFirst { it.ref<StringReference>()?.string == flagName }
        if (nameIdx < 0) continue
        return insns.drop(nameIdx + 1).take(6)
            .firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
            ?.ref<FieldReference>()
    }
    return null
}

private data class PromptPanelUiResult(
    val hooked: Boolean,
    val submitMethodName: String,
    val controllerClass: MutableClass?,
)

private fun installGenAiServerPromptHooks(
    lookup: WritingToolsClassLookup,
): Pair<Boolean, WritingToolsByokBindings> {
    val defaults = WritingToolsByokBindings()
    val candidates = lookup.findAllClassesWithString(GENAI_GRPC_CLIENT_LOGGER)
    for (candidate in candidates) {
        val hasPromptBits = candidate.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                (insn.opcode == Opcode.CONST_WIDE_16 ||
                    insn.opcode == Opcode.CONST_WIDE_32 ||
                    insn.opcode == Opcode.CONST_WIDE) &&
                    (insn as? WideLiteralInstruction)?.wideLiteral == PROMPT_REQUEST_BITS
            } == true
        }
        if (!hasPromptBits) continue
        val grpcClientClass = lookup.mutableClassOrNull(candidate.type) ?: continue
        val result = hookGenAiGrpcClientClass(lookup, grpcClientClass)
        if (result.first) {
            return result
        }
    }
    return false to defaults
}

private fun hookGenAiGrpcClientClass(
    lookup: WritingToolsClassLookup,
    grpcClientClass: MutableClass,
): Pair<Boolean, WritingToolsByokBindings> {
    val defaults = WritingToolsByokBindings()
    for (method in grpcClientClass.methods) {
        val insns = method.implementation?.instructions ?: continue
        val bitsIdx = insns.indices.firstOrNull { idx ->
            val insn = insns[idx]
            (insn.opcode == Opcode.CONST_WIDE_16 ||
                insn.opcode == Opcode.CONST_WIDE_32 ||
                insn.opcode == Opcode.CONST_WIDE) &&
                (insn as? WideLiteralInstruction)?.wideLiteral == PROMPT_REQUEST_BITS
        } ?: continue

        val protoType = (bitsIdx + 1..minOf(bitsIdx + 4, insns.lastIndex)).firstNotNullOfOrNull { idx ->
            val insn = insns[idx]
            if (insn.opcode == Opcode.IPUT_WIDE) {
                (insn.ref<FieldReference>())?.definingClass
            } else {
                null
            }
        } ?: continue

        val promptIputIdx = (bitsIdx - 1 downTo maxOf(0, bitsIdx - 28)).firstOrNull { idx ->
            val insn = insns[idx]
            if (insn.opcode != Opcode.IPUT_OBJECT) return@firstOrNull false
            val field = insn.ref<FieldReference>() ?: return@firstOrNull false
            field.definingClass == protoType && field.type == "Ljava/lang/String;"
        } ?: continue
        val promptReg = (insns[promptIputIdx] as? TwoRegisterInstruction)?.registerA ?: continue

        val modelIputIdx = (bitsIdx + 1..minOf(insns.lastIndex, bitsIdx + 28)).firstOrNull { idx ->
            val insn = insns[idx]
            if (insn.opcode != Opcode.IPUT_OBJECT) return@firstOrNull false
            val field = insn.ref<FieldReference>() ?: return@firstOrNull false
            field.definingClass == protoType && field.type == "Ljava/lang/String;"
        } ?: continue
        val modelReg = (insns[modelIputIdx] as? TwoRegisterInstruction)?.registerA ?: continue

        if (promptReg > 255 || modelReg > 255) continue

        val byokBindings = resolveByokBindingsFromPromptMethod(
            lookup,
            grpcClientClass,
            method,
            insns,
            promptIputIdx,
        )

        val promptInsertIdx = findRequireNonNullBefore(insns, promptIputIdx, promptReg) ?: promptIputIdx
        val modelInsertIdx = findRequireNonNullBefore(insns, modelIputIdx, modelReg) ?: modelIputIdx

        // Insert from highest index down so earlier instruction indices stay valid.
        val edits = listOf(
            modelInsertIdx to """
                invoke-static/range {v$modelReg .. v$modelReg}, $WRITING_TOOLS_RUNTIME_TYPE->normalizeServerPromptModel(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$modelReg
            """.trimIndent(),
            promptInsertIdx to """
                invoke-static/range {v$promptReg .. v$promptReg}, $WRITING_TOOLS_RUNTIME_TYPE->prepareServerPrompt(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$promptReg
            """.trimIndent(),
        ).sortedByDescending { it.first }

        for ((insertIdx, smali) in edits) {
            method.addInstructions(insertIdx, smali)
        }

        // Wrap GenAiGrpcClient.c(Context, wyx, EditorInfo, otd) -> ycb so optional BYOK LLM
        // requests short-circuit asynchronously before touching Gboard Server gRPC, while leaving
        // the GBOARD_SERVER path completely untouched when BYOK is disabled.
        if (method.parameterTypes.size == 4 &&
            method.parameterTypes[0].toString() == "Landroid/content/Context;"
        ) {
            val paramsSig = method.parameterTypes.joinToString("") { it.toString() }
            grpcClientClass.wrapInstanceMethod(
                original = method,
                helperName = "rambler\$origPromptRequest",
                wrapperRegisters = 7,
                wrapperBody = """
                    invoke-static/range {p0 .. p4}, $WRITING_TOOLS_RUNTIME_TYPE->maybeExecuteCustomLlmPrompt(Ljava/lang/Object;Landroid/content/Context;Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v0
                    if-eqz v0, :rambler_orig_prompt_req
                    check-cast v0, ${method.returnType}
                    return-object v0
                    :rambler_orig_prompt_req
                    invoke-direct/range {p0 .. p4}, ${grpcClientClass.type}->rambler${'$'}origPromptRequest($paramsSig)${method.returnType}
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
        }
        return true to byokBindings
    }
    return false to defaults
}

private fun resolveByokBindingsFromPromptMethod(
    lookup: WritingToolsClassLookup,
    grpcClientClass: MutableClass,
    method: MutableMethod,
    insns: List<Instruction>,
    promptIputIdx: Int,
): WritingToolsByokBindings {
    val defaults = WritingToolsByokBindings()

    // 1. Fingerprint the text-extractor method on the input message object: ((url) list.get(0)).c() -> String
    val messageTextMethod = (promptIputIdx - 1 downTo maxOf(0, promptIputIdx - 18))
        .firstNotNullOfOrNull { idx ->
            val insn = insns[idx]
            if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                return@firstNotNullOfOrNull null
            }
            val ref = insn.ref<MethodReference>() ?: return@firstNotNullOfOrNull null
            if (ref.parameterTypes.isEmpty() &&
                ref.returnType == "Ljava/lang/String;" &&
                !ref.definingClass.startsWith("Ljava/")
            ) {
                ref.name
            } else {
                null
            }
        } ?: defaults.messageTextMethod

    // 2. Fingerprint the ScheduledListeningExecutorService field (oso.e) and schedule method (ycf.b)
    var executorField = defaults.executorField
    var executorScheduleMethod = defaults.executorScheduleMethod
    for (insn in insns) {
        if (insn.opcode != Opcode.IGET_OBJECT) continue
        val field = insn.ref<FieldReference>() ?: continue
        if (field.definingClass != grpcClientClass.type) continue
        val fieldClass = lookup.classDefOrNull(field.type)
        val schedMethod = fieldClass?.methods?.firstOrNull { m ->
            m.parameterTypes.size == 3 &&
                m.parameterTypes[0].toString() == "Ljava/util/concurrent/Callable;" &&
                m.parameterTypes[1].toString() == "J" &&
                m.parameterTypes[2].toString() == "Ljava/util/concurrent/TimeUnit;"
        }
        if (schedMethod != null) {
            executorField = field.name
            executorScheduleMethod = schedMethod.name
            break
        }
    }

    // 3. Fingerprint ovv.r() -> ovt, ovt.c(ovw), ovt.a() -> ovv, wyx.q(Object) -> wyx
    //    from the empty-input early-return guard near the top of oso.c().
    var responseType: String? = null
    var responseEmptyBuilderMethod = defaults.responseEmptyBuilderMethod
    var builderType: String? = null
    var builderErrorMethod = defaults.builderErrorMethod
    var builderBuildMethod = defaults.builderBuildMethod
    var listType: String? = method.parameterTypes.getOrNull(1)?.toString()
    var listOfMethod = defaults.listOfMethod

    val guardEnd = minOf(promptIputIdx, 45)
    for (idx in 0 until guardEnd) {
        val insn = insns[idx]
        if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) continue
        val ref = insn.ref<MethodReference>() ?: continue
        if (ref.parameterTypes.isEmpty() &&
            !ref.definingClass.startsWith("Ljava/") &&
            ref.returnType.startsWith("L") &&
            ref.returnType != ref.definingClass
        ) {
            val candidateBuilder = lookup.classDefOrNull(ref.returnType)
            val buildMethod = candidateBuilder?.methods?.firstOrNull { m ->
                m.parameterTypes.isEmpty() && m.returnType == ref.definingClass
            }
            if (buildMethod != null) {
                responseType = ref.definingClass
                responseEmptyBuilderMethod = ref.name
                builderType = ref.returnType
                builderBuildMethod = buildMethod.name
                for (j in idx + 1 until minOf(idx + 12, insns.size)) {
                    val follow = insns[j]
                    val followRef = follow.ref<MethodReference>() ?: continue
                    if (followRef.definingClass == builderType &&
                        followRef.returnType == "V" &&
                        followRef.parameterTypes.size == 1 &&
                        followRef.parameterTypes[0].toString().startsWith("L")
                    ) {
                        builderErrorMethod = followRef.name
                    } else if ((follow.opcode == Opcode.INVOKE_STATIC ||
                            follow.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        followRef.parameterTypes.size == 1 &&
                        followRef.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
                        followRef.returnType == listType
                    ) {
                        listOfMethod = followRef.name
                    }
                }
                break
            }
        }
    }

    // 4. Fingerprint ovt.i(String) -> V (the text setter on the response builder) by locating the
    //    String field checked before the " text" missing-property message in ovt.a().
    var builderTextMethod = defaults.builderTextMethod
    if (builderType != null) {
        val builderClass = lookup.classDefOrNull(builderType)
        val buildMethodDef = builderClass?.methods?.firstOrNull { it.name == builderBuildMethod && it.parameterTypes.isEmpty() }
        val buildInsns = buildMethodDef?.implementation?.instructions?.toList()
        var textFieldName: String? = null
        if (buildInsns != null) {
            val textLiteralIdx = buildInsns.indices.firstOrNull { idx ->
                buildInsns[idx].ref<StringReference>()?.string == " text"
            }
            if (textLiteralIdx != null) {
                textFieldName = (textLiteralIdx - 1 downTo maxOf(0, textLiteralIdx - 8))
                    .firstNotNullOfOrNull { idx ->
                        val insn = buildInsns[idx]
                        if (insn.opcode == Opcode.IGET_OBJECT) {
                            val f = insn.ref<FieldReference>()
                            if (f != null && f.definingClass == builderType && f.type == "Ljava/lang/String;") {
                                f.name
                            } else {
                                null
                            }
                        } else {
                            null
                        }
                    }
            }
        }
        if (textFieldName != null && builderClass != null) {
            builderTextMethod = builderClass.methods.firstOrNull { m ->
                m.returnType == "V" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                    m.implementation?.instructions?.any { insn ->
                        insn.opcode == Opcode.IPUT_OBJECT &&
                            insn.ref<FieldReference>()?.name == textFieldName
                    } == true
            }?.name ?: defaults.builderTextMethod
        }
    }

    return WritingToolsByokBindings(
        executorField = executorField,
        executorScheduleMethod = executorScheduleMethod,
        messageTextMethod = messageTextMethod,
        responseClass = descriptorToClassName(responseType) ?: defaults.responseClass,
        responseEmptyBuilderMethod = responseEmptyBuilderMethod,
        builderTextMethod = builderTextMethod,
        builderErrorMethod = builderErrorMethod,
        builderBuildMethod = builderBuildMethod,
        listClass = descriptorToClassName(listType) ?: defaults.listClass,
        listOfMethod = listOfMethod,
    )
}

private fun descriptorToClassName(descriptor: String?): String? {
    if (descriptor == null || !descriptor.startsWith("L") || !descriptor.endsWith(";")) {
        return null
    }
    return descriptor.substring(1, descriptor.length - 1).replace('/', '.')
}

private fun findRequireNonNullBefore(
    insns: List<Instruction>,
    iputIdx: Int,
    targetReg: Int,
): Int? {
    for (idx in (iputIdx - 1) downTo maxOf(0, iputIdx - 10)) {
        val insn = insns[idx]
        if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
            continue
        }
        val ref = insn.ref<MethodReference>() ?: continue
        if (ref.name != "requireNonNull") continue
        val argReg = when (insn) {
            is FiveRegisterInstruction -> insn.registerC
            is RegisterRangeInstruction -> insn.startRegister
            else -> continue
        }
        if (argReg == targetReg) {
            return idx
        }
    }
    return null
}

private fun installDraftRecoveryHooks(lookup: WritingToolsClassLookup): Int {
    var hookedCount = 0
    val matchingTypes = mutableListOf<String>()
    lookup.forEachClass { cls ->
        val callsNativeParse = cls.methods.any { method ->
            method.implementation?.instructions?.any { insn ->
                val ref = insn.ref<MethodReference>()
                ref != null &&
                    ref.definingClass == CONVERSATIONAL_PROMPTER_TYPE &&
                    ref.name == NATIVE_PARSE_DRAFTS_METHOD &&
                    ref.returnType == "[Ljava/lang/String;"
            } == true
        }
        if (callsNativeParse) {
            matchingTypes.add(cls.type)
        }
    }

    for (type in matchingTypes) {
        val mutableClass = lookup.mutableClassOrNull(type) ?: continue
        for (method in mutableClass.methods) {
            val insns = method.implementation?.instructions ?: continue
            val sites = mutableListOf<Triple<Int, Int, Int>>()
            for (idx in 0 until insns.lastIndex) {
                val insn = insns[idx]
                if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
                    continue
                }
                val ref = insn.ref<MethodReference>() ?: continue
                if (ref.definingClass != CONVERSATIONAL_PROMPTER_TYPE ||
                    ref.name != NATIVE_PARSE_DRAFTS_METHOD ||
                    ref.returnType != "[Ljava/lang/String;"
                ) {
                    continue
                }
                val next = insns[idx + 1]
                if (next.opcode != Opcode.MOVE_RESULT_OBJECT) continue
                val rawReg = when (insn) {
                    is FiveRegisterInstruction -> insn.registerC
                    is RegisterRangeInstruction -> insn.startRegister
                    else -> continue
                }
                val arrReg = (next as? OneRegisterInstruction)?.registerA ?: continue
                if (rawReg <= 15 && arrReg <= 15) {
                    sites.add(Triple(idx + 2, rawReg, arrReg))
                }
            }
            for ((insertIdx, rawReg, arrReg) in sites.sortedByDescending { it.first }) {
                method.addInstructions(
                    insertIdx,
                    """
                    invoke-static {v$rawReg, v$arrReg}, $WRITING_TOOLS_RUNTIME_TYPE->recoverParsedDrafts(Ljava/lang/String;[Ljava/lang/String;)[Ljava/lang/String;
                    move-result-object v$arrReg
                    """.trimIndent(),
                )
                hookedCount++
            }
        }
    }
    return hookedCount
}

private fun installPromptPanelUiHooks(lookup: WritingToolsClassLookup): PromptPanelUiResult {
    val controllerType = lookup.findAllClassesWithString(JARVIS_PROMPT_CONTROLLER_LOGGER)
        .firstOrNull { cls ->
            cls.methods.any { m ->
                m.returnType == "V" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                    m.implementation?.instructions?.any { insn ->
                        (insn.ref<StringReference>())?.string == "getGenAiResponseWithUserCommand"
                    } == true
            }
        }?.type ?: return PromptPanelUiResult(false, "m", null)
    val controllerClass = lookup.mutableClassOrNull(controllerType)
        ?: return PromptPanelUiResult(false, "m", null)
    val keyboardClass = lookup.mutableClassOrNull(JARVIS_PROMPT_KEYBOARD_TYPE)
        ?: return PromptPanelUiResult(false, "m", controllerClass)

    // 1. Fingerprint the controller's direct submit method: (Ljava/lang/String;)V containing
    //    "getGenAiResponseWithUserCommand".
    val submitMethodName = controllerClass.methods.firstOrNull { method ->
        method.returnType == "V" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            method.hasString("getGenAiResponseWithUserCommand")
    }?.name ?: "m"

    // 2. Hook JarvisPromptKeyboard's assignment of EditTextOnKeyboard into controllerClass.
    var activateHooked = false
    for (method in keyboardClass.methods) {
        val insns = method.implementation?.instructions ?: continue
        val insertSites = mutableListOf<Triple<Int, Int, Int>>()
        for (idx in insns.indices) {
            val insn = insns[idx]
            if (insn.opcode != Opcode.IPUT_OBJECT) continue
            val field = insn.ref<FieldReference>() ?: continue
            if (field.definingClass != controllerClass.type ||
                field.type != EDIT_TEXT_ON_KEYBOARD_TYPE
            ) {
                continue
            }
            val two = insn as? TwoRegisterInstruction ?: continue
            if (two.registerA <= 15 && two.registerB <= 15) {
                insertSites.add(Triple(idx + 1, two.registerB, two.registerA))
            }
        }
        for ((insertIdx, ctrlReg, editReg) in insertSites.sortedByDescending { it.first }) {
            method.addInstructions(
                insertIdx,
                "invoke-static {v$ctrlReg, v$editReg}, $WRITING_TOOLS_RUNTIME_TYPE->onPromptPanelActivated(Ljava/lang/Object;Landroid/widget/EditText;)V",
            )
            activateHooked = true
        }
    }

    // 3. Hook JarvisPromptPanelController.onClosing()V for clean TextWatcher detachment.
    controllerClass.methods.firstOrNull { method ->
        method.name == "onClosing" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V" &&
            method.implementation != null
    }?.addInstructions(
        0,
        "invoke-static/range {p0 .. p0}, $WRITING_TOOLS_RUNTIME_TYPE->onPromptPanelClosing(Ljava/lang/Object;)V",
    )

    // 4. Hook JarvisPromptPanelController's UI state transition method (Enum, Z, ...)->V
    //    right after assigning the state enum field.
    for (method in controllerClass.methods) {
        if (method.returnType != "V" || method.parameterTypes.size < 2) continue
        if (method.parameterTypes[1].toString() != "Z") continue
        val enumType = method.parameterTypes[0].toString()
        if (!enumType.startsWith("L")) continue
        val isEnum = lookup.superclassOf(enumType) == "Ljava/lang/Enum;"
        if (!isEnum) continue

        val insns = method.implementation?.instructions ?: continue
        val stateWrites = mutableListOf<Triple<Int, Int, Int>>()
        for (idx in insns.indices) {
            val insn = insns[idx]
            if (insn.opcode != Opcode.IPUT_OBJECT) continue
            val field = insn.ref<FieldReference>() ?: continue
            if (field.definingClass == controllerClass.type && field.type == enumType) {
                val two = insn as? TwoRegisterInstruction ?: continue
                if (two.registerB <= 15 && two.registerA <= 15) {
                    stateWrites.add(Triple(idx + 1, two.registerB, two.registerA))
                }
            }
        }
        if (stateWrites.isNotEmpty()) {
            for ((insertIdx, ctrlReg, enumReg) in stateWrites.sortedByDescending { it.first }) {
                method.addInstructions(
                    insertIdx,
                    "invoke-static {v$ctrlReg, v$enumReg}, $WRITING_TOOLS_RUNTIME_TYPE->onPromptPanelStateChanged(Ljava/lang/Object;Ljava/lang/Enum;)V",
                )
            }
            break
        }
    }

    return PromptPanelUiResult(activateHooked, submitMethodName, controllerClass)
}

private fun installMainPanelHooks(
    lookup: WritingToolsClassLookup,
    promptControllerClass: MutableClass?,
): Pair<Boolean, WritingToolsMainPanelBindings> {
    val defaults = WritingToolsMainPanelBindings()
    val adapterType = lookup.findAllClassesWithString(WRITING_TOOLS_STYLES_ADAPTER_LOGGER)
        .firstOrNull { cls ->
            cls.methods.any { m ->
                m.name == "<init>" && m.parameterTypes.any { it.toString() == "Landroid/content/Context;" }
            }
        }?.type ?: return false to defaults
    val panelType = lookup.findAllClassesWithString(WRITING_TOOLS_PANEL_CONTROLLER_LOGGER)
        .firstOrNull { cls ->
            cls.fields.any { it.type == adapterType }
        }?.type ?: return false to defaults

    val adapterClass = lookup.mutableClassOrNull(adapterType) ?: return false to defaults
    val panelClass = lookup.mutableClassOrNull(panelType) ?: return false to defaults

    // 1. Inspect WritingToolsStylesAdapter.<init>
    val ctor = adapterClass.methods.firstOrNull { method ->
        method.name == "<init>" &&
            method.parameterTypes.any { it.toString() == "Landroid/content/Context;" } &&
            method.implementation != null
    } ?: return false to defaults
    val ctorImpl = ctor.implementation ?: return false to defaults
    val ctorInsns = ctorImpl.instructions
    val contextParamIdx = ctor.parameterTypes.indexOfFirst { it.toString() == "Landroid/content/Context;" }
    if (contextParamIdx < 0) return false to defaults
    val callbackParamType = ctor.parameterTypes.firstOrNull()?.toString() ?: return false to defaults

    val adapterCallbackField = ctorInsns.firstNotNullOfOrNull { insn ->
        if (insn.opcode != Opcode.IPUT_OBJECT) return@firstNotNullOfOrNull null
        val field = insn.ref<FieldReference>() ?: return@firstNotNullOfOrNull null
        if (field.definingClass == adapterClass.type && field.type == callbackParamType) {
            field.name
        } else {
            null
        }
    } ?: defaults.adapterCallbackField

    val styleEnumType = ctorInsns.firstNotNullOfOrNull { insn ->
        if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
            return@firstNotNullOfOrNull null
        }
        val ref = insn.ref<MethodReference>() ?: return@firstNotNullOfOrNull null
        if (ref.name == "values" && ref.parameterTypes.isEmpty() && ref.returnType.startsWith("[L")) {
            ref.returnType.substring(1)
        } else {
            null
        }
    } ?: return false to defaults

    // Find the styles list field assigned in both the Smart Reply and normal Writing Tools branches.
    val listWritesByField = linkedMapOf<String, MutableList<Pair<Int, FieldReference>>>()
    ctorInsns.forEachIndexed { idx, insn ->
        if (insn.opcode == Opcode.IPUT_OBJECT) {
            val field = insn.ref<FieldReference>()
            if (field != null && field.definingClass == adapterClass.type && field.type.startsWith("L")) {
                listWritesByField.getOrPut(field.name) { mutableListOf() }.add(idx to field)
            }
        }
    }
    val normalBranchWrite = listWritesByField.values
        .firstOrNull { it.size >= 2 }
        ?.lastOrNull() ?: return false to defaults
    val stylesWriteIdx = normalBranchWrite.first
    val stylesListField = normalBranchWrite.second
    val immutableListType = stylesListField.type
    val stylesWriteInsn = ctorInsns[stylesWriteIdx] as? TwoRegisterInstruction ?: return false to defaults
    val thisReg = stylesWriteInsn.registerB
    val listReg = stylesWriteInsn.registerA
    val ctorInRegs = 1 + ctor.parameterTypes.sumOf { p ->
        val t = p.toString()
        if (t == "J" || t == "D") 2 else 1
    }
    val contextRegNum = (ctorImpl.registerCount - ctorInRegs) + 1 + contextParamIdx
    if (thisReg > 15 || listReg > 15 || contextRegNum > 15) return false to defaults

    val immutableListCopyMethod = lookup.classDefOrNull(immutableListType)?.methods
        ?.firstOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Ljava/util/Collection;" &&
                m.returnType == immutableListType
        }?.name ?: defaults.immutableListCopyMethod

    // 2. Locate adapter methods: B(rco)->ovu, z()->I, H(hts,I)->V, M(I,hts,Z,Z)->V
    val defaultStyleMethod = adapterClass.methods.firstOrNull { method ->
        method.returnType == styleEnumType &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString().startsWith("L") &&
            method.implementation != null
    } ?: return false to defaults
    val triggerInfoType = defaultStyleMethod.parameterTypes[0].toString()

    val selectedPosMethod = adapterClass.methods.firstOrNull { method ->
        method.returnType == "I" &&
            method.parameterTypes.isEmpty() &&
            method.implementation?.instructions?.any { insn ->
                val ref = insn.ref<MethodReference>()
                ref != null &&
                    ref.name == "indexOf" &&
                    ref.parameterTypes.size == 1 &&
                    ref.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
                    ref.returnType == "I"
            } == true
    } ?: return false to defaults

    val bindMethod = adapterClass.methods.firstOrNull { method ->
        !AccessFlags.PRIVATE.isSet(method.accessFlags) &&
            method.returnType == "V" &&
            method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString().startsWith("L") &&
            method.parameterTypes[1].toString() == "I" &&
            method.implementation?.instructions?.any { insn ->
                val ref = insn.ref<MethodReference>()
                ref != null && ref.definingClass == MATERIAL_BUTTON_TYPE && ref.name == "setText"
            } == true
    } ?: return false to defaults
    val holderType = bindMethod.parameterTypes[0].toString()
    val holderButtonField = lookup.classDefOrNull(holderType)?.fields
        ?.firstOrNull { it.type == MATERIAL_BUTTON_TYPE }?.name ?: return false to defaults

    val chipIconMethod = bindMethod.implementation?.instructions?.firstNotNullOfOrNull { insn ->
        if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
            return@firstNotNullOfOrNull null
        }
        val ref = insn.ref<MethodReference>() ?: return@firstNotNullOfOrNull null
        if (ref.definingClass == MATERIAL_BUTTON_TYPE &&
            ref.returnType == "V" &&
            ref.parameterTypes.size == 1 &&
            ref.parameterTypes[0].toString() == "I" &&
            ref.name != "setText"
        ) {
            ref.name
        } else {
            null
        }
    } ?: defaults.chipIconMethod

    val selectMethod = adapterClass.methods.firstOrNull { method ->
        method.returnType == "V" &&
            method.parameterTypes.size == 4 &&
            method.parameterTypes[0].toString() == "I" &&
            method.parameterTypes[1].toString() == holderType &&
            method.parameterTypes[2].toString() == "Z" &&
            method.parameterTypes[3].toString() == "Z" &&
            method.implementation != null
    } ?: return false to defaults

    // 3. Locate WritingToolsPanelInnerControllerV2 (hsn) fields & methods
    val mainAdapterField = panelClass.fields
        .firstOrNull { it.type == adapterClass.type }?.name ?: defaults.mainAdapterField
    val mainTriggerField = panelClass.fields
        .firstOrNull { it.type == triggerInfoType }?.name ?: defaults.mainTriggerField

    val requestStyleMethod = panelClass.methods.firstOrNull { method ->
        method.returnType == "Z" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == styleEnumType &&
            (method.hasString("triggerInfo") || method.hasString("style"))
    } ?: return false to defaults

    val requestInsns = requestStyleMethod.implementation?.instructions ?: return false to defaults
    val firstDelegateGet = requestInsns.firstNotNullOfOrNull { insn ->
        if (insn.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
        val field = insn.ref<FieldReference>() ?: return@firstNotNullOfOrNull null
        if (field.definingClass == panelClass.type) field else null
    }
    val mainDelegateField = firstDelegateGet?.name ?: defaults.mainDelegateField
    val delegateType = firstDelegateGet?.type

    val readPanelFieldsInJ = requestInsns.mapNotNull { insn ->
        if (insn.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
        val field = insn.ref<FieldReference>() ?: return@mapNotNull null
        if (field.definingClass == panelClass.type) field else null
    }
    var mainRequestCtrlField = defaults.mainRequestCtrlField
    var mainRequestCancelMethod = defaults.mainRequestCancelMethod
    for (insn in requestInsns) {
        if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
        val ref = insn.ref<MethodReference>() ?: continue
        if (ref.parameterTypes.isNotEmpty() || ref.returnType != "V") continue
        val matchingField = readPanelFieldsInJ.firstOrNull { f ->
            f.type == ref.definingClass &&
                f.type != delegateType &&
                f.type != triggerInfoType &&
                f.type != styleEnumType
        }
        if (matchingField != null) {
            mainRequestCtrlField = matchingField.name
            mainRequestCancelMethod = ref.name
            break
        }
    }

    val delegateCharSeqCalls = if (delegateType != null) {
        requestInsns.mapNotNull { insn ->
            val ref = insn.ref<MethodReference>() ?: return@mapNotNull null
            if (ref.definingClass == delegateType &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType == "Ljava/lang/CharSequence;"
            ) {
                ref.name
            } else {
                null
            }
        }.distinct()
    } else {
        emptyList()
    }
    val mainDelegateAfterMethod =
        delegateCharSeqCalls.getOrNull(0) ?: defaults.mainDelegateAfterMethod
    val mainDelegateBeforeMethod =
        delegateCharSeqCalls.getOrNull(1) ?: defaults.mainDelegateBeforeMethod

    val mainDeliverMethodObj = panelClass.methods.firstOrNull { method ->
        method.returnType == "V" &&
            method.parameterTypes.size == 3 &&
            method.parameterTypes[0].toString() == "Ljava/util/List;" &&
            method.parameterTypes[1].toString() == "Ljava/lang/CharSequence;" &&
            method.parameterTypes[2].toString() == "Ljava/lang/CharSequence;"
    }
    val mainDeliverMethod = mainDeliverMethodObj?.name ?: defaults.mainDeliverMethod

    val mainErrorMethodName = mainDeliverMethodObj?.implementation?.instructions
        ?.firstNotNullOfOrNull { insn ->
            val ref = insn.ref<MethodReference>() ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == panelClass.type &&
                ref.returnType == "V" &&
                ref.parameterTypes.size == 1 &&
                ref.parameterTypes[0].toString().startsWith("L")
            ) {
                ref.name
            } else {
                null
            }
        } ?: defaults.mainErrorMethod
    val mainErrorMethodObj = panelClass.methods.firstOrNull { it.name == mainErrorMethodName }

    val mainStateMethod = (mainErrorMethodObj ?: mainDeliverMethodObj)?.implementation?.instructions
        ?.firstNotNullOfOrNull { insn ->
            val ref = insn.ref<MethodReference>() ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == panelClass.type &&
                ref.returnType == "V" &&
                ref.parameterTypes.size == 2 &&
                ref.parameterTypes[0].toString() == "I" &&
                ref.parameterTypes[1].toString().startsWith("L")
            ) {
                ref.name
            } else {
                null
            }
        } ?: defaults.mainStateMethod

    val mainModeField = mainErrorMethodObj?.implementation?.instructions
        ?.firstNotNullOfOrNull { insn ->
            if (insn.opcode != Opcode.IGET) return@firstNotNullOfOrNull null
            val field = insn.ref<FieldReference>() ?: return@firstNotNullOfOrNull null
            if (field.definingClass == panelClass.type && field.type == "I") field.name else null
        } ?: defaults.mainModeField

    val promptHandlerClassDef = lookup.findAllClassesWithString(JARVIS_PROMPT_HANDLER_LOGGER)
        .firstOrNull { cls ->
            cls.methods.any { m ->
                m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString() == triggerInfoType &&
                    m.returnType != "V"
            }
        }
    val mainHandlerMethod = if (promptHandlerClassDef != null) {
        panelClass.methods.firstOrNull { m ->
            m.parameterTypes.isEmpty() && m.returnType == promptHandlerClassDef.type
        }?.name ?: defaults.mainHandlerMethod
    } else {
        defaults.mainHandlerMethod
    }
    val promptFetchMethod = promptHandlerClassDef?.methods?.firstOrNull { m ->
        m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == triggerInfoType &&
            m.returnType != "V"
    }?.name ?: defaults.promptFetchMethod

    // Fingerprint TriggerInfo clone/build from panelClass (rco.r(rco) -> rcm; rcm.a() -> rco)
    var promptCloneMethod = defaults.promptCloneMethod
    var triggerBuilderType: String? = null
    var promptBuildMethod = defaults.promptBuildMethod
    for (method in panelClass.methods) {
        val insns = method.implementation?.instructions ?: continue
        val cloneRef = insns.firstNotNullOfOrNull { insn ->
            if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
                return@firstNotNullOfOrNull null
            }
            val ref = insn.ref<MethodReference>() ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == triggerInfoType &&
                ref.parameterTypes.size == 1 &&
                ref.parameterTypes[0].toString() == triggerInfoType &&
                ref.returnType.startsWith("L") &&
                ref.returnType != triggerInfoType
            ) {
                ref
            } else {
                null
            }
        } ?: continue
        promptCloneMethod = cloneRef.name
        triggerBuilderType = cloneRef.returnType
        val buildRef = insns.firstNotNullOfOrNull { insn ->
            val ref = insn.ref<MethodReference>() ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == triggerBuilderType &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType == triggerInfoType
            ) {
                ref
            } else {
                null
            }
        }
        if (buildRef != null) {
            promptBuildMethod = buildRef.name
        }
        break
    }

    // Fingerprint TriggerInfo.Builder instruction setter (rcm.i(Optional)) from iaq.P(String, String)
    var promptSetterMethod = defaults.promptSetterMethod
    if (promptControllerClass != null && triggerBuilderType != null) {
        val builderMethod = promptControllerClass.methods.firstOrNull { m ->
            m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                m.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                m.implementation?.instructions?.any { insn ->
                    insn.ref<MethodReference>()?.definingClass == triggerBuilderType
                } == true
        }
        val setterRef = builderMethod?.implementation?.instructions?.firstNotNullOfOrNull { insn ->
            val ref = insn.ref<MethodReference>() ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == triggerBuilderType &&
                ref.parameterTypes.size == 1 &&
                ref.parameterTypes[0].toString().endsWith("/Optional;")
            ) {
                ref
            } else {
                null
            }
        }
        if (setterRef != null) {
            promptSetterMethod = setterRef.name
        }
    }

    // 4. Install the 6 main-panel bytecode hooks.
    // Hook 1: WritingToolsStylesAdapter.<init> — replace styles ImmutableList in the normal branch.
    ctor.addInstructions(
        stylesWriteIdx,
        """
        invoke-static {v$thisReg, p${contextParamIdx + 1}, v$listReg}, $WRITING_TOOLS_RUNTIME_TYPE->customizeMainPanelStyles(Ljava/lang/Object;Landroid/content/Context;Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v$listReg
        check-cast v$listReg, $immutableListType
        """.trimIndent(),
    )

    // Hook 2: WritingToolsStylesAdapter.B(rco)->ovu — wrap via private helper so D8 register reuse
    //         of p0 inside B cannot corrupt `this` before return.
    adapterClass.wrapInstanceMethod(
        original = defaultStyleMethod,
        helperName = "rambler\$origDefaultStyle",
        wrapperRegisters = 3,
        wrapperBody = """
            invoke-direct {p0, p1}, ${adapterClass.type}->rambler${'$'}origDefaultStyle($triggerInfoType)$styleEnumType
            move-result-object v0
            invoke-static {p0, v0}, $WRITING_TOOLS_RUNTIME_TYPE->normalizeMainPanelDefaultStyle(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, $styleEnumType
            return-object v0
        """.trimIndent(),
    )

    // Hook 3: WritingToolsStylesAdapter.z()->I — return exact saved-prompt position when selected.
    adapterClass.wrapInstanceMethod(
        original = selectedPosMethod,
        helperName = "rambler\$origSelectedPos",
        wrapperRegisters = 2,
        wrapperBody = """
            invoke-static {p0}, $WRITING_TOOLS_RUNTIME_TYPE->getMainPanelSelectedPosition(Ljava/lang/Object;)I
            move-result v0
            if-ltz v0, :rambler_orig_z
            return v0
            :rambler_orig_z
            invoke-direct {p0}, ${adapterClass.type}->rambler${'$'}origSelectedPos()I
            move-result v0
            return v0
        """.trimIndent(),
    )

    // Hook 4: WritingToolsStylesAdapter.H(hts,I)->V — wrap via private helper so D8 reuse of p1
    //         inside H cannot corrupt the ViewHolder before post-bind customization.
    adapterClass.wrapInstanceMethod(
        original = bindMethod,
        helperName = "rambler\$origBindStyleChip",
        wrapperRegisters = 4,
        wrapperBody = """
            invoke-direct {p0, p1, p2}, ${adapterClass.type}->rambler${'$'}origBindStyleChip(${holderType}I)V
            iget-object v0, p1, $holderType->$holderButtonField:$MATERIAL_BUTTON_TYPE
            invoke-static {p0, v0, p2}, $WRITING_TOOLS_RUNTIME_TYPE->onBindMainPanelStyleChip(Ljava/lang/Object;Landroid/view/View;I)V
            return-void
        """.trimIndent(),
    )

    // Hook 5: WritingToolsStylesAdapter.M(I,hts,Z,Z)->V — intercept Manage chip / record clicked slot.
    adapterClass.wrapInstanceMethod(
        original = selectMethod,
        helperName = "rambler\$origSelectStyleChip",
        wrapperRegisters = 6,
        wrapperBody = """
            invoke-static {p0, p1, p3}, $WRITING_TOOLS_RUNTIME_TYPE->onMainPanelBeforeChipSelect(Ljava/lang/Object;IZ)Z
            move-result v0
            if-eqz v0, :rambler_orig_m
            return-void
            :rambler_orig_m
            invoke-direct {p0, p1, p2, p3, p4}, ${adapterClass.type}->rambler${'$'}origSelectStyleChip(I${holderType}ZZ)V
            return-void
        """.trimIndent(),
    )

    // Hook 6: WritingToolsPanelInnerControllerV2.J(ovu)->Z — execute saved prompt in-place.
    requestStyleMethod.addInstructions(
        0,
        """
        invoke-static/range {p0 .. p1}, $WRITING_TOOLS_RUNTIME_TYPE->onMainPanelRequestStyle(Ljava/lang/Object;Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :rambler_orig_j
        const/4 v0, 0x1
        return v0
        :rambler_orig_j
        """.trimIndent(),
    )

    return true to WritingToolsMainPanelBindings(
        immutableListCopyMethod = immutableListCopyMethod,
        chipIconMethod = chipIconMethod,
        adapterCallbackField = adapterCallbackField,
        mainDeliverMethod = mainDeliverMethod,
        mainErrorMethod = mainErrorMethodName,
        mainStateMethod = mainStateMethod,
        mainModeField = mainModeField,
        mainTriggerField = mainTriggerField,
        mainRequestCtrlField = mainRequestCtrlField,
        mainRequestCancelMethod = mainRequestCancelMethod,
        mainHandlerMethod = mainHandlerMethod,
        mainAdapterField = mainAdapterField,
        mainDelegateField = mainDelegateField,
        mainDelegateBeforeMethod = mainDelegateBeforeMethod,
        mainDelegateAfterMethod = mainDelegateAfterMethod,
        promptCloneMethod = promptCloneMethod,
        promptSetterMethod = promptSetterMethod,
        promptBuildMethod = promptBuildMethod,
        promptFetchMethod = promptFetchMethod,
    )
}

/**
 * Moves [original]'s implementation into a private direct helper [helperName] and replaces
 * [original]'s body with [wrapperBody], avoiding any register-reuse or register-width conflicts
 * with D8-compiled method bodies.
 */
private fun MutableClass.wrapInstanceMethod(
    original: MutableMethod,
    helperName: String,
    wrapperRegisters: Int,
    wrapperBody: String,
) {
    val origImpl = requireNotNull(original.implementation) {
        "Cannot wrap abstract method ${original.definingClass}->${original.name}"
    }
    val helper = ImmutableMethod(
        type,
        helperName,
        original.parameters,
        original.returnType,
        AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
        emptySet(),
        emptySet(),
        origImpl,
    ).toMutable()
    val wrapper = ImmutableMethod(
        type,
        original.name,
        original.parameters,
        original.returnType,
        original.accessFlags,
        original.annotations,
        original.hiddenApiRestrictions,
        MutableMethodImplementation(wrapperRegisters),
    ).toMutable()
    wrapper.addInstructions(0, wrapperBody)
    methods.remove(original)
    methods.add(helper)
    methods.add(wrapper)
}

private fun WritingToolsClassLookup.findAllClassesWithString(needle: String): List<ClassDef> {
    val result = mutableListOf<ClassDef>()
    forEachClass { cls ->
        val hit = cls.methods.any { method ->
            method.implementation?.instructions?.any { insn ->
                (insn.ref<StringReference>())?.string == needle
            } == true
        }
        if (hit) {
            result.add(cls)
        }
    }
    return result
}

private fun MutableMethod.hasString(needle: String): Boolean =
    implementation?.instructions?.any { insn ->
        (insn.ref<StringReference>())?.string == needle
    } == true

private inline fun <reified T> Instruction.ref(): T? =
    (this as? ReferenceInstruction)?.reference as? T
