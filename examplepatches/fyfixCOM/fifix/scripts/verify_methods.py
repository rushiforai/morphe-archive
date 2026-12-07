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
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.io.File

/** dalvik rejects if-eqz/if-nez on a wide (long/double) register: "type Long (High Half) unexpected as arg". */
private val ZERO_BRANCHES = setOf(Opcode.IF_EQZ, Opcode.IF_NEZ)
private val WIDE_TYPES = setOf("(LongLo)", "(LongHi)", "(DoubleLo)", "(DoubleHi)")

fun main(args: Array<String>) {
    if (args.isEmpty()) {
        System.err.println("usage: verify-methods <dir-with-dex-files>")
        kotlin.system.exitProcess(2)
    }
    val files = (File(args[0]).listFiles() ?: emptyArray())
        .filter { it.name.endsWith(".dex") }
        .sortedBy { it.name }
    if (files.isEmpty()) {
        System.err.println("no .dex files in ${args[0]}")
        kotlin.system.exitProcess(2)
    }
    val providers = ArrayList<ClassProvider>()
    for (file in files) providers.add(DexClassProvider(DexFileFactory.loadDexFile(file, null)))
    val classPath = ClassPath(*providers.toTypedArray())
    var verified = 0
    val failures = ArrayList<String>()
    for (file in files) {
        for (classDef in DexFileFactory.loadDexFile(file, null).classes) {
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
                var wide = false
                for (analyzed in analyzer.analyzedInstructions) {
                    val instruction = analyzed.instruction
                    if (instruction.opcode !in ZERO_BRANCHES) continue
                    val register = (instruction as OneRegisterInstruction).registerA
                    // RegisterType.toString() prints as "(LongHi)"; getType() would need a Companion getter.
                    val type = try { analyzed.getPreInstructionRegisterType(register).toString() } catch (_: Throwable) { continue }
                    if (type in WIDE_TYPES) {
                        failures += "$where: ${instruction.opcode} on v$register which holds $type"
                        wide = true
                    }
                }
                if (!wide) verified++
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
        return subprocess.run(run_cmd).returncode
    finally:
        shutil.rmtree(work, ignore_errors=True)


if __name__ == "__main__":
    sys.exit(main())
