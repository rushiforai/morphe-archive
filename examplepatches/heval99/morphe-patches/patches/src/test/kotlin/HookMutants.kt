import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.junit.jupiter.api.extension.ExtensionContext
import org.junit.jupiter.api.extension.InvocationInterceptor
import org.junit.jupiter.api.extension.ReflectiveInvocationContext
import java.io.File
import java.lang.reflect.InvocationTargetException

/**
 * Does a smoke test notice when a hook is missing or wrong? With `-Pheval.mutants=<seconds per test>` every smoke test runs
 * once as always, and then again on the same patched app with one hook spoiled at a time: the method put back to stock, one
 * inserted piece left out, a constant or a condition of ours turned round. The patches run once; only the assertions are
 * repeated. A spoiled hook the test accepts is a line "SURVIVED" in patches/build/mutants/<Test>.txt: nothing checks it.
 *
 * Off by default and no part of a normal run. A survivor is a lead: some are equal in effect (the settings screen's own code
 * is tested elsewhere). The spoiled app is only what [applyPatches] returns; a test that reads the APK file itself sees the
 * right one.
 */
class HookMutants : InvocationInterceptor {

    override fun interceptTestMethod(
        invocation: InvocationInterceptor.Invocation<Void>,
        context: ReflectiveInvocationContext<java.lang.reflect.Method>,
        extension: ExtensionContext,
    ) {
        val seconds = System.getProperty("heval.mutants")?.toLongOrNull() ?: return invocation.proceed().let {}
        runs.clear()
        recording = true
        invocation.proceed()
        recording = false
        if (runs.isEmpty()) return

        val test = context.target.get()
        val report = File(System.getProperty("heval.mutants.dir"), "${test.javaClass.name}.txt").apply { parentFile.mkdirs() }
        val changed = runs.flatMap { it.changed }.distinctBy { it.name }
        val mutants = changed.flatMap(::mutantsOf).sortedBy { it.label.hashCode() * -1640531527 }
        val end = System.nanoTime() + seconds * 1_000_000_000
        var done = 0
        val lines = mutableListOf<String>()
        fun repeat(mutant: Mutant?): Throwable? {
            next = 0
            spoiled = mutant
            return runCatching { context.executable.invoke(test, *context.arguments.toTypedArray()) }.exceptionOrNull()
                ?.let { (it as? InvocationTargetException)?.targetException ?: it }
        }
        // A test that does not pass a second time says nothing about the mutants.
        repeat(null)?.let { lines += "UNUSABLE the test fails when repeated: ${it.message?.take(300)}" } ?: run {
            for (mutant in mutants) {
                if (System.nanoTime() > end) break
                done++
                val failure = repeat(mutant)
                lines += "${if (failure == null) "SURVIVED" else "caught"} ${mutant.kind} ${mutant.label}" +
                    (failure?.message?.lines()?.first()?.take(160)?.let { " | $it" }.orEmpty())
            }
        }
        spoiled = null
        replaying = false
        report.appendText(
            "# ${context.executable.name}: ${changed.size} changed methods, ${mutants.size} spoiled hooks, $done tried\n" + lines.joinToString("\n", postfix = "\n"),
        )
    }

    enum class Kind { STOCK, WITHOUT, CONSTANT, CONDITION }

    /** One way to spoil the method [name]; [spoil] returns the spoiled method, or null for a method that is left out. */
    internal class Mutant(val kind: Kind, val name: String, val label: String, val spoil: (ChangedMethod) -> Method?)

    internal class Run(val stockApk: File, val patchedApk: File, val stock: List<ClassDef>, val classes: List<ClassDef>, val changed: List<ChangedMethod>)

    internal companion object {
        private val runs = mutableListOf<Run>()
        private var recording = false
        private var replaying = false
        private var next = 0
        private var spoiled: Mutant? = null
            set(value) { field = value; replaying = true }

        fun record(run: () -> Run) {
            if (recording) runs += run()
        }

        /** The next recorded patch run with its hook spoiled, or null while the patches really run. */
        fun replay(onPatchedApk: (File) -> Unit): List<ClassDef>? {
            if (!replaying) return null
            val run = runs[next++]
            onPatchedApk(run.patchedApk)
            StockApk.read(run.stockApk)
            StockMethods.register(run.stock)
            val mutant = spoiled ?: return run.classes.toList()
            val target = run.changed.firstOrNull { it.name == mutant.name } ?: return run.classes.toList()
            val method = mutant.spoil(target)
            return run.classes.map { if (it.type == target.method.definingClass) SpoiledClass(it, target.method, method) else it }
        }

        fun mutantsOf(change: ChangedMethod): List<Mutant> {
            val insns = change.method.instructions()
            val mutants = mutableListOf(Mutant(Kind.STOCK, change.name, change.name) { it.stock })
            fun edited(kind: Kind, at: Int, what: String, edit: MutableMethodImplementation.() -> Unit) {
                mutants += Mutant(kind, change.name, "${change.name} #$at $what") { c ->
                    // Another run of the same test may have changed the method differently.
                    if (c.method.code() != change.method.code()) c.method
                    else SpoiledMethod(c.method, MutableMethodImplementation(c.method.implementation!!).apply(edit))
                }
            }
            val pieces = change.inserted
            // One piece is the whole change, unless stock instructions went as well.
            if (change.stock != null && pieces.size > 1) for (piece in pieces) {
                edited(Kind.WITHOUT, piece.first, piece.joinToString("; ") { insns[it].code() }.take(200)) { piece.reversed().forEach(::removeInstruction) }
            }
            for (i in pieces.flatten()) {
                val insn = insns[i]
                val register = (insn as? OneRegisterInstruction)?.registerA ?: continue
                val value = (insn as? NarrowLiteralInstruction)?.narrowLiteral
                val other = when {
                    value != 0 && value != 1 -> null
                    insn.opcode == Opcode.CONST_4 -> BuilderInstruction11n(Opcode.CONST_4, register, 1 - value)
                    insn.opcode == Opcode.CONST_16 -> BuilderInstruction21s(Opcode.CONST_16, register, 1 - value)
                    else -> null
                }
                if (other != null) edited(Kind.CONSTANT, i, insn.code()) { replaceInstruction(i, other.copyOf()) }
                val opposite = when (insn.opcode) { Opcode.IF_EQZ -> Opcode.IF_NEZ; Opcode.IF_NEZ -> Opcode.IF_EQZ; else -> null }
                if (opposite != null) edited(Kind.CONDITION, i, insn.code()) {
                    replaceInstruction(i, BuilderInstruction21t(opposite, register, (instructions[i] as BuilderInstruction21t).target))
                }
            }
            return mutants
        }

        /** A builder instruction belongs to one method, and a mutant may be built once per patch run. */
        private fun BuilderInstruction.copyOf(): BuilderInstruction = when (this) {
            is BuilderInstruction11n -> BuilderInstruction11n(opcode, registerA, narrowLiteral)
            is BuilderInstruction21s -> BuilderInstruction21s(opcode, registerA, narrowLiteral)
            else -> error("not a constant: $opcode")
        }
    }

    private class SpoiledMethod(private val original: Method, private val code: MethodImplementation) : Method by original {
        override fun getImplementation() = code
        override fun equals(other: Any?) = original == if (other is SpoiledMethod) other.original else other
        override fun hashCode() = original.hashCode()
        override fun toString() = original.toString()
    }

    private class SpoiledClass(private val original: ClassDef, private val method: Method, private val instead: Method?) : ClassDef by original {
        private fun List<Method>.spoil() = mapNotNull { if (it == method) instead else it }
        private val all = original.methods.toList().spoil()
        private val direct = original.directMethods.toList().spoil()
        private val virtual = original.virtualMethods.toList().spoil()
        override fun getMethods() = all
        override fun getDirectMethods() = direct
        override fun getVirtualMethods() = virtual
        override fun equals(other: Any?) = original == if (other is SpoiledClass) other.original else other
        override fun hashCode() = original.hashCode()
        override fun toString() = original.toString()
    }
}
