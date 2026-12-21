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
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File
import java.util.zip.ZipFile
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking

/**
 * Development helper: apply the Lj Video Downloader patches of this bundle to
 * a local .apks bundle and verify the patched dex.
 *
 * Run with:
 *   ./gradlew :patches:testPatchLjDownloader --args="<input.apks> [output.apk] [tmpdir]"
 *
 * Without arguments it patches the Lj Video Downloader 1.1.79 .apks kept next
 * to the repository and checks that:
 *   - the download-start interstitial loader early-returns,
 *   - the banner loader hides the ad view instead of loading it,
 *   - MainActivity.onCreate jumps over the AppLovin initialization block,
 *   - App.onCreate disables the Crashlytics collection flag.
 *
 * The manifest and layout changes are verified separately with aapt2, e.g.:
 *   aapt2 dump xmltree --file AndroidManifest.xml <output.apk>
 */
private const val PACKAGE_NAME = "com.leavjenn.m3u8downloader"

fun main(args: Array<String>) {
    val defaultDir = File("C:/Users/Boris/Desktop/Project/Lj")
    val input = File(args.getOrNull(0) ?: defaultDir.resolve("Lj 影片下載器_1.1.79.apks").path)
    val output = File(args.getOrNull(1) ?: defaultDir.resolve("work/e2e_lj_patched.apk").path)
    val tmp = File(args.getOrNull(2) ?: defaultDir.resolve("work/e2e-lj-tmp").path)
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
    println("Lj Video Downloader patches loaded: " + patches.map { it.name })
    check(patches.size == 2) { "expected 2 Lj Video Downloader patches, got ${patches.size}" }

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
            val dex = File.createTempFile("morphe-e2e-lj-", ".dex")
            dex.deleteOnExit()
            zip.getInputStream(entry).use { input -> dex.outputStream().use(input::copyTo) }
            val dexFile = DexFileFactory.loadDexFile(dex, opcodes)
            classes += dexFile.classes
            dex.delete()
        }
    }

    // 1. The download-start interstitial loader early-returns.
    val mainActivity = classes.first { it.type == "Lcom/leavjenn/m3u8downloader/MainActivity;" }
    val interstitialLoader = mainActivity.methods.first { method ->
        method.returnType == "V" &&
            method.parameterTypes.isEmpty() &&
            method.referencesMethod("<init>", "Lcom/applovin/mediation/ads/MaxInterstitialAd;")
    }
    check(interstitialLoader.firstInstructionOpcode() == Opcode.RETURN_VOID) {
        "the interstitial loader does not early-return"
    }
    println("verify: interstitial loader early-returns (${interstitialLoader.name})")

    // 2. The banner loader hides the ad view instead of loading it.
    val bannerLoader = classes.asSequence()
        .flatMap { classDef -> classDef.methods.asSequence().map { classDef to it } }
        .firstOrNull { (_, method) ->
            (method.accessFlags and AccessFlags.STATIC.value) != 0 &&
                method.returnType == "V" &&
                method.parameterTypes == listOf("Lcom/applovin/mediation/ads/MaxAdView;") &&
                method.referencesMethod("loadAd", "Lcom/applovin/mediation/ads/MaxAdView;")
        }?.second
        ?: error("banner loader method not found")
    check(bannerLoader.firstInstructionOpcode() == Opcode.CONST_16) {
        "the banner loader does not start with the GONE constant"
    }
    check(bannerLoader.referencesMethod("setVisibility", "Landroid/view/View;")) {
        "the banner loader does not hide the ad view"
    }
    println("verify: banner loader hides the ad view (${bannerLoader.name})")

    // 3. MainActivity.onCreate jumps over the AppLovin initialization block.
    val onCreate = mainActivity.methods.first { it.name == "onCreate" }
    check(onCreate.opcodes().any { it == Opcode.GOTO || it == Opcode.GOTO_16 || it == Opcode.GOTO_32 }) {
        "MainActivity.onCreate has no goto (AppLovin block not skipped)"
    }
    println("verify: MainActivity.onCreate skips the AppLovin initialization block")

    // 4. App.onCreate disables the Crashlytics collection flag.
    val app = classes.first { it.type == "Lcom/leavjenn/m3u8downloader/App;" }
    val appOnCreate = app.methods.first { it.name == "onCreate" }
    check(appOnCreate.referencesField("FALSE", "Ljava/lang/Boolean;")) {
        "App.onCreate does not read Boolean.FALSE"
    }
    check(!appOnCreate.referencesField("TRUE", "Ljava/lang/Boolean;")) {
        "App.onCreate still reads Boolean.TRUE"
    }
    println("verify: App.onCreate disables the Crashlytics collection flag")
}

private fun Method.firstInstructionOpcode(): Opcode? =
    implementation?.instructions?.firstOrNull()?.opcode

private fun Method.opcodes(): List<Opcode> =
    implementation?.instructions?.map { it.opcode } ?: emptyList()

private fun Method.referencesMethod(name: String, definingClass: String): Boolean =
    implementation?.instructions
        ?.mapNotNull { instruction ->
            (instruction as? ReferenceInstruction)?.reference as? MethodReference
        }
        ?.any { it.name == name && it.definingClass == definingClass }
        ?: false

private fun Method.referencesField(name: String, definingClass: String): Boolean =
    implementation?.instructions
        ?.mapNotNull { instruction ->
            (instruction as? ReferenceInstruction)?.reference as? FieldReference
        }
        ?.any { it.name == name && it.definingClass == definingClass }
        ?: false
