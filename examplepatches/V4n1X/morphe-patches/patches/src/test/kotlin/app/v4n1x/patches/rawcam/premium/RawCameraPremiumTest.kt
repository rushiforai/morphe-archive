package app.v4n1x.patches.rawcam.premium

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.loadPatchesFromJar
import app.v4n1x.patches.rawcam.shared.Constants.COMPATIBILITY_RAWCAM
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking
import java.io.File
import java.util.zip.ZipFile

/** No test framework required: these checks run through :patches:testRawCameraPremium. */
fun main(args: Array<String>) {
    check(COMPATIBILITY_RAWCAM.packageName == "com.rawcam.app")
    check(COMPATIBILITY_RAWCAM.targets.single().version == "1.4.8")
    check(enableProPatch.default)
    println("Native Camera Pro compatibility checks passed.")
    args.singleOrNull()?.let { testOriginalPackage(File(it)) }
}

private fun testOriginalPackage(packageFile: File) = runBlocking {
    check(packageFile.isFile) { "Package not found: $packageFile" }
    val output = File("patches/build/rawcam-verification").apply { mkdirs() }
    val apk = extractBaseApk(packageFile, output)
    val bundle = File(checkNotNull(System.getProperty("rawcamPatchBundle")))
    check(bundle.isFile) { "Built patch bundle not found: $bundle" }

    val loaded = loadPatchesFromJar(setOf(bundle))
    check(loaded.count { it.name != null } == 15) {
        "Bundle must contain all five SoundCloud patches, the Parcello patch, the Native Camera patch, the six ABRP patches and the two Chargeprice patches."
    }
    val patch = loaded.single { it.name == "Unlock Native Camera Pro" }
    check(patch.compatibility?.single()?.packageName == "com.rawcam.app")

    Patcher(
        PatcherConfig(
            apkFile = apk,
            temporaryFilesPath = File(output, "temporary"),
        ),
    ).use { patcher ->
        patcher += setOf(patch)
        check(patcher.context.packageMetadata.packageName == "com.rawcam.app")
        check(patcher.context.packageMetadata.versionName == "1.4.8")
        patcher().collect { result ->
            check(result.exception == null) { "Patch failed: ${result.patch}: ${result.exception}" }
            println("Patch execution passed: ${result.patch}")
        }

        val result = patcher.get()
        var foundViewModel = false
        var foundLicenseClient = false
        checkNotNull(result.dexFiles).forEach { dex ->
            val file = File(output, dex.name)
            dex.stream.use { input -> file.outputStream().use { input.copyTo(it) } }
            val parsed = file.inputStream().buffered().use {
                DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it)
            }
            parsed.classes.singleOrNull { it.type == "Lq2/I;" }?.let { viewModel ->
                foundViewModel = true
                verifyViewModel(viewModel)
            }
            parsed.classes.singleOrNull { it.type == "Lcom/pairip/licensecheck/LicenseClient;" }?.let { license ->
                foundLicenseClient = true
                verifyLicenseClient(license)
            }
        }
        check(foundViewModel) { "Patched q2/I class not found in the rebuilt dex." }
        check(foundLicenseClient) { "Patched PairIP LicenseClient class not found in the rebuilt dex." }
        println("Native Camera Pro patch verification passed.")
    }
}

/**
 * Morphe applies bytecode patches to the base APK, not to the XAPK container, so the base APK
 * is extracted first. The split configs stay untouched.
 */
private fun extractBaseApk(input: File, output: File): File {
    if (!input.extension.equals("xapk", ignoreCase = true)) return input

    val apk = File(output, "base.apk")
    ZipFile(input).use { zip ->
        val entry = zip.entries().asSequence().firstOrNull {
            it.name.endsWith(".apk", ignoreCase = true) &&
                !it.name.substringAfterLast('/').startsWith("config.")
        } ?: error("No base APK found inside $input")
        zip.getInputStream(entry).use { stream ->
            apk.outputStream().use { stream.copyTo(it) }
        }
        println("Extracted ${entry.name} from ${input.name}")
    }
    return apk
}

private fun verifyViewModel(clazz: ClassDef) {
    val constructor = clazz.methods.single { it.name == "<init>" }
    val constructorInstructions = checkNotNull(constructor.implementation).instructions.toList()
    val keyIndex = constructorInstructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.CONST_STRING &&
            (instruction as ReferenceInstruction).reference.let {
                it is StringReference && it.string == "is_premium"
            }
    }
    check(keyIndex >= 0) { "is_premium preference read not found." }

    // The injected persist call comes before the StateFlow read: const/16 <reg>, 0x1 followed
    // by G0.h(prefs, "is_premium", <reg>). G0.c(prefs, "is_premium", <reg>) reads it afterwards.
    val readIndex = constructorInstructions.indices.firstOrNull { index ->
        index > keyIndex && constructorInstructions[index].opcode == Opcode.INVOKE_STATIC &&
            ((constructorInstructions[index] as ReferenceInstruction).reference as? MethodReference)
                ?.returnType != "V"
    }
    checkNotNull(readIndex) { "is_premium read call not found." }

    val persistIndex = constructorInstructions.indices.firstOrNull { index ->
        index > keyIndex && constructorInstructions[index].opcode == Opcode.INVOKE_STATIC &&
            ((constructorInstructions[index] as ReferenceInstruction).reference as? MethodReference)
                ?.returnType == "V"
    }
    checkNotNull(persistIndex) { "Persisted is_premium=true call was not injected." }
    check(persistIndex < readIndex) { "is_premium is persisted after the StateFlow read." }

    val persist = (constructorInstructions[persistIndex] as ReferenceInstruction).reference as MethodReference
    check(persist.parameterTypes.map(CharSequence::toString) == listOf(
        "Landroid/content/SharedPreferences;",
        "Ljava/lang/String;",
        "Z",
    )) { "Unexpected persist helper signature: $persist" }

    val persistRegisters = constructorInstructions[persistIndex] as FiveRegisterInstruction
    val trueConst = constructorInstructions[persistIndex - 1]
    check(trueConst.opcode == Opcode.CONST_16) { "Persist true constant missing: ${trueConst.opcode}" }
    check((trueConst as OneRegisterInstruction).registerA == persistRegisters.registerE) {
        "Persist true constant does not write the boolean argument register."
    }
    check((trueConst as NarrowLiteralInstruction).narrowLiteral == 1) {
        "Persisted is_premium value is not true."
    }

    val setter = clazz.methods.single { it.name == "h0" && it.parameterTypes.map(CharSequence::toString) == listOf("Z") }
    val setterInstructions = checkNotNull(setter.implementation).instructions.toList()
    val first = setterInstructions.first()
    check(first.opcode == Opcode.CONST_16) { "h0 does not start with const/16: ${first.opcode}" }
    check((first as OneRegisterInstruction).registerA == setter.implementation!!.registerCount - 1) {
        "h0 const/16 does not write the boolean parameter register."
    }
    check((first as NarrowLiteralInstruction).narrowLiteral == 1) {
        "h0 does not force the premium boolean to true."
    }
}

private fun verifyLicenseClient(clazz: ClassDef) {
    val method = clazz.methods.single {
        it.name == "checkLicense" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
    }
    val first = checkNotNull(method.implementation).instructions.first()
    check(first.opcode == Opcode.RETURN_VOID) {
        "LicenseClient.checkLicense is not short-circuited: ${first.opcode}"
    }
}
