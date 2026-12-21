package util

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkMerger
import app.morphe.patcher.patch.loadPatchesFromJar
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File
import java.util.zip.ZipFile
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking

/**
 * Development helper: apply the Kai VPN patches of this bundle to a local
 * .apks bundle and verify the patched dex.
 *
 * Run with:
 *   ./gradlew :patches:testPatchKaiVpn --args="<input.apks> [output.apk] [tmpdir]"
 *
 * Without arguments it patches the Kai VPN 26.10.3 .apks kept next to the
 * repository and checks that:
 *   - the PairIP license check and the time-limit check early-return,
 *   - MainApp.onCreate jumps over the Firebase/FCM block,
 *   - the lucky-wheel card is set to GONE in the binding constructor,
 *   - the rating dialog method no longer computes RUN_COUNT % 3.
 */
private const val PACKAGE_NAME = "com.virtupn.kai"

fun main(args: Array<String>) {
    val defaultDir = File("C:/Users/Boris/Desktop/Project/TmpFolder")
    val input = File(args.getOrNull(0) ?: defaultDir.resolve("Kai VPN_26.10.3.apks").path)
    val output = File(args.getOrNull(1) ?: defaultDir.resolve("work/e2e_kaivpn_patched.apk").path)
    val tmp = File(args.getOrNull(2) ?: defaultDir.resolve("work/e2e-kaivpn-tmp").path)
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
    println("Kai VPN patches loaded: " + patches.map { it.name })
    check(patches.size == 4) { "expected 4 Kai VPN patches, got ${patches.size}" }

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

/** A bundle (e.g. .apks) has no AndroidManifest.xml at the root of its zip. */
private fun isBundle(file: File): Boolean =
    ZipFile(file).use { zip -> zip.getEntry("AndroidManifest.xml") == null }

private fun verifyPatched(apk: File) {
    val opcodes = Opcodes.getDefault()
    val classes = mutableListOf<ClassDef>()
    ZipFile(apk).use { zip ->
        for (entry in zip.entries()) {
            if (!entry.name.matches(Regex("classes\\d*\\.dex"))) continue
            val dex = File.createTempFile("morphe-e2e-kaivpn-", ".dex")
            dex.deleteOnExit()
            zip.getInputStream(entry).use { input -> dex.outputStream().use(input::copyTo) }
            val dexFile = DexFileFactory.loadDexFile(dex, opcodes)
            classes += dexFile.classes
            dex.delete()
        }
    }

    // 1. PairIP license check early-returns.
    val licenseClient = classes.first { it.type == "Lcom/pairip/licensecheck/LicenseClient;" }
    val checkLicense = licenseClient.methods.first { it.name == "checkLicense" }
    check(checkLicense.firstInstructionOpcode() == Opcode.RETURN_VOID) {
        "LicenseClient.checkLicense does not early-return"
    }
    println("verify: LicenseClient.checkLicense early-returns")

    // 2. The time-limit check early-returns (static void no-arg method with
    //    the "sys" string + currentTimeMillis + stopVService).
    val timeCheck = classes.asSequence()
        .flatMap { classDef -> classDef.methods.asSequence().map { classDef to it } }
        .firstOrNull { (_, method) ->
            (method.accessFlags and AccessFlags.STATIC.value) != 0 &&
                method.returnType == "V" && method.parameterTypes.isEmpty() &&
                method.stringConstants().contains("sys") &&
                method.referencesName("currentTimeMillis", "Ljava/lang/System;") &&
                method.referencesName("stopVService", null)
        }?.second
        ?: error("time-limit check method not found")
    check(timeCheck.firstInstructionOpcode() == Opcode.RETURN_VOID) {
        "time-limit check does not early-return"
    }
    println("verify: time-limit check early-returns (${timeCheck.name})")

    // 3. MainApp.onCreate jumps over the Firebase/FCM block.
    val mainApp = classes.first { it.type == "Larrow/spaces/app/MainApp;" }
    val onCreate = mainApp.methods.first { it.name == "onCreate" }
    check(onCreate.opcodes().any { it == Opcode.GOTO || it == Opcode.GOTO_16 || it == Opcode.GOTO_32 }) {
        "MainApp.onCreate has no goto (Firebase/FCM block not skipped)"
    }
    println("verify: MainApp.onCreate skips the Firebase/FCM block")

    // 4. The binding constructor sets the lucky-wheel card to GONE.
    val bindingClass = classes.first { classDef ->
        classDef.methods.any { method ->
            method.name == "<init>" &&
                method.parameterTypes.contains("Lrubikstudio/library/LuckyWheelView;")
        }
    }
    val bindingInit = bindingClass.methods.first { method ->
        method.name == "<init>" &&
            method.parameterTypes.contains("Lrubikstudio/library/LuckyWheelView;")
    }
    check(bindingInit.referencesName("setVisibility", "Landroid/view/View;")) {
        "binding constructor does not call setVisibility (wheel card not hidden)"
    }
    println("verify: lucky-wheel card hidden in ${bindingClass.type}")

    // 5. The rating dialog method no longer computes RUN_COUNT % 3.
    val ratingMethod = classes.asSequence()
        .flatMap { classDef -> classDef.methods.asSequence().map { classDef to it } }
        .firstOrNull { (_, method) ->
            val strings = method.stringConstants()
            "RUN_COUNT" in strings && "RATED" in strings
        }?.second
        ?: error("rating dialog method not found")
    check(ratingMethod.opcodes().none {
        it == Opcode.REM_INT || it == Opcode.REM_INT_LIT8 || it == Opcode.REM_INT_LIT16 ||
            it == Opcode.REM_LONG
    }) {
        "rating dialog method still computes a remainder"
    }
    println("verify: rating dialog disabled (${ratingMethod.name})")
}

private fun Method.firstInstructionOpcode(): Opcode? =
    implementation?.instructions?.firstOrNull()?.opcode

private fun Method.opcodes(): List<Opcode> =
    implementation?.instructions?.map { it.opcode } ?: emptyList()

private fun Method.stringConstants(): List<String> =
    implementation?.instructions
        ?.mapNotNull { instruction ->
            (instruction as? ReferenceInstruction)?.reference as? StringReference
        }
        ?.map { it.getString() }
        ?: emptyList()

private fun Method.referencesName(name: String, definingClass: String?): Boolean =
    implementation?.instructions
        ?.mapNotNull { instruction ->
            (instruction as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
        }
        ?.any { it.name == name && (definingClass == null || it.definingClass == definingClass) }
        ?: false
