package util

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkMerger
import app.morphe.patcher.patch.loadPatchesFromJar
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File
import java.util.zip.ZipFile
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking

/**
 * Development helper: apply the atvTools patches of this bundle to a local
 * atvTools APK and verify the patched dex.
 *
 * Run with:
 *   ./gradlew :patches:testPatchAtvTools --args="<input.apk> [output.apk] [tmpdir]"
 *
 * Without arguments it patches the atvTools 1.3.2 base APK kept next to the
 * repository and checks that:
 *   - the billing state is seeded with the synthetic purchase (constructor
 *     and billing callback),
 *   - the interstitial loader early-returns,
 *   - the native-ad readiness probe is forced to false,
 *   - the liba.so static initializers are disabled.
 *
 * The manifest changes are verified separately with aapt2, e.g.:
 *   aapt2 dump xmltree --file AndroidManifest.xml <output.apk>
 */
private const val PACKAGE_NAME = "dev.vodik7.atvtools"
private const val FAKE_PURCHASE_TOKEN = "local_unlock_token"

fun main(args: Array<String>) {
    val defaultDir = File("C:/Users/Boris/Desktop/Project/TmpFolder")
    val input = File(args.getOrNull(0) ?: defaultDir.resolve("work/orig_install/atvtools_1.3.2.apks").path)
    val output = File(args.getOrNull(1) ?: defaultDir.resolve("work/e2e_atv_patched.apk").path)
    val tmp = File(args.getOrNull(2) ?: defaultDir.resolve("work/e2e-atv-tmp").path)
    require(input.exists()) { "input not found: $input" }

    // build/libs may still hold older releases; take the most recently built bundle.
    val bundle = File("build/libs").listFiles { file ->
        !file.name.contains("javadoc") && !file.name.contains("sources") && file.name.endsWith(".mpp")
    }!!.maxByOrNull { it.lastModified() }!!
    println("bundle: ${bundle.name}")

    val patches = loadPatchesFromJar(setOf(bundle))
        .filter { patch ->
            patch.compatibility?.any { it.packageName == PACKAGE_NAME } == true
        }
    println("atvTools patches loaded: " + patches.map { it.name })
    check(patches.size == 4) { "expected 4 atvTools patches, got ${patches.size}" }

    // The patcher works on a single APK; merge the splits of a bundle first,
    // like Morphe Desktop does before patching.
    tmp.deleteRecursively()
    tmp.mkdirs()
    val patchInput = if (isBundle(input)) {
        val merged = File(tmp, "merged.apk")
        println("merging bundle ${input.name} -> ${merged.name}")
        ApkMerger().merge(input, merged)
        merged
    } else {
        input
    }

    Patcher(PatcherConfig(apkFile = patchInput, temporaryFilesPath = tmp)).use { patcher ->
        patcher += patches.toSet()
        val results = runBlocking { patcher.invoke().toList() }
        for (result in results) {
            val outcome = result.exception?.let { "FAILED: ${it.message}" } ?: "ok"
            println("patch \"${result.patch.name}\": $outcome")
        }
        check(results.all { it.exception == null }) { "patching failed" }
        patcher.writeApk(output)
    }
    println("wrote ${output.absolutePath}")

    verifyPatched(output)
    println("E2E OK")
}

private fun verifyPatched(apk: File) {
    val opcodes = Opcodes.getDefault()
    val classes = mutableListOf<ClassDef>()
    ZipFile(apk).use { zip ->
        for (entry in zip.entries()) {
            if (!entry.name.matches(Regex("classes\\d*\\.dex"))) continue
            val dex = File.createTempFile("morphe-e2e-atv-", ".dex")
            dex.deleteOnExit()
            zip.getInputStream(entry).use { input -> dex.outputStream().use(input::copyTo) }
            val dexFile = DexFileFactory.loadDexFile(dex, opcodes)
            classes += dexFile.classes
            dex.delete()
        }
    }

    val billing = classes.first { it.type == "Lm8/e;" }

    // 1a. The constructor seeds the synthetic purchase instead of the empty list.
    val constructor = billing.methods.first { method ->
        method.name == "<init>" &&
            method.parameterTypes == listOf("Ldev/vodik7/atvtools/App;", "Ljava/util/List;")
    }
    check(constructor.referencesString(FAKE_PURCHASE_TOKEN)) {
        "the m8/e constructor does not seed the synthetic purchase"
    }
    check(!constructor.referencesField("b", "LZ8/w;")) {
        "the m8/e constructor still reads the empty purchase list (Z8/w.b)"
    }
    println("verify: m8/e constructor seeds the synthetic purchase")

    // 1b. The billing callback re-injects it when Play returns empty.
    val billingCallback = billing.methods.first { method ->
        method.name == "e" &&
            method.parameterTypes == listOf("Ljava/util/ArrayList;", "I", "Ljava/util/ArrayList;")
    }
    check(billingCallback.referencesString(FAKE_PURCHASE_TOKEN)) {
        "the m8/e billing callback does not re-inject the synthetic purchase"
    }
    println("verify: m8/e billing callback re-injects the synthetic purchase")

    // 2. The interstitial loader early-returns.
    val mainActivity = classes.first { it.type == "Ldev/vodik7/atvtools/MainActivity;" }
    val interstitial = mainActivity.methods.first { method ->
        method.name == "n" && method.returnType == "V" && method.parameterTypes.isEmpty()
    }
    check(interstitial.firstInstructionOpcode() == Opcode.RETURN_VOID) {
        "the interstitial loader does not early-return"
    }
    println("verify: interstitial loader early-returns")

    // 3. The native-ad readiness probe is forced to false.
    val adHost = classes.first { it.type == "Lr8/d;" }
    val adRenderer = adHost.methods.first { method ->
        method.name == "a" && method.parameterTypes == listOf("I", "Li0/s;")
    }
    val instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction> =
        adRenderer.implementation!!.instructions.toList()
    val probeForced = instructions.zipWithNext().any { pair ->
        val current = pair.first
        val next = pair.second
        current is ReferenceInstruction &&
            current.opcode == Opcode.INVOKE_VIRTUAL &&
            (current.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Li0/s;" && reference.name == "R"
            } == true &&
            next.opcode == Opcode.CONST_4
    }
    check(probeForced) {
        "the native-ad readiness probe is not forced to false"
    }
    println("verify: native-ad readiness probe forced to false")

    // 4. The liba.so static initializers are disabled.
    val libA = extractEntry(apk, "lib/arm64-v8a/liba.so")
    verifyLibaInitDisabled(libA)
    println("verify: liba.so static initializers disabled")
}

private fun extractEntry(apk: File, name: String): ByteArray =
    ZipFile(apk).use { zip ->
        val entry = zip.getEntry(name) ?: error("$name not found in the patched apk")
        zip.getInputStream(entry).use { it.readBytes() }
    }

/** A bundle (e.g. .apks) has no AndroidManifest.xml at the root of its zip. */
private fun isBundle(file: File): Boolean =
    ZipFile(file).use { zip -> zip.getEntry("AndroidManifest.xml") == null }

private fun verifyLibaInitDisabled(bytes: ByteArray) {
    val shoff = readU64(bytes, 0x28).toInt()
    val shentsize = readU16(bytes, 0x3A)
    val shnum = readU16(bytes, 0x3C)
    val shstrndx = readU16(bytes, 0x3E)
    check(shoff > 0 && shentsize >= 64 && shnum > 0 && shstrndx < shnum) {
        "not a 64-bit ELF with sections"
    }
    val strOff = readU64(bytes, shoff + shstrndx * shentsize + 24).toInt()
    var initAddr = -1L
    var initSize = -1L
    val relaSections = mutableListOf<Pair<Long, Long>>()
    for (index in 0 until shnum) {
        val header = shoff + index * shentsize
        val name = readCString(bytes, strOff + readU32(bytes, header).toInt())
        val type = readU32(bytes, header + 4).toLong()
        val addr = readU64(bytes, header + 16)
        val offset = readU64(bytes, header + 24)
        val size = readU64(bytes, header + 32)
        if (name == ".init_array" && initAddr < 0) {
            initAddr = addr
            initSize = size
        } else if (type == 4L && size > 0) {
            relaSections += offset to size
        }
    }
    check(initAddr >= 0 && initSize == 13 * 8L) { "unexpected .init_array" }
    var inRange = 0
    var cleared = 0
    var other = 0
    for ((relaOffset, relaSize) in relaSections) {
        var entry = relaOffset
        val end = relaOffset + relaSize - 24
        while (entry <= end) {
            val roff = readU64(bytes, entry.toInt())
            val rinfo = readU64(bytes, (entry + 8).toInt())
            val radd = readU64(bytes, (entry + 16).toInt())
            if (roff >= initAddr && roff < initAddr + initSize) {
                inRange++
                check(radd == 0L) { "init_array slot $roff still has addend 0x${radd.toString(16)}" }
                when (rinfo and 0xFFFFFFFFL) {
                    0L -> cleared++
                    1027L -> error("init_array slot $roff is still a relative relocation")
                    else -> other++
                }
            }
            entry += 24
        }
    }
    check(inRange == 13 && cleared == 12 && other == 1) {
        "expected 13 init_array relocations (12 cleared, 1 untouched), " +
            "found $inRange/$cleared/$other"
    }
}

private fun readU16(bytes: ByteArray, offset: Int): Int =
    (bytes[offset].toInt() and 0xFF) or (bytes[offset + 1].toInt() shl 8)

private fun readCString(bytes: ByteArray, offset: Int): String {
    var end = offset
    while (end < bytes.size && bytes[end] != 0.toByte()) end++
    return String(bytes, offset, end - offset, Charsets.US_ASCII)
}

private fun readU32(bytes: ByteArray, offset: Int): Long =
    (bytes[offset].toLong() and 0xFF) or
        ((bytes[offset + 1].toLong() and 0xFF) shl 8) or
        ((bytes[offset + 2].toLong() and 0xFF) shl 16) or
        ((bytes[offset + 3].toLong() and 0xFF) shl 24)

private fun readU64(bytes: ByteArray, offset: Int): Long {
    var value = 0L
    for (shift in 0 until 64 step 8) {
        value = value or ((bytes[offset + shift / 8].toLong() and 0xFF) shl shift)
    }
    return value
}

private fun Method.firstInstructionOpcode(): Opcode? =
    implementation?.instructions?.firstOrNull()?.opcode

private fun Method.referencesString(token: String): Boolean =
    implementation?.instructions
        ?.mapNotNull { instruction ->
            (instruction as? ReferenceInstruction)?.reference as? StringReference
        }
        ?.any { it.getString().contains(token) }
        ?: false

private fun Method.referencesField(name: String, definingClass: String): Boolean =
    implementation?.instructions
        ?.mapNotNull { instruction ->
            (instruction as? ReferenceInstruction)?.reference as? FieldReference
        }
        ?.any { it.name == name && it.definingClass == definingClass }
        ?: false