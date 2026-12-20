package dev.jason.gboardpatches.patches.gboard.shared.runtimeabi

import java.io.File
import org.objectweb.asm.ClassReader
import org.objectweb.asm.Opcodes.*
import org.objectweb.asm.Type
import org.objectweb.asm.tree.*
import org.objectweb.asm.tree.analysis.Analyzer
import org.objectweb.asm.tree.analysis.Frame
import org.objectweb.asm.tree.analysis.SourceInterpreter
import org.objectweb.asm.tree.analysis.SourceValue

internal data class CompiledPatchRuntimeCalls(val unregisteredRuntimeReferences: Set<String>, val usedCallIds: Set<RuntimeCallId>)

internal object CompiledPatchRuntimeCallInventory {
    private const val RUNTIME_ABI_PKG = "dev/jason/gboardpatches/patches/gboard/shared/runtimeabi"
    private const val RUNTIME_CALL_ID_OWNER = "$RUNTIME_ABI_PKG/RuntimeCallId"
    private const val RUNTIME_CALL_ID_DESC = "L$RUNTIME_CALL_ID_OWNER;"
    private const val RUNTIME_CALL_EMITTER_OWNER = "$RUNTIME_ABI_PKG/RuntimeCallEmitter"
    private const val SOFT_KEY_FEATURE_OWNER = "dev/jason/gboardpatches/patches/gboard/shared/GboardSoftKeyFamilyFeature"
    private const val SOFT_KEY_COMPOSER_OWNER = "dev/jason/gboardpatches/patches/gboard/shared/GboardSoftKeyFamilyComposerKt"
    private const val SOFT_KEY_EMITTER_NAME = "emitSoftKeyRuntimeCall"
    private const val GESTURE_COMPOSER_OWNER = "dev/jason/gboardpatches/patches/gboard/shared/GboardGestureFamilyComposerKt"
    private const val GESTURE_STAGE_OWNER = "dev/jason/gboardpatches/patches/gboard/shared/GboardGestureFamilyStage"
    private const val GESTURE_EMITTER_NAME = "emitGestureRuntimeCall"
    private const val SB_OWNER = "java/lang/StringBuilder"

    private val runtimeReference = Regex("Ldev/jason/gboardpatches/extension[^;]*;->[A-Za-z0-9_$<>]+\\([A-Za-z0-9_/$;\\[]*\\)[A-Za-z0-9_/$;\\[]+")
    private val callIdsByName = RuntimeCallId.entries.associateBy(RuntimeCallId::name)
    private val DUP_OPCODES = setOf(DUP, DUP_X1, DUP_X2, DUP2, DUP2_X1, DUP2_X2)

    fun read(classesRoot: File): CompiledPatchRuntimeCalls {
        require(classesRoot.isDirectory) { "Compiled patch classes not found: $classesRoot" }
        val classes = classesRoot.walkTopDown().filter { it.isFile && it.extension == "class" }
            .map { ClassNode().also { n -> ClassReader(it.readBytes()).accept(n, ClassReader.SKIP_DEBUG) } }
            .filterNot { it.name.startsWith("$RUNTIME_ABI_PKG/") }.toList()
        val aliases = findRuntimeCallAliases(classes)
        val methods = classes.flatMap { n -> n.methods.filter { it.instructions.size() > 0 }.map { analyzeMethod(n.name, it, aliases) } }
        val summaries = findRuntimeCallFlows(methods)
        fun emitsInventory(owner: String, name: String) = summaries.any { (m, f) -> m.owner == owner && m.name == name && 0 in f.parameterIndices }
        return CompiledPatchRuntimeCalls(
            unregisteredRuntimeReferences = methods.flatMap(AnalyzedMethod::runtimeReferences).toSet(),
            usedCallIds = summaries.values.flatMapTo(linkedSetOf(), RuntimeCallFlow::callIds).apply {
                if (emitsInventory(SOFT_KEY_COMPOSER_OWNER, SOFT_KEY_EMITTER_NAME)) addAll(findInventory(classes, SOFT_KEY_FEATURE_OWNER))
                if (emitsInventory(GESTURE_COMPOSER_OWNER, GESTURE_EMITTER_NAME)) addAll(findInventory(classes, GESTURE_STAGE_OWNER))
            },
        )
    }

    private fun findInventory(classes: List<ClassNode>, owner: String): Set<RuntimeCallId> =
        classes.singleOrNull { it.name == owner }?.methods?.singleOrNull { it.name == "<clinit>" }?.instructions?.asSequence()
            ?.filterIsInstance<FieldInsnNode>()?.filter { it.opcode == GETSTATIC }?.mapNotNull { it.runtimeCallId() }?.toCollection(linkedSetOf()).orEmpty()

    private fun findRuntimeCallAliases(classes: List<ClassNode>): Map<FieldKey, RuntimeCallId> = buildMap {
        classes.forEach { node ->
            node.methods.filter { it.name == "<clinit>" }.forEach { m ->
                var pending: RuntimeCallId? = null
                m.instructions.forEach { insn ->
                    when {
                        insn is LabelNode || insn is LineNumberNode || insn is FrameNode || (insn is InsnNode && insn.opcode == NOP) -> Unit
                        insn is FieldInsnNode && insn.opcode == GETSTATIC -> pending = insn.runtimeCallId()
                        insn is FieldInsnNode && insn.opcode == PUTSTATIC && insn.desc == RUNTIME_CALL_ID_DESC -> {
                            pending?.let { put(FieldKey(insn.owner, insn.name, insn.desc), it) }
                            pending = null
                        }
                        else -> pending = null
                    }
                }
            }
        }
    }

    private fun analyzeMethod(owner: String, method: MethodNode, aliases: Map<FieldKey, RuntimeCallId>): AnalyzedMethod {
        val insns = method.instructions.toArray()
        val frames = Analyzer(SourceInterpreter()).analyze(owner, method)
        val analysis = MethodAnalysis(frames, insns.withIndex().associate { (i, insn) -> insn to i }, parameterByLocalSlot(method), aliases)
        val baseFlow = RuntimeCallFlow()
        val callSites = mutableListOf<CallSite>()
        insns.forEachIndexed { idx, insn ->
            if (insn !is MethodInsnNode) return@forEachIndexed
            val frame = frames[idx] ?: return@forEachIndexed
            val args = invocationArguments(frame, insn.desc)
            if (insn.owner == RUNTIME_CALL_EMITTER_OWNER && insn.name == "invoke" && insn.desc.startsWith("($RUNTIME_CALL_ID_DESC")) {
                args.firstOrNull()?.let { baseFlow.add(analysis.origins(it)) }
            } else {
                callSites += CallSite(MethodKey(insn.owner, insn.name, insn.desc), args.map { analysis.origins(it) })
            }
        }
        return AnalyzedMethod(MethodKey(owner, method.name, method.desc), baseFlow, callSites, findRuntimeReferences(analysis, insns))
    }

    private fun findRuntimeCallFlows(methods: List<AnalyzedMethod>): Map<MethodKey, RuntimeCallFlow> {
        val flows = methods.associate { it.key to it.baseFlow.copy() }.toMutableMap()
        do {
            var changed = false
            methods.forEach { method ->
                val updated = method.baseFlow.copy()
                method.callSites.forEach { cs ->
                    flows[cs.target]?.parameterIndices?.forEach { pi -> cs.argumentOrigins.getOrNull(pi)?.let(updated::add) }
                }
                if (updated != flows.getValue(method.key)) { flows[method.key] = updated; changed = true }
            }
        } while (changed)
        return flows
    }

    private fun invocationArguments(frame: Frame<SourceValue>, desc: String): List<SourceValue> {
        val cnt = Type.getArgumentTypes(desc).size
        val first = frame.stackSize - cnt
        return (0 until cnt).map { frame.getStack(first + it) }
    }

    private fun parameterByLocalSlot(method: MethodNode): Map<Int, Int> = buildMap {
        var slot = if (method.access and ACC_STATIC != 0) 0 else 1
        Type.getArgumentTypes(method.desc).forEachIndexed { i, t -> put(slot, i); slot += t.size }
    }

    private fun findRuntimeReferences(analysis: MethodAnalysis, insns: Array<AbstractInsnNode>): Set<String> {
        val candidates = linkedSetOf<String>()
        insns.forEachIndexed { idx, insn ->
            if (insn is LdcInsnNode && insn.cst is String) candidates += insn.cst as String
            if (insn is MethodInsnNode && insn.owner == SB_OWNER && insn.name == "toString" && insn.desc == "()Ljava/lang/String;") {
                val frame = analysis.frames[idx] ?: return@forEachIndexed
                analysis.builderValue(frame.getStack(frame.stackSize - 1))?.let(candidates::add)
            }
        }
        return candidates.flatMapTo(linkedSetOf()) { runtimeReference.findAll(it).map(MatchResult::value).toList() }
    }

    private fun MethodAnalysis.origins(v: SourceValue): RuntimeCallFlow =
        v.insns.mapNotNull { originFrom(it) }.fold(RuntimeCallFlow(), RuntimeCallFlow::merge)

    private fun MethodAnalysis.originFrom(src: AbstractInsnNode): RuntimeCallFlow? {
        val idx = instructionIndex[src] ?: return null
        return when {
            src is FieldInsnNode && src.opcode == GETSTATIC ->
                (src.runtimeCallId() ?: aliases[FieldKey(src.owner, src.name, src.desc)])?.let { RuntimeCallFlow(linkedSetOf(it)) }
            src is VarInsnNode && src.opcode == ALOAD -> {
                val local = frames[idx]?.getLocal(src.`var`) ?: return null
                if (local.insns.isEmpty()) parameterByLocalSlot[src.`var`]?.let { RuntimeCallFlow(parameterIndices = linkedSetOf(it)) } else origins(local)
            }
            (src is VarInsnNode && src.opcode == ASTORE) || (src is TypeInsnNode && src.opcode == CHECKCAST) || src.opcode in DUP_OPCODES ->
                frames[idx]?.topStackValue()?.let { origins(it) }
            else -> null
        }
    }

    private fun MethodAnalysis.builderValue(v: SourceValue): String? = v.insns.mapNotNull { builderValueFrom(it) }.distinct().singleOrNull()

    private fun MethodAnalysis.builderValueFrom(src: AbstractInsnNode): String? {
        val idx = instructionIndex[src] ?: return null
        return when {
            src is TypeInsnNode && src.opcode == NEW && src.desc == SB_OWNER -> ""
            src is VarInsnNode && src.opcode == ALOAD -> frames[idx]?.getLocal(src.`var`)?.let { builderValue(it) }
            src.opcode in DUP_OPCODES -> frames[idx]?.topStackValue()?.let { builderValue(it) }
            src is MethodInsnNode && src.owner == SB_OWNER && src.name == "append" && src.desc == "(Ljava/lang/String;)Ljava/lang/StringBuilder;" -> {
                val frame = frames[idx] ?: return null
                val prefix = builderValue(frame.getStack(frame.stackSize - 2)) ?: return null
                val suffix = stringValue(frame.getStack(frame.stackSize - 1)) ?: return null
                prefix + suffix
            }
            else -> null
        }
    }

    private fun MethodAnalysis.stringValue(v: SourceValue): String? = v.insns.mapNotNull { stringValueFrom(it) }.distinct().singleOrNull()

    private fun MethodAnalysis.stringValueFrom(src: AbstractInsnNode): String? {
        val idx = instructionIndex[src] ?: return null
        return when {
            src is LdcInsnNode && src.cst is String -> src.cst as String
            src is VarInsnNode && src.opcode == ALOAD -> frames[idx]?.getLocal(src.`var`)?.let { stringValue(it) }
            src is TypeInsnNode && src.opcode == CHECKCAST -> frames[idx]?.topStackValue()?.let { stringValue(it) }
            src is MethodInsnNode && src.owner == SB_OWNER && src.name == "toString" && src.desc == "()Ljava/lang/String;" ->
                frames[idx]?.topStackValue()?.let { builderValue(it) }
            else -> null
        }
    }

    private fun FieldInsnNode.runtimeCallId(): RuntimeCallId? =
        takeIf { it.owner == RUNTIME_CALL_ID_OWNER && it.desc == RUNTIME_CALL_ID_DESC }?.let { callIdsByName[it.name] }

    private fun Frame<SourceValue>.topStackValue(): SourceValue? = takeIf { stackSize > 0 }?.getStack(stackSize - 1)

    private data class FieldKey(val owner: String, val name: String, val descriptor: String)
    private data class MethodKey(val owner: String, val name: String, val descriptor: String)
    private data class CallSite(val target: MethodKey, val argumentOrigins: List<RuntimeCallFlow>)
    private data class AnalyzedMethod(val key: MethodKey, val baseFlow: RuntimeCallFlow, val callSites: List<CallSite>, val runtimeReferences: Set<String>)
    private data class MethodAnalysis(val frames: Array<Frame<SourceValue>?>, val instructionIndex: Map<AbstractInsnNode, Int>, val parameterByLocalSlot: Map<Int, Int>, val aliases: Map<FieldKey, RuntimeCallId>)
    private data class RuntimeCallFlow(val callIds: LinkedHashSet<RuntimeCallId> = linkedSetOf(), val parameterIndices: LinkedHashSet<Int> = linkedSetOf()) {
        fun add(other: RuntimeCallFlow) { callIds += other.callIds; parameterIndices += other.parameterIndices }
        fun merge(other: RuntimeCallFlow): RuntimeCallFlow = apply { add(other) }
        fun copy(): RuntimeCallFlow = RuntimeCallFlow(LinkedHashSet(callIds), LinkedHashSet(parameterIndices))
    }
}
