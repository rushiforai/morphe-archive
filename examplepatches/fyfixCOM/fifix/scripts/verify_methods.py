#!/usr/bin/env python3
"""Run the dalvik class verifier over a whole APK, MPP or DEX set — before it ever reaches a phone.

    python3 scripts/verify_methods.py patched.apk
    python3 scripts/verify_methods.py patches/build/libs/fifix-0.1.2.mpp

Morphe's patcher proves a method *parses*; it does not prove dalvik will *accept* it. Two bugs shipped that way:

  * a patch fed a constant register where `android.content.Context` was expected  -> VerifyError at startup
  * a patch branched (`if-eqz`) on the callback parameter of a billing helper      -> VerifyError on first call

`MethodAnalyzer` (dexlib2, inside `work/tools/morphe.jar`) propagates register types the way the platform does, so a
type clash shows up here as an AnalysisException. On top of that this script enforces the two rules the analyzer
tracks but does not reject: no `if-eqz/if-nez` on a wide (long/double) register, and no constant flowing into a
reference-only call argument.

Exit code 1 lists every offending method; 0 means every method in the input verifies.
"""
import os
import shutil
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TOOLS = ROOT / "work/tools"
MORPHE_JAR = TOOLS / "morphe.jar"
ANDROID_JAR = TOOLS / "android.jar"
KOTLINC = TOOLS / "kotlinc/lib/kotlin-compiler.jar"
JAVA_HOME = os.environ.get("JAVA_HOME")
JAVA = str(Path(JAVA_HOME) / "bin/java") if JAVA_HOME else "java"

SOURCE = r'''
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.analysis.ClassPath
import com.android.tools.smali.dexlib2.analysis.ClassProvider
import com.android.tools.smali.dexlib2.analysis.DexClassProvider
import com.android.tools.smali.dexlib2.analysis.MethodAnalyzer
import com.android.tools.smali.dexlib2.analysis.RegisterType
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import java.io.File
import java.util.ArrayDeque
import java.util.zip.ZipFile

/** dalvik rejects if-eqz/if-nez on a wide (long/double) register: "type Long (High Half) unexpected as arg". */
private val ZERO_BRANCHES = setOf(Opcode.IF_EQZ, Opcode.IF_NEZ)
private val WIDE_TYPES = setOf("(LongLo)", "(LongHi)", "(DoubleLo)", "(DoubleHi)")
private val INVOKE_OPS = setOf(
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE,
    Opcode.INVOKE_SUPER, Opcode.INVOKE_SUPER_RANGE,
    Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE,
    Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE,
    Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE,
)

private data class TypeNode(val superType: String?, val interfaces: List<String>, val isInterface: Boolean)

private fun loadJarHierarchy(jar: File, graph: MutableMap<String, TypeNode>) {
    ZipFile(jar).use { zip ->
        for (entry in zip.entries()) {
            if (!entry.name.endsWith(".class")) continue
            val dis = DataInputStream(ByteArrayInputStream(zip.getInputStream(entry).readBytes()))
            if (dis.readInt() != 0xCAFEBABE.toInt()) continue
            dis.readUnsignedShort()
            dis.readUnsignedShort()
            val cpCount = dis.readUnsignedShort()
            val utf8 = HashMap<Int, String>()
            val clsIdx = HashMap<Int, Int>()
            var idx = 1
            while (idx < cpCount) {
                when (dis.readUnsignedByte()) {
                    1 -> { val len = dis.readUnsignedShort(); val b = ByteArray(len); dis.readFully(b); utf8[idx] = String(b, Charsets.UTF_8) }
                    3, 4, 9, 10, 11, 12, 17, 18 -> dis.readInt()
                    5, 6 -> { dis.readLong(); idx++ }
                    7 -> clsIdx[idx] = dis.readUnsignedShort()
                    8, 16, 19, 20 -> dis.readUnsignedShort()
                    15 -> { dis.readUnsignedByte(); dis.readUnsignedShort() }
                }
                idx++
            }
            val flags = dis.readUnsignedShort()
            val thisClass = utf8[clsIdx[dis.readUnsignedShort()]] ?: continue
            val superIdx = dis.readUnsignedShort()
            val superName = if (superIdx == 0) null else utf8[clsIdx[superIdx]]?.let { "L$it;" }
            val ifCount = dis.readUnsignedShort()
            val ifs = (0 until ifCount).mapNotNull { utf8[clsIdx[dis.readUnsignedShort()]]?.let { "L$it;" } }
            graph["L$thisClass;"] = TypeNode(superName, ifs, (flags and 0x0200) != 0)
        }
    }
}

private fun isAssignable(actual: String, expected: String, graph: Map<String, TypeNode>): Boolean {
    if (actual == expected || expected == "Ljava/lang/Object;") return true
    if (actual.startsWith("[") && expected.startsWith("[")) {
        val aElem = actual.drop(1)
        val eElem = expected.drop(1)
        if (aElem == eElem) return true
        if ((aElem.startsWith("L") || aElem.startsWith("[")) && (eElem.startsWith("L") || eElem.startsWith("["))) {
            return isAssignable(aElem, eElem, graph)
        }
        return false
    }
    if (actual.startsWith("[")) {
        return expected in setOf("Ljava/lang/Object;", "Ljava/lang/Cloneable;", "Ljava/io/Serializable;")
    }
    if (actual !in graph || expected !in graph) return true
    val queue = ArrayDeque<String>()
    val seen = HashSet<String>()
    queue.add(actual)
    while (queue.isNotEmpty()) {
        val cur = queue.removeFirst()
        if (!seen.add(cur)) continue
        if (cur == expected) return true
        val node = graph[cur] ?: continue
        node.superType?.let { queue.add(it) }
        queue.addAll(node.interfaces)
    }
    return false
}

fun main(args: Array<String>) {
    if (args.isEmpty()) {
        System.err.println("usage: verify-methods <dir-with-dex-files> [android.jar]")
        kotlin.system.exitProcess(2)
    }
    val files = (File(args[0]).listFiles() ?: emptyArray())
        .filter { it.name.endsWith(".dex") }
        .sortedBy { it.name }
    if (files.isEmpty()) {
        System.err.println("no .dex files in ${args[0]}")
        kotlin.system.exitProcess(2)
    }
    val graph = HashMap<String, TypeNode>()
    if (args.size > 1 && File(args[1]).isFile) {
        loadJarHierarchy(File(args[1]), graph)
    }
    val providers = ArrayList<ClassProvider>()
    val dexFiles = files.map { DexFileFactory.loadDexFile(it, null) }
    for (dexFile in dexFiles) {
        providers.add(DexClassProvider(dexFile))
        for (c in dexFile.classes) {
            graph[c.type] = TypeNode(c.superclass, c.interfaces, (c.accessFlags and 0x0200) != 0)
        }
    }
    val classPath = ClassPath(*providers.toTypedArray())
    var verified = 0
    val failures = ArrayList<String>()
    for ((file, dexFile) in files.zip(dexFiles)) {
        for (classDef in dexFile.classes) {
            for (method in classDef.methods) {
                if (method.implementation == null) continue
                val where = "${file.name} ${classDef.type}->${method.name}"
                val analyzer = try {
                    MethodAnalyzer(classPath, method, null, false)
                } catch (error: Throwable) {
                    failures += "$where: analyzer failed: $error"
                    continue
                }
                val exception = analyzer.analysisException
                if (exception != null) {
                    failures += "$where: ${exception.message}"
                    continue
                }
                var bad = false
                for (analyzed in analyzer.analyzedInstructions) {
                    val instruction = analyzed.instruction
                    if (instruction.opcode in ZERO_BRANCHES) {
                        val register = (instruction as OneRegisterInstruction).registerA
                        // RegisterType.toString() prints as "(LongHi)"; getType() would need a Companion getter.
                        val type = try { analyzed.getPreInstructionRegisterType(register).toString() } catch (_: Throwable) { continue }
                        if (type in WIDE_TYPES) {
                            failures += "$where: ${instruction.opcode} on v$register which holds $type"
                            bad = true
                        }
                        continue
                    }
                    if (instruction.opcode !in INVOKE_OPS) continue
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val isStatic = instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE
                    val expected = ArrayList<String>()
                    if (!isStatic) expected += ref.definingClass
                    for (pt in ref.parameterTypes) {
                        val s = pt.toString()
                        expected += s
                        if (s == "J" || s == "D") expected += s
                    }
                    val regs = when (instruction) {
                        is FiveRegisterInstruction -> listOf(
                            instruction.registerC, instruction.registerD, instruction.registerE,
                            instruction.registerF, instruction.registerG
                        ).take(instruction.registerCount)
                        is RegisterRangeInstruction -> (0 until instruction.registerCount).map { instruction.startRegister + it }
                        else -> emptyList()
                    }
                    for ((i, reg) in regs.withIndex()) {
                        val exp = expected.getOrNull(i) ?: continue
                        if (!exp.startsWith("L") && !exp.startsWith("[")) continue
                        if (ref.name == "<init>" && i == 0) continue
                        val rt = try { analyzed.getPreInstructionRegisterType(reg) } catch (_: Throwable) { continue }
                        val cat = rt.category
                        if (cat == RegisterType.NULL || cat == RegisterType.UNKNOWN) continue
                        if (cat != RegisterType.REFERENCE) {
                            failures += "$where: arg#$i v$reg=$rt passed for $exp in ${ref.definingClass}->${ref.name}"
                            bad = true
                            continue
                        }
                        val act = rt.type?.type ?: continue
                        if (act.startsWith("U") || act == "Ljava/lang/Object;") continue
                        if (!isAssignable(act, exp, graph)) {
                            val expIsIf = graph[exp]?.isInterface == true
                            if (!expIsIf || ref.definingClass.startsWith("Lapp/fifix/") || classDef.type.startsWith("Lapp/fifix/")) {
                                failures += "$where: arg#$i v$reg=$act not assignable to $exp in ${ref.definingClass}->${ref.name}"
                                bad = true
                            }
                        }
                    }
                }
                if (!bad) verified++
            }
        }
    }
    for (failure in failures.take(50)) println("FAIL $failure")
    if (failures.size > 50) println("... ${failures.size - 50} more")
    println("verify-methods: $verified method(s) verified, ${failures.size} failed")
    if (failures.isNotEmpty()) kotlin.system.exitProcess(1)
}
'''


def extract_dex(source: Path, into: Path) -> None:
    if source.is_dir():
        for path in sorted(source.glob("*.dex")):
            shutil.copy(path, into / path.name)
        return
    with zipfile.ZipFile(source) as zip_file:
        names = [n for n in zip_file.namelist() if n.endswith(".dex") and "/" not in n]
        if not names:
            raise SystemExit(f"{source.name}: no classes*.dex at the archive root")
        for name in names:
            with zip_file.open(name) as src, open(into / name, "wb") as dst:
                shutil.copyfileobj(src, dst)


def main() -> int:
    if len(sys.argv) != 2:
        raise SystemExit(__doc__)
    source = Path(sys.argv[1]).resolve()
    if not source.exists():
        raise SystemExit(f"{source} does not exist")
    if not MORPHE_JAR.is_file():
        raise SystemExit("work/tools/morphe.jar is missing; run python3 scripts/build.py once")
    work = Path(tempfile.mkdtemp(prefix="fifix-verify-"))
    try:
        dex_dir = work / "dex"
        dex_dir.mkdir()
        extract_dex(source, dex_dir)
        kotlin_src = work / "VerifyMethods.kt"
        kotlin_src.write_text(SOURCE, encoding="utf-8")
        classes = work / "classes"
        compile_cmd = [JAVA, "-Xmx512m", "-jar", str(KOTLINC), "-no-stdlib", "-no-reflect",
                       "-cp", str(MORPHE_JAR), str(kotlin_src), "-d", str(classes)]
        subprocess.run(compile_cmd, check=True, env={**os.environ, "JAVA_OPTS": "-Xmx512m"})
        run_cmd = [JAVA, "-Xmx1300m", "-cp", f"{classes}{os.pathsep}{MORPHE_JAR}", "VerifyMethodsKt", str(dex_dir)]
        if ANDROID_JAR.is_file():
            run_cmd.append(str(ANDROID_JAR))
        return subprocess.run(run_cmd).returncode
    finally:
        shutil.rmtree(work, ignore_errors=True)


if __name__ == "__main__":
    sys.exit(main())
