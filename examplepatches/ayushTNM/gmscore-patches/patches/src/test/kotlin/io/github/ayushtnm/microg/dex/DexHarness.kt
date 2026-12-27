package io.github.ayushtnm.microg.dex

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.dex.NoOpDexVerifier
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchResult
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction12x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction10x
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction11n
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction11x
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction12x
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21s
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction31i
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import io.github.ayushtnm.microg.core.StandardInput
import io.github.ayushtnm.microg.entry.companion
import java.nio.ByteBuffer
import java.nio.file.Files
import java.util.zip.ZipFile
import kotlin.coroutines.Continuation
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/**
 * The standard input decoded directly from the APK (independent of the patcher), and one patcher run of
 * the DEX stage whose written DEX files the tests decode. Both are read once per test JVM.
 */
internal object DexHarness {
    /** The classes of the six input DEX files, by type, with their source DEX. */
    val input: Map<String, Pair<String, ClassDef>> by lazy {
        val classes = LinkedHashMap<String, Pair<String, ClassDef>>()
        ZipFile(StandardInput.apk).use { zip ->
            CodeSites.DEXES.forEach { name ->
                val bytes = zip.getInputStream(zip.getEntry(name)).use { it.readBytes() }
                DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(bytes)).classes.forEach { classDef ->
                    check(classes.put(classDef.type, name to classDef) == null) { "Duplicate input class ${classDef.type}" }
                }
            }
        }
        classes
    }

    /** The read-only view of the input decoded from the APK, which the precondition tests change. */
    val view: CodeObservation by lazy { CodeObservation(input.values.map { it.second }) }

    /** The input method [member] of [type]. */
    fun inputMethod(
        type: String,
        member: String,
    ): Method = input.getValue(type).second.methods.single { memberKey(it) == member }

    /** The code with accounts, before the target SDK edits, which have their own tests. */
    val output: Output by lazy {
        run(
            patch {
                dependsOn(companion)
                execute { check(allowAccounts()) }
            },
        )
    }

    /** The same without accounts. */
    val withoutAccounts: Output by lazy { run(companion) }

    class Output(
        val results: List<PatchResult>,
        /** Output classes by type, with the name of the DEX file that holds each (written or carried over). */
        val classes: Map<String, Pair<String, ClassDef>>,
        /** The names of the DEX files the patcher wrote. */
        val dexNames: List<String>,
    )

    fun run(vararg patches: Patch): Output {
        val work = Files.createTempDirectory("microg-dex-test").toFile()
        try {
            val config = PatcherConfig(StandardInput.apk, work, emptySet(), NoOpDexVerifier, null, "2.9.0", true, null, emptyMap())
            return Patcher(config).use { patcher ->
                patcher += patches.toSet()
                val results = collect(patcher)
                results.forEach { result -> result.exception?.let { throw it } }
                val classes = LinkedHashMap<String, Pair<String, ClassDef>>()
                val names = ArrayList<String>()
                patcher.get().dexFiles.sortedBy { it.name }.forEach { file ->
                    val bytes = file.stream.use { it.readBytes() }
                    names += file.name
                    DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(bytes)).classes.forEach { classDef ->
                        check(classes.put(classDef.type, file.name to classDef) == null) { "Duplicate output class ${classDef.type}" }
                    }
                }
                // The patcher returns only the DEX files it rewrote; every other original DEX file is carried over unchanged.
                CodeSites.DEXES.filter { it !in names }.forEach { name ->
                    input.filterValues { it.first == name }.forEach { (type, source) ->
                        check(classes.put(type, source) == null) { "Duplicate output class $type" }
                    }
                }
                Output(results, classes, names)
            }
        } finally {
            work.deleteRecursively()
        }
    }

    /** Runs the patcher and collects its flow of results to completion, as StandardInput does. */
    private fun collect(patcher: Patcher): List<PatchResult> {
        val onPatchExecuting: (Patch) -> Unit = {}
        val flow = Patcher::class.java.getMethod("invoke", Function1::class.java).invoke(patcher, onPatchExecuting)
        val results = ArrayList<PatchResult>()
        val toList =
            Class.forName("kotlinx.coroutines.flow.FlowKt").getMethod(
                "toList",
                Class.forName("kotlinx.coroutines.flow.Flow"),
                MutableList::class.java,
                Continuation::class.java,
            )
        val block =
            object : (Any?, Continuation<Any?>) -> Any? {
                override fun invoke(
                    scope: Any?,
                    continuation: Continuation<Any?>,
                ): Any? = toList.invoke(null, flow, results, continuation)
            }
        Class.forName("kotlinx.coroutines.BuildersKt")
            .getMethod("runBlocking", CoroutineContext::class.java, Function2::class.java)
            .invoke(null, EmptyCoroutineContext, block)
        return results
    }
}

/** A copy of this view with the classes of [type] replaced by [replacement] (none to delete, two to duplicate). */
internal fun CodeObservation.with(
    type: String,
    vararg replacement: ClassDef,
): CodeObservation = CodeObservation(classes.filter { it.type != type } + replacement)

/** A copy of [classDef] with method [member] edited on a builder copy of its code. */
internal fun edited(
    classDef: ClassDef,
    member: String,
    edit: (MutableMethodImplementation) -> Unit,
): ClassDef = withMethods(classDef) { method ->
    if (memberKey(method) != member) {
        method
    } else {
        val implementation = MutableMethodImplementation(method.implementation!!)
        edit(implementation)
        ImmutableMethod(
            method.definingClass,
            method.name,
            method.parameters,
            method.returnType,
            method.accessFlags,
            method.annotations,
            method.hiddenApiRestrictions,
            implementation,
        )
    }
}

/** A copy of [classDef] with each method mapped by [map]. */
internal fun withMethods(
    classDef: ClassDef,
    map: (Method) -> Method,
): ClassDef = ImmutableClassDef(
    classDef.type,
    classDef.accessFlags,
    classDef.superclass,
    classDef.interfaces,
    classDef.sourceFile,
    classDef.annotations,
    classDef.fields,
    classDef.methods.map(map),
)

/** A copy of this view with method [member] of [type] edited. */
internal fun CodeObservation.edit(
    type: String,
    member: String,
    edit: (MutableMethodImplementation) -> Unit,
): CodeObservation = with(type, edited(classDef(type)!!, member, edit))

/** A fresh builder copy of instruction [index] of [member] of [type] on this view. */
internal fun CodeObservation.copyOf(
    type: String,
    member: String,
    index: Int,
): BuilderInstruction = clone(instructions(method(type, member)!!)[index])

/** A builder copy of a non-branch [instruction]. */
internal fun clone(instruction: Instruction): BuilderInstruction {
    val opcode = instruction.opcode
    return when (instruction) {
        is Instruction10x -> BuilderInstruction10x(opcode)
        is Instruction11n -> BuilderInstruction11n(opcode, instruction.registerA, instruction.narrowLiteral)
        is Instruction11x -> BuilderInstruction11x(opcode, instruction.registerA)
        is Instruction12x -> BuilderInstruction12x(opcode, instruction.registerA, instruction.registerB)
        is Instruction21c -> BuilderInstruction21c(opcode, instruction.registerA, instruction.reference)
        is Instruction21s -> BuilderInstruction21s(opcode, instruction.registerA, instruction.narrowLiteral)
        is Instruction22c -> BuilderInstruction22c(opcode, instruction.registerA, instruction.registerB, instruction.reference)
        is Instruction31i -> BuilderInstruction31i(opcode, instruction.registerA, instruction.narrowLiteral)
        is Instruction35c ->
            BuilderInstruction35c(
                opcode,
                instruction.registerCount,
                instruction.registerC,
                instruction.registerD,
                instruction.registerE,
                instruction.registerF,
                instruction.registerG,
                instruction.reference,
            )
        else -> throw IllegalArgumentException("Unsupported format ${instruction.opcode}")
    }
}
