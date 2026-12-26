package app.morphe.patches.antigravity

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal class RuntimeHook(
    val symbols: Map<String, String>,
    private val boot: Method,
    private val index: Int,
    private val registers: List<Int>
) {
    fun install() {
        // 設定の取得と中断・再開は元のままにし、起動ブロックの呼び出しだけを置き換える。
        val args = registers.joinToString { "v$it" }
        mutable(boot).replaceInstruction(index,
            "invoke-static {$args}, Lapp/antigravitypatch/RuntimeBoot;->startAsync($OBJECT$OBJECT$OBJECT$OBJECT)$OBJECT")
    }
}

internal fun resolveRuntime(): RuntimeHook {
    val boot = anchoredMethod("runtime_boot_start") { it.returnType == OBJECT && it.params.size == 1 }
    check(!boot.isStatic)
    val body = boot.code
    val index = body.indices.single { i ->
        if (body[i].opcode != Opcode.INVOKE_VIRTUAL || i < 2 ||
            body[i - 1].opcode != Opcode.CHECK_CAST || body[i - 2].opcode != Opcode.INVOKE_DIRECT) return@single false
        val init = body[i - 2].ref as MethodReference
        val run = body[i].ref as MethodReference
        init.name == "<init>" && init.returnType == "V" && init.params.size == 4 &&
            init.params[0] == run.definingClass && init.params[1].startsWith('L') &&
            init.params[2] == boot.params.single() && init.params[3] == "I" &&
            body[i - 1].ref.toString() == run.definingClass &&
            run.returnType == OBJECT && run.params.size == 2 && run.params[1] == init.params[2]
    }
    val init = body[index - 2].ref as MethodReference
    val block = classDefBy(init.definingClass)
    val runRef = body[index].ref as MethodReference
    val runtime = classDefBy(runRef.definingClass)
    val function = classDefBy(runRef.params.first())
    val continuation = classDefBy(runRef.params.last())
    check(AccessFlags.INTERFACE.isSet(function.accessFlags) && function.type in block.interfaces)
    check(AccessFlags.INTERFACE.isSet(continuation.accessFlags))
    block.constructor(*init.params.toTypedArray())
    val run = runtime.methods.single { it == runRef }.checkedInstance()
    val config = init.params[1]
    val start = runtime.methods.single {
        !it.isStatic && it.signature("V", config) && it.hasString("The engine is closed")
    }.checkedInstance()

    val args = body[index - 2].arguments()
    val call = body[index].arguments()
    check(args.size == 5 && call.size == 3 && args[0] == call[1])
    check((body[index - 1] as OneRegisterInstruction).registerA == call[0])
    check(body.source(index - 2, args[1]) == body.source(index - 2, call[0]))
    val allocation = checkNotNull(body.source(index - 2, args[0]).instruction)
    check(allocation.opcode == Opcode.NEW_INSTANCE && allocation.ref.toString() == block.type)
    check(body.source(index - 2, args[4]).instruction?.intConstant != null)
    val registers = listOf(call[0], args[2], call[1], call[2])
    check(registers.all { it in 0..15 } && registers.distinct().size == 4)

    val scheduler = runtime.schedulerField(run)
    val executor = classDefBy(scheduler.type).executorField()
    val symbols = mapOf(
        "runMethod" to run.name,
        "functionClass" to function.type.binaryName(),
        "continuationClass" to continuation.type.binaryName(),
        "startMethod" to start.name,
        "schedulerField" to scheduler.name,
        "executorField" to executor.name
    ) + block.startGuards(runtime, start)
    return RuntimeHook(symbols, boot, index, registers)
}

/** 起動を飛ばして同じ場所へ進む二つの分岐から、設定の null 判定と Idle 判定を区別する。 */
private fun ClassDef.startGuards(runtime: ClassDef, start: Method): Map<String, String> {
    val (body, call) = methods.filter { it.implementation != null }.flatMap { method ->
        val code = method.code
        code.indices.filter { code[it].opcode == Opcode.INVOKE_VIRTUAL && code[it].ref == start }
            .map { code to it }
    }.single()
    val args = body[call].arguments()
    check(args.size == 2)
    val unit = singleton(body[call + 1], "kotlin.Unit")
    check(body[call + 2].opcode == Opcode.RETURN_OBJECT &&
        (body[call + 2] as OneRegisterInstruction).registerA == (body[call + 1] as OneRegisterInstruction).registerA)

    val offsets = body.runningFold(0) { offset, insn -> offset + insn.codeUnits }
    fun destination(index: Int) = offsets[index] + (body[index] as OffsetInstruction).codeOffset
    val exits = setOf(offsets[call + 1], offsets[call + 3])
    val guards = (0 until call).filter { index ->
        val opcode = body[index].opcode
        (opcode == Opcode.IF_NEZ || opcode == Opcode.IF_EQZ) && destination(index) in exits
    }
    check(guards.map { destination(it) }.distinct().size == 1) { start }
    val hasConfig = guards.single { body[it].opcode == Opcode.IF_NEZ }
    val notIdle = guards.single { body[it].opcode == Opcode.IF_EQZ }
    check(hasConfig < notIdle)
    fun value(index: Int) = checkNotNull(body.source(index, (body[index] as OneRegisterInstruction).registerA).instruction)
    fun runtimeField(read: Instruction): Field {
        check(read.opcode == Opcode.IGET_OBJECT && (read as TwoRegisterInstruction).registerB == args[0])
        return runtime.publicField(read.ref as FieldReference)
    }
    val config = runtimeField(value(hasConfig))
    check(config.type == start.params.single())
    val result = value(notIdle)
    check(result.opcode == Opcode.MOVE_RESULT)
    val comparison = body.indexOf(result) - 1
    val equals = body[comparison]
    check(equals.opcode == Opcode.INVOKE_STATIC && (equals.ref as MethodReference).signature("Z", OBJECT, OBJECT))
    val operands = equals.arguments().map { checkNotNull(body.source(comparison, it).instruction) }
    val state = runtimeField(operands.single { it.opcode == Opcode.IGET_OBJECT })
    val idle = singleton(operands.single { it.opcode == Opcode.SGET_OBJECT }, "Idle")
    val idleType = classDefBy(idle.type)
    check(state.type == idle.type || state.type in idleType.interfaces || state.type == idleType.superclass)
    return mapOf(
        "configField" to config.name,
        "stateField" to state.name,
        "idleClass" to idle.type.binaryName(),
        "idleField" to idle.name,
        "unitClass" to unit.type.binaryName(),
        "unitField" to unit.name
    )
}

private fun singleton(read: Instruction, label: String): Field {
    check(read.opcode == Opcode.SGET_OBJECT)
    val ref = read.ref as FieldReference
    val owner = classDefBy(ref.definingClass)
    val toString = owner.methods.single { it.name == "toString" && it.signature(STRING) }.checkedInstance()
    check(toString.hasString(label)) { label }
    return owner.singletonField().also { check(it == ref) }
}

/** 実行メソッドが読むディスパッチャーを、コンストラクタで供給したオブジェクトまで遡る。 */
private fun ClassDef.schedulerField(run: Method): Field {
    val read = run.code.single { it.opcode == Opcode.IGET_OBJECT && (it.ref as FieldReference).definingClass == type }
    val dispatcher = read.ref as FieldReference
    check((read as TwoRegisterInstruction).registerB == run.locals)
    check(instanceFields.single { it == dispatcher }.type.startsWith('L'))
    val (init, index) = methods.filter { it.name == "<init>" }.flatMap { init ->
        init.code.mapIndexedNotNull { index, insn ->
            if (insn.opcode == Opcode.IPUT_OBJECT && insn.ref == dispatcher) init to index else null
        }
    }.single()
    val body = init.code
    val store = body[index] as TwoRegisterInstruction
    check(store.registerB == init.locals)
    val load = checkNotNull(body.source(index, store.registerA).instruction)
    check(load.opcode == Opcode.IGET_OBJECT)
    val scheduler = classDefBy((load.ref as FieldReference).definingClass)
    check(scheduler.instanceFields.single { it == load.ref }.type in setOf(OBJECT, dispatcher.type))
    val field = publicField(instanceFields.single { it.type == scheduler.type })
    val assignment = body.indices.single { body[it].opcode == Opcode.IPUT_OBJECT && body[it].ref == field }
    val put = body[assignment] as TwoRegisterInstruction
    check(put.registerB == init.locals && body.source(assignment, put.registerA) ==
        body.source(body.indexOf(load), (load as TwoRegisterInstruction).registerB))
    return field
}

private const val THREAD_POOL = "Ljava/util/concurrent/ThreadPoolExecutor;"

private fun ClassDef.executorField(): Field {
    val ref = methods.filter { it.name == "<init>" }.flatMap { init ->
        val body = init.code
        body.mapIndexedNotNull { index, insn ->
            if (insn.opcode != Opcode.IPUT_OBJECT || (insn.ref as FieldReference).definingClass != type)
                return@mapIndexedNotNull null
            val put = insn as TwoRegisterInstruction
            val value = body.source(index, put.registerA).instruction
            if (value?.opcode != Opcode.NEW_INSTANCE || value.ref.toString() != THREAD_POOL) return@mapIndexedNotNull null
            check(body.source(index, put.registerB) == RegisterSource(init.locals))
            insn.ref as FieldReference
        }
    }.single()
    check(ref.type in setOf(OBJECT, THREAD_POOL, "Ljava/util/concurrent/Executor;", "Ljava/util/concurrent/ExecutorService;"))
    return publicField(ref)
}
