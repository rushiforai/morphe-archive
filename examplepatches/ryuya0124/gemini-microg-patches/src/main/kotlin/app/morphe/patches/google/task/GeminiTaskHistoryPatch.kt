package app.morphe.patches.google.task

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

val geminiTaskHistoryPatch = bytecodePatch(
    name = "Restore Task conversations in Gemini history",
    description = "Restores recent chats and includes Task conversations in the history drawer.",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox", hook = HookId.GEMINI_TASK_HISTORY))
    extendWith(java.util.function.Supplier {
        checkNotNull(VersionHookRegistry::class.java.classLoader.getResourceAsStream("extensions/gemini-task-history.bin"))
    })
    execute {
        val spec = VersionHookRegistry.target(HookId.GEMINI_TASK_HISTORY, packageMetadata)
        val owner = mutableClassDefBy(classDefBy(requireNotNull(spec.className)))
        val history = owner.methods.single { spec.matches(it) }
        check(history.instructions.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.startsWith(spec.anchorStrings.single()) == true
        })
        // The combined page can return pinned rows only. Use the native two-request
        // path in both the filter builder and the page reader, preserving pagination.
        val combined = "${owner.type}->${spec.value("combinedHistoryField")}:Z"
        val reads = owner.methods.flatMap { method ->
            val instructions = method.instructions.toList()
            instructions.mapIndexedNotNull { index, instruction ->
                if (instruction.opcode != Opcode.IGET_BOOLEAN ||
                    (instruction as ReferenceInstruction).reference.toString() != combined
                ) return@mapIndexedNotNull null
                val register = (instruction as TwoRegisterInstruction).registerA
                val branch = instructions[index + 1]
                check(branch.opcode in setOf(Opcode.IF_EQZ, Opcode.IF_NEZ) &&
                    (branch as OneRegisterInstruction).registerA == register) { "History branch changed" }
                Triple(method, index, register)
            }
        }
        check(reads.size == 2 && reads.count { it.first == history } == 1 &&
            reads.single { it.first == history }.let { history.instructions.toList()[it.second + 1].opcode == Opcode.IF_EQZ }
        ) { "Expected the history request builder and pinned-page branch" }
        for ((method, index, register) in reads) {
            method.replaceInstruction(index, "const/4 v$register, 0x0")
        }
        val caller = owner.methods.single { it.toString() == spec.methodSignatures.single() }
        val sites = caller.instructions.withIndex().filter { (_, instruction) ->
            val target = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode in setOf(Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_VIRTUAL) &&
                target?.toString() == history.toString()
        }
        check(sites.size == spec.expectedMatches)
        val types = history.parameterTypes.map(CharSequence::toString)
        check(types.size in setOf(3, 5) && types.all { it.startsWith("L") } && history.returnType == "Ljava/lang/Object;")
        val values = spec.values.filterKeys { it != "combinedHistoryField" && !it.startsWith("older") }.mapValues { (_, value) ->
            if (value.startsWith("L") && value.endsWith(';')) {
                classDefBy(value)
                value.removePrefix("L").removeSuffix(";").replace('/', '.')
            } else value
        }
        spec.values["olderGoalsAdapter"]?.let { adapterOwner ->
            val adapterClass = mutableClassDefBy(classDefBy(adapterOwner))
            val native = adapterClass.methods.single { it.toString() == spec.value("olderGoalsMethod") }
            val nativeCode = checkNotNull(native.implementation)
            check(nativeCode.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "listRemyGoals"
            })
            val dispatch = nativeCode.instructions.single {
                (it as? ReferenceInstruction)?.reference.toString() == spec.value("olderGoalsDispatch")
            } as RegisterRangeInstruction
            val nativeCall = (dispatch as ReferenceInstruction).reference as MethodReference
            val continuation = types.last()
            val continuationIndex = nativeCall.parameterTypes.indexOf(continuation)
            val singlePage = spec.values["singleGoalsPage"] == "true"
            check(continuationIndex >= 0 && native.parameterTypes.size == (if (singlePage) 2 else 6))
            if (singlePage) {
                check(native.parameterTypes.first().toString() == "I" && spec.value("serviceClass") == adapterOwner)
                val service = owner.fields.single { it.name == spec.value("serviceField") }.type
                check(service == adapterOwner || service in adapterClass.interfaces)
            }
            val continuationRegister = dispatch.startRegister + continuationIndex
            val copies = nativeCode.instructions.filterIsInstance<com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction>()
                .count {
                    it.opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) &&
                        it.registerB == nativeCode.registerCount - 1 && it.registerA == continuationRegister
                }
            check(copies == 1) { "Task RPC continuation copy changed" }
            val bridge = ImmutableMethod(
                adapterOwner, spec.value("goalsMethod"),
                (native.parameterTypes.dropLast(1) + continuation).map {
                    ImmutableMethodParameter(it.toString(), emptySet(), null)
                }, native.returnType, AccessFlags.PUBLIC.value or AccessFlags.SYNTHETIC.value,
                emptySet(), emptySet(), ImmutableMethodImplementation.of(nativeCode)
            )
            check(adapterClass.methods.none { it.name == bridge.name })
            adapterClass.methods.add(MutableMethod(bridge))
        }

        val configuration = (values + mapOf(
            "historyMethod" to history.name,
            "historyParameters" to types.joinToString("|") { it.binaryClassName() },
            "continuationClass" to types.last().binaryClassName()
        )).entries.joinToString(",") { (key, value) -> "$key=$value" }
        val name = "morpheLoadGeminiTaskHistory"
        val parameters = listOf(owner.type) + types
        check(owner.methods.none { it.name == name })
        val helper = MutableMethod(ImmutableMethod(
            owner.type, name, parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
            history.returnType, AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
            emptySet(), emptySet(), ImmutableMethodImplementation(9, emptyList(), emptyList(), emptyList())
        ))
        helper.addInstructions(0, buildString {
            appendLine("const/4 v0, ${types.size}")
            appendLine("new-array v0, v0, [Ljava/lang/Object;")
            for (i in types.indices) {
                appendLine("const/4 v1, $i")
                appendLine("aput-object p${i + 1}, v0, v1")
            }
            appendLine("const-string v1, \"$configuration\"")
            appendLine("invoke-static {p0, v0, v1}, Lapp/geminipatch/extension/GeminiTaskHistory;->load(Ljava/lang/Object;[Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;")
            appendLine("move-result-object v0")
            appendLine("return-object v0")
        })
        owner.methods.add(helper)

        val descriptor = "${owner.type}->$name(${parameters.joinToString("")})${history.returnType}"
        for ((index, instruction) in sites) {
            val call = when (instruction) {
                is RegisterRangeInstruction -> {
                    check(instruction.registerCount == parameters.size)
                    val first = instruction.startRegister
                    val last = first + instruction.registerCount - 1
                    "invoke-static/range {v$first .. v$last}, $descriptor"
                }
                is FiveRegisterInstruction -> {
                    check(instruction.registerCount == parameters.size)
                    val args = listOf(instruction.registerC, instruction.registerD, instruction.registerE,
                        instruction.registerF, instruction.registerG).take(instruction.registerCount)
                    "invoke-static {${args.joinToString { "v$it" }}}, $descriptor"
                }
                else -> error("Unknown Gemini history call form")
            }
            caller.replaceInstruction(index, call)
        }
        VersionHookRegistry.logHook(HookId.GEMINI_TASK_HISTORY, "profile", "native task history merge installed")
    }
}

private fun String.binaryClassName() = removePrefix("L").removeSuffix(";").replace('/', '.')
