package app.morphe.patches.google.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Restores official Gemini UI and server-capability Mendel/Phenotype flags when running with microG.
 *
 * Real GMS Phenotype denies non-Google signatures and microG's Phenotype service is a stub, so all
 * Mendel flags fall back to compile-time defaults (false). This hooks the centralized Mendel reader
 * (Lgbqe;->a(String, String)Lgbpc;) to return the official boolean singletons for verified Gemini UI
 * and capability flags, preserves the NonPinned ListConversations fallback in Laoem;->g so full
 * conversation history loads even without GMS Phenotype server experiment tokens, and merges
 * Task-mode (Remy Agent) threads from RobinService/ListRemyGoals into the drawer list.
 */
val geminiUiFlagsPatch = bytecodePatch(
    name = "Restore Gemini UI Flags (microG)",
    description = "Restores official Gemini UI and media features (thinking level selector, locked upsell indicators, Chat/Task toggle, @-mention hint, profile avatar, left drawer layout/Customize/Skills, generated GIF/video rendering, conversation history fallback, and Task-mode thread list merge) that default off without GMS Phenotype sync.",
    default = true
) {
    compatibleWith("com.google.android.googlequicksearchbox")
    extendWith(java.util.function.Supplier {
        checkNotNull(VersionHookRegistry::class.java.classLoader.getResourceAsStream("extensions/mendel-flag-overrides.bin")) {
            "Missing Mendel flag override runtime extension"
        }
    })

    execute {
        val profile = VersionHookRegistry.requireProfile(packageMetadata)
        val spec = profile.hooks[HookId.GEMINI_MENDEL_FLAGS] ?: run {
            println("[RestoreGeminiUiFlags] Not configured for ${profile.versionName}; skipping")
            return@execute
        }

        val clazz = getAllClassesWithString(spec.anchorStrings.single()).single()
        check(clazz.type == spec.className) { "Unexpected Mendel reader class: ${clazz.type}" }
        val method = mutableClassDefBy(clazz).methods.single { spec.matches(it) }
        val impl = checkNotNull(method.implementation) { "Mendel reader method has no implementation" }
        check(impl.registerCount in 4..15) { "Unexpected Mendel reader register count: ${impl.registerCount}" }

        val flagValueClass = spec.value("flagValueClass")
        val trueField = spec.value("trueField")
        val falseField = spec.value("falseField")

        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1, p2}, Lapp/geminipatch/extension/MendelFlagOverrides;->getBooleanOverride(Ljava/lang/String;Ljava/lang/String;)I
                move-result v0
                if-ltz v0, :original
                if-eqz v0, :ret_false
                sget-object v0, $flagValueClass->$trueField:$flagValueClass
                return-object v0
                :ret_false
                sget-object v0, $flagValueClass->$falseField:$flagValueClass
                return-object v0
            """,
            ExternalLabel("original", method.getInstruction(0))
        )

        VersionHookRegistry.logHook(
            HookId.GEMINI_MENDEL_FLAGS,
            "Bytecode",
            "SUCCESS",
            "Hooked ${clazz.type}->${method.name}${spec.methodDescriptor} with MendelFlagOverrides"
        )

        val historySpec = profile.hooks[HookId.CONVERSATION_HISTORY_FALLBACK]
        if (historySpec != null && historySpec.enabled) {
            val anchor = historySpec.anchorStrings.single()
            val fetcherClass = getAllClassesWithString(anchor).single()
            check(fetcherClass.type == historySpec.className) {
                "Unexpected ConversationThreadsFetcher class: ${fetcherClass.type}"
            }
            val fetcherMethod = mutableClassDefBy(fetcherClass).methods.single { m ->
                historySpec.matches(m) && (m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == anchor
                } == true)
            }
            val ins = fetcherMethod.instructions.toList()
            var patched = 0
            for ((index, instruction) in ins.withIndex()) {
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                if (instruction.opcode == Opcode.IGET_BOOLEAN &&
                    field.definingClass == fetcherClass.type &&
                    field.name == historySpec.fieldName &&
                    field.type == historySpec.fieldType
                ) {
                    val register = (instruction as OneRegisterInstruction).registerA
                    // Same width (2 code units) as iget-boolean, preserving all code offsets and try ranges.
                    fetcherMethod.replaceInstruction(index, "const/16 v$register, 0x0")
                    patched++
                }
            }
            check(patched == historySpec.expectedMatches) {
                "Expected ${historySpec.expectedMatches} Laoem.h read(s) in ${fetcherClass.type}->${fetcherMethod.name}; found $patched"
            }
            VersionHookRegistry.logHook(
                HookId.CONVERSATION_HISTORY_FALLBACK,
                "Bytecode",
                "SUCCESS",
                "Patched ${fetcherClass.type}->${fetcherMethod.name} (${historySpec.fieldName}) to preserve NonPinned fallback"
            )
        }

        val agentSpec = profile.hooks[HookId.AGENT_TASKS_HISTORY_MERGE]
        if (agentSpec != null && agentSpec.enabled) {
            val anchor = agentSpec.anchorStrings.single()
            val fetcherClass = getAllClassesWithString(anchor).single()
            check(fetcherClass.type == agentSpec.className) {
                "Unexpected ConversationThreadsFetcher class: ${fetcherClass.type}"
            }
            val mergeMethod = mutableClassDefBy(fetcherClass).methods.single { m ->
                agentSpec.matches(m) && (m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == anchor
                } == true)
            }
            val mergeImpl = checkNotNull(mergeMethod.implementation) {
                "Agent tasks merge target has no implementation"
            }
            // Method has 6 object parameters (this + 5 args); require at least 4 local scratch registers v0..v3.
            check(mergeImpl.registerCount >= 10) {
                "Unexpected register count in ${fetcherClass.type}->${mergeMethod.name}: ${mergeImpl.registerCount}"
            }

            fun requireClass(desc: String) =
                checkNotNull(classDefByOrNull(desc)) { "Missing DEX class for AGENT_TASKS_HISTORY_MERGE: $desc" }

            fun requireField(classDesc: String, fieldName: String, expectedType: String? = null) {
                val cls = requireClass(classDesc)
                val field = cls.fields.singleOrNull { it.name == fieldName }
                    ?: error("Missing field $classDesc->$fieldName for AGENT_TASKS_HISTORY_MERGE")
                if (expectedType != null) {
                    check(field.type == expectedType) {
                        "Unexpected type for $classDesc->$fieldName: ${field.type}, expected $expectedType"
                    }
                }
            }

            fun requireMethod(classDesc: String, methodName: String, expectedParams: List<String>, expectedReturn: String? = null) {
                val cls = requireClass(classDesc)
                val matched = cls.methods.any { m ->
                    m.name == methodName &&
                        m.parameterTypes.toList() == expectedParams &&
                        (expectedReturn == null || m.returnType == expectedReturn)
                }
                check(matched) {
                    "Missing method $classDesc->$methodName(${expectedParams.joinToString("")})${expectedReturn ?: "*"} for AGENT_TASKS_HISTORY_MERGE"
                }
            }

            val v = agentSpec.values
            val stateMachineClass = agentSpec.value("stateMachineClass")
            val continuationClass = agentSpec.value("continuationClass")
            val suspendedClass = agentSpec.value("suspendedClass")
            val failureClass = agentSpec.value("failureClass")
            val serviceClass = agentSpec.value("serviceClass")
            val listWithTokenClass = agentSpec.value("listWithTokenClass")
            val pageTokenClass = agentSpec.value("pageTokenClass")
            val goalsResponseClass = agentSpec.value("goalsResponseClass")
            val goalClass = agentSpec.value("goalClass")
            val goalConvRefClass = agentSpec.value("goalConvRefClass")
            val timestampClass = agentSpec.value("timestampClass")
            val protoMessageClass = agentSpec.value("protoMessageClass")
            val protoBuilderClass = agentSpec.value("protoBuilderClass")
            val threadClass = agentSpec.value("threadClass")
            val unreadClass = agentSpec.value("unreadClass")

            requireClass(stateMachineClass)
            requireMethod(continuationClass, agentSpec.value("continuationGetContextMethod"), emptyList())
            requireMethod(continuationClass, agentSpec.value("continuationResumeMethod"), listOf("Ljava/lang/Object;"), "V")
            requireField(suspendedClass, agentSpec.value("suspendedField"), suspendedClass)
            requireField(failureClass, agentSpec.value("failureField"), "Ljava/lang/Throwable;")
            requireMethod(failureClass, "<init>", listOf("Ljava/lang/Throwable;"), "V")
            requireField(fetcherClass.type, agentSpec.value("fetcherServiceField"), serviceClass)
            requireMethod(
                serviceClass,
                agentSpec.value("listRemyGoalsMethod"),
                listOf("I", "Ljava/lang/String;", "I", "Ljava/lang/String;", "Ljava/lang/String;", continuationClass),
                "Ljava/lang/Object;"
            )
            requireField(listWithTokenClass, agentSpec.value("listWithTokenListField"), "Ljava/util/List;")
            requireField(listWithTokenClass, agentSpec.value("listWithTokenTokenField"), pageTokenClass)
            requireMethod(listWithTokenClass, "<init>", listOf("Ljava/util/List;", pageTokenClass), "V")
            requireField(pageTokenClass, agentSpec.value("pageTokenIsPinnedField"), "Z")
            requireField(goalsResponseClass, agentSpec.value("goalsResponseItemsField"))
            requireField(goalsResponseClass, agentSpec.value("goalsResponseNextTokenField"), "Ljava/lang/String;")
            requireField(goalClass, agentSpec.value("goalBitfieldField"), "I")
            requireField(goalClass, agentSpec.value("goalStatusField"), "I")
            requireField(goalClass, agentSpec.value("goalTitleField"), "Ljava/lang/String;")
            requireField(goalClass, agentSpec.value("goalCreatedAtField"), timestampClass)
            requireField(goalClass, agentSpec.value("goalUpdatedAtField"), timestampClass)
            requireField(goalClass, agentSpec.value("goalConvsField"))
            requireField(goalClass, agentSpec.value("goalLastSeenAtField"), timestampClass)
            requireField(goalClass, agentSpec.value("goalPinnedField"), "Z")
            requireField(goalConvRefClass, agentSpec.value("goalConvRefIdField"), "Ljava/lang/String;")
            requireField(timestampClass, agentSpec.value("timestampSecondsField"), "J")
            requireField(timestampClass, agentSpec.value("timestampNanosField"), "I")
            requireMethod(protoMessageClass, agentSpec.value("protoCreateBuilderMethod"), emptyList(), protoBuilderClass)
            requireMethod(protoBuilderClass, agentSpec.value("protoCopyOnWriteMethod"), emptyList(), "V")
            requireMethod(protoBuilderClass, agentSpec.value("protoBuildMethod"), emptyList(), protoMessageClass)
            requireField(protoBuilderClass, agentSpec.value("protoBuilderInstanceField"), protoMessageClass)
            requireField(threadClass, agentSpec.value("threadDefaultInstanceField"), threadClass)
            requireField(threadClass, agentSpec.value("threadBitfieldField"), "I")
            requireField(threadClass, agentSpec.value("threadIdField"), "Ljava/lang/String;")
            requireField(threadClass, agentSpec.value("threadTitleField"), "Ljava/lang/String;")
            requireField(threadClass, agentSpec.value("threadPinnedField"), "Z")
            requireField(threadClass, agentSpec.value("threadTimestampField"), timestampClass)
            requireField(threadClass, agentSpec.value("threadUnreadField"), unreadClass)
            requireField(threadClass, agentSpec.value("threadAgentField"), "Z")
            requireField(threadClass, agentSpec.value("threadStateField"), "I")
            requireField(unreadClass, agentSpec.value("unreadDefaultInstanceField"), unreadClass)
            requireField(unreadClass, agentSpec.value("unreadBitfieldField"), "I")
            requireField(unreadClass, agentSpec.value("unreadCountField"), "J")

            val configMap = linkedMapOf("fetcherClass" to fetcherClass.type)
            v.toSortedMap().forEach { (k, value) -> configMap[k] = value }
            val config = configMap.entries.joinToString("|") { "${it.key}=${it.value}" }
            check(config.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it in "|;=_$/" }) {
                "Unexpected character in AgentTasksMerger config string"
            }

            mergeMethod.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, p5
                    instance-of v1, v0, $stateMachineClass
                    if-nez v1, :original
                    move-object/from16 v1, p0
                    move-object/from16 v2, p2
                    const-string v3, "$config"
                    invoke-static {v1, v2, v0, v3}, Lapp/geminipatch/extension/AgentTasksMerger;->wrapContinuation(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, $continuationClass
                    move-object/from16 p5, v0
                """,
                ExternalLabel("original", mergeMethod.getInstruction(0))
            )

            VersionHookRegistry.logHook(
                HookId.AGENT_TASKS_HISTORY_MERGE,
                "Bytecode",
                "SUCCESS",
                "Hooked ${fetcherClass.type}->${mergeMethod.name} entry with AgentTasksMerger (ListRemyGoals)"
            )
        }
    }
}
