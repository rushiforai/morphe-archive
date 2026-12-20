package util

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkMerger
import app.morphe.patcher.patch.loadPatchesFromJar
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.io.File
import java.util.zip.ZipFile
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking

/**
 * Development helper: apply the Ultrasurf VPN patch of this bundle to a local
 * .apks bundle and verify that every read of the premium flag was replaced.
 *
 * Run with:
 *   ./gradlew :patches:testPatchUltrasurf --args="<input.apks> [output.apk] [tmpdir]"
 *
 * Without arguments it patches the Ultrasurf 3.3.6 .apks kept next to the
 * repository and checks that no `sget-boolean UltraVpnService.D` instruction
 * remains in the patched dex files.
 */
private const val PREMIUM_FLAG_OWNER = "Lus/ultrasurf/mobile/ultrasurf/UltraVpnService;"
private const val PREMIUM_FLAG_NAME = "D"

fun main(args: Array<String>) {
    val defaultDir = File("C:/Users/Boris/Desktop/Project/TmpFolder")
    val input = File(args.getOrNull(0) ?: defaultDir.resolve("Ultrasurf VPN_3.3.6.apks").path)
    val output = File(args.getOrNull(1) ?: defaultDir.resolve("work/e2e_ultrasurf_patched.apk").path)
    val tmp = File(args.getOrNull(2) ?: defaultDir.resolve("work/e2e-ultrasurf-tmp").path)
    require(input.exists()) { "input not found: $input" }

    // build/libs may still hold older releases; take the most recently built bundle.
    val bundle = File("build/libs").listFiles { file ->
        !file.name.contains("javadoc") && !file.name.contains("sources") && file.name.endsWith(".mpp")
    }!!.maxByOrNull { it.lastModified() }!!
    println("bundle: ${bundle.name}")

    val patches = loadPatchesFromJar(setOf(bundle))
        .filter { patch ->
            patch.compatibility?.any { it.packageName == "us.ultrasurf.mobile.ultrasurf" } == true
        }
    println("Ultrasurf patches loaded: " + patches.map { it.name })
    check(patches.size == 1) { "expected 1 Ultrasurf patch, got ${patches.size}" }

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

    val readsBefore = countPremiumFlagReads(patchInput)
    println("premium flag reads before patching: $readsBefore")
    check(readsBefore > 0) { "no premium flag reads found in the input app" }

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

    val readsAfter = countPremiumFlagReads(output)
    println("premium flag reads after patching: $readsAfter")
    check(readsAfter == 0) { "expected 0 premium flag reads after patching, got $readsAfter" }
    println("E2E OK")
}

/** A bundle (e.g. .apks) has no AndroidManifest.xml at the root of its zip. */
private fun isBundle(file: File): Boolean =
    ZipFile(file).use { zip -> zip.getEntry("AndroidManifest.xml") == null }

/** Count `sget-boolean <owner>->D:Z` instructions in every dex file of an APK. */
private fun countPremiumFlagReads(apk: File): Int {
    val opcodes = Opcodes.getDefault()
    var count = 0
    ZipFile(apk).use { zip ->
        for (entry in zip.entries()) {
            if (!entry.name.matches(Regex("classes\\d*\\.dex"))) continue
            val dex = File.createTempFile("morphe-e2e-", ".dex")
            dex.deleteOnExit()
            zip.getInputStream(entry).use { input -> dex.outputStream().use(input::copyTo) }
            val dexFile = DexFileFactory.loadDexFile(dex, opcodes)
            for (classDef in dexFile.classes) {
                for (method in classDef.methods) {
                    val instructions = method.implementation?.instructions ?: continue
                    for (instruction in instructions) {
                        if (instruction !is ReferenceInstruction) continue
                        val reference = instruction.reference as? FieldReference ?: continue
                        if (instruction.opcode != Opcode.SGET_BOOLEAN) continue
                        if (reference.definingClass == PREMIUM_FLAG_OWNER &&
                            reference.name == PREMIUM_FLAG_NAME &&
                            reference.type == "Z"
                        ) {
                            count++
                        }
                    }
                }
            }
            dex.delete()
        }
    }
    return count
}
