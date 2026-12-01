package dev.zioyre.ramblercustomendpoint.patches

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.dexbacked.DexBuffer
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import com.android.tools.smali.smali.Smali
import com.android.tools.smali.smali.SmaliOptions
import org.junit.Assert.assertTrue
import java.io.File
import java.nio.file.Files

internal object DexTestSupport {
    /** Assembles smali sources into a real DEX file and loads its classes. */
    fun assemble(vararg smaliSources: String): List<ClassDef> {
        val dir = Files.createTempDirectory("rce-smali").toFile()
        try {
            val files = smaliSources.mapIndexed { i, src ->
                File(dir, "c$i.smali").apply { writeText(src.trimIndent() + "\n") }.absolutePath
            }
            val out = File(dir, "classes.dex")
            val options = SmaliOptions().apply {
                outputDexFile = out.absolutePath
                apiLevel = 26
            }
            check(Smali.assemble(options, files)) { "smali assembly failed" }
            return DexFileFactory.loadDexFile(out, Opcodes.forApi(26)).classes.toList()
        } finally {
            dir.deleteRecursively()
        }
    }

    /** Round-trips a mutated class through DexPool (like Morphe's writer) and re-reads it. */
    fun roundTrip(cls: MutableClass): ClassDef {
        val pool = DexPool(Opcodes.forApi(26))
        pool.internClass(cls)
        val store = MemoryDataStore()
        pool.writeTo(store)
        val dex = DexBackedDexFile(Opcodes.forApi(26), DexBuffer(store.data))
        return dex.classes.single()
    }

    /** Asserts every branch in [cls] lands on an instruction boundary with non-zero offset. */
    fun assertBranchesValid(cls: ClassDef) {
        for (m in cls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            val addr = IntArray(insns.size)
            var a = 0
            val valid = HashSet<Int>()
            for (i in insns.indices) {
                addr[i] = a
                valid += a
                a += insns[i].codeUnits
            }
            for (i in insns.indices) {
                val insn = insns[i] as? OffsetInstruction ?: continue
                assertTrue("${m.name}: zero branch offset", insn.codeOffset != 0)
                assertTrue("${m.name}: branch to non-boundary", (addr[i] + insn.codeOffset) in valid)
            }
        }
    }

    fun Method.signature(): String =
        "$name(${parameterTypes.joinToString("")})$returnType"

    fun Method.instructionDump(): List<String> =
        implementation?.instructions?.map { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference
            insn.opcode.name + (ref?.let { " $it" } ?: "")
        }.orEmpty()

    fun Method.firstInvokedMethod(): MethodReference? =
        implementation?.instructions?.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) {
                (insn as ReferenceInstruction).reference as MethodReference
            } else {
                null
            }
        }
}
