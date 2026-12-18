package app.v4n1x.patches.abrp

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.loadPatchesFromJar
import app.v4n1x.patches.abrp.automotive.allowCustomAndroidAutoHostsPatch
import app.v4n1x.patches.abrp.premium.patchPremiumBundle
import app.v4n1x.patches.abrp.premium.unlockPremiumPatch
import app.v4n1x.patches.abrp.privacy.disableAnalyticsPatch
import app.v4n1x.patches.abrp.privacy.patchAnalyticsBundle
import app.v4n1x.patches.abrp.roles.developerRoleSelectorPatch
import app.v4n1x.patches.abrp.roles.patchDeveloperRoleSelectorBundle
import app.v4n1x.patches.abrp.shared.Constants.COMPATIBILITY_ABRP
import app.v4n1x.patches.abrp.shared.Constants.COMPATIBILITY_ABRP_EXPERIMENTAL
import app.v4n1x.patches.abrp.shared.returnTruePadded
import app.v4n1x.patches.abrp.shared.returnUndefined
import app.v4n1x.patches.abrp.theme.forceDarkThemePatch
import app.v4n1x.patches.abrp.theme.patchDarkThemeBundle
import app.v4n1x.patches.abrp.updates.disableExpoOtaPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking
import org.w3c.dom.Element
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

private const val BUNDLE_PATH = "assets/index.android.bundle"
private const val ANDROID_AUTO_SERVICE =
    "Lcom/margelo/nitro/swe/iternio/reactnativeautoplay/AndroidAutoService;"

private const val SELECTOR_HEX =
    "890202b15d023402003b020202440202006e45020201449cb144028906019400160106009302b1110144" +
        "050602989004898b6e02050604b11d02160106009303b1110144050602989004fc946e03050604100203" +
        "d2060200960276029500760096007600"

private val READ_PATTERNS = mapOf(
    "constructChargingOptions" to "450b040093f4",
    "constructWeatherOptions" to "4505030093f4",
    "ConnectLiveData" to "4513111a93f4",
)

private val EXPECTED_PATCHED_BUNDLE_SHA256 =
    "1402348e7396a9c20e315402e18280c02c7ab6194e39f7f860b179e37e3633e1"

private val EXPECTED_DARK_BUNDLE_SHA256 =
    "fb01c705921a988320bfbf59d88a3516ef12809f04d9b54bf29dd4745e198e40"

/** No test framework required: these checks run through :patches:testAbrpCompatibility. */
fun main(args: Array<String>) {
    check(COMPATIBILITY_ABRP.packageName == "com.iternio.abrpapp")
    check(COMPATIBILITY_ABRP.apkFileType?.name == "APKM")
    check(COMPATIBILITY_ABRP.targets.single().version == "8.0.3")
    check((COMPATIBILITY_ABRP.targets.single().versionCodes ?: emptyMap()).values.toSet() == setOf(6151))
    check(!COMPATIBILITY_ABRP.targets.single().isExperimental)
    check(COMPATIBILITY_ABRP_EXPERIMENTAL.packageName == "com.iternio.abrpapp")
    check(COMPATIBILITY_ABRP_EXPERIMENTAL.targets.single().version == "8.0.3")
    check(COMPATIBILITY_ABRP_EXPERIMENTAL.targets.single().isExperimental)
    listOf(
        unlockPremiumPatch,
        disableExpoOtaPatch,
        disableAnalyticsPatch,
        allowCustomAndroidAutoHostsPatch,
        forceDarkThemePatch,
    ).forEach { patch ->
        check(patch.compatibility?.single()?.targets?.single()?.isExperimental == false) {
            "${patch.name} must use the stable ABRP compatibility target."
        }
    }
    check(developerRoleSelectorPatch.compatibility?.single()?.targets?.single()?.isExperimental == true) {
        "Developer role selector must use the experimental ABRP compatibility target."
    }
    check(unlockPremiumPatch.default)
    check(disableExpoOtaPatch.default)
    check(disableAnalyticsPatch.default)
    check(!allowCustomAndroidAutoHostsPatch.default)
    check(!forceDarkThemePatch.default)
    check(!developerRoleSelectorPatch.default)

    testHermesBundlePatch()
    testDeveloperRoleSelectorPatch()
    check(returnUndefined(5).contentEquals(byteArrayOf(0x93.toByte(), 0, 0x76, 0, 0))) {
        "returnUndefined must produce LoadConstUndefined; Ret; Unreachable padding."
    }
    check(returnTruePadded(5).contentEquals(byteArrayOf(0x95.toByte(), 0, 0x76, 0, 0))) {
        "returnTruePadded must produce LoadConstTrue; Ret; Unreachable padding."
    }
    println("ABRP Hermes bundle regression checks passed.")
    args.singleOrNull()?.let { testOriginalPackage(File(it)) }
}

private fun String.hex() = chunked(2).map { it.toInt(16).toByte() }.toByteArray()
private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
private fun ByteArray.sha1(from: Int, to: Int): ByteArray =
    MessageDigest.getInstance("SHA-1").digest(copyOfRange(from, to))
private fun ByteArray.sha256(): String =
    MessageDigest.getInstance("SHA-256").digest(this).toHex()

private fun syntheticBundle(version: String = "8.0.3"): ByteArray {
    val size = 512
    val bytes = ByteArray(size)
    val header = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    header.putLong(0, 0x1F1903C103BC1FC6L)
    header.putInt(8, 99)
    header.putInt(32, size)
    SELECTOR_HEX.hex().copyInto(bytes, 64)
    READ_PATTERNS.values.forEachIndexed { index, hex ->
        hex.hex().copyInto(bytes, 200 + index * 16)
    }
    bytes.sha1(0, size - 20).copyInto(bytes, size - 20)
    return bytes
}

private fun testHermesBundlePatch() {
    val original = syntheticBundle()
    val patched = patchPremiumBundle(original, "8.0.3")
    check(patched.size == original.size)

    val selector = SELECTOR_HEX.hex()
    val expectedSelector = byteArrayOf(0x95.toByte(), 0, 0x76, 0) +
        ByteArray(selector.size - 4) { i -> if (i % 2 == 0) 0x95.toByte() else 0.toByte() }
    check(patched.copyOfRange(64, 64 + selector.size).contentEquals(expectedSelector)) {
        "isPremiumUserSelector result was not replaced with return true."
    }
    READ_PATTERNS.values.forEachIndexed { index, hex ->
        val pattern = hex.hex()
        val start = 200 + index * 16
        val expected = ByteArray(pattern.size) { i -> if (i % 2 == 0) 0x95.toByte() else pattern[1] }
        check(patched.copyOfRange(start, start + pattern.size).contentEquals(expected)) {
            "isPremiumUser read $index was not replaced with LoadConstTrue."
        }
    }
    check(patched.sha1(0, patched.size - 20).contentEquals(patched.copyOfRange(patched.size - 20, patched.size))) {
        "Patched Hermes footer was not refreshed."
    }
    check(patched[0] == original[0] && patched[10] == original[10]) { "Unrelated bundle bytes changed." }

    expectFailure { patchPremiumBundle(original, "8.0.1") }

    val missing = syntheticBundle().also { it.fill(0, 64, 64 + selector.size) }
    expectFailure { patchPremiumBundle(missing, "8.0.3") }

    val duplicated = syntheticBundle().also { it.copyInto(it, 300, 64, 64 + selector.size) }
    expectFailure { patchPremiumBundle(duplicated, "8.0.3") }

    val badMagic = syntheticBundle().also { it[0] = 0 }
    expectFailure { patchPremiumBundle(badMagic, "8.0.3") }

    val badFooter = syntheticBundle().also { it[it.size - 1] = (it[it.size - 1].toInt() xor 1).toByte() }
    expectFailure { patchPremiumBundle(badFooter, "8.0.3") }
}

private fun testDeveloperRoleSelectorPatch() {
    val roleGetter = (
        "89010144010100d745020101a8889400160002009301b1090045010202708a7601"
        ).hex()
    val branch = "9418b4b300000010441b152aa4451a20".hex()
    val size = 0x140000
    val original = ByteArray(size)
    val header = ByteBuffer.wrap(original).order(ByteOrder.LITTLE_ENDIAN)
    header.putLong(0, 0x1F1903C103BC1FC6L)
    header.putInt(8, 99)
    header.putInt(32, size)
    header.putInt(40, 75278)
    header.putInt(108, 0x130000)

    fun setLargeHeader(functionId: Int, headerOffset: Int, bodyOffset: Int, bodySize: Int) {
        val small = 0x80 + functionId * 12
        header.putInt(small, headerOffset and 0xffffff)
        header.putInt(small + 4, ((headerOffset ushr 24) and 0xff) shl 14)
        original[small + 11] = 0x20
        header.putInt(headerOffset, bodyOffset)
        header.putInt(headerOffset + 12, bodySize)
    }

    val moduleHeader = 0x100000
    val optionsHeader = moduleHeader + 36
    val controlHeader = optionsHeader + 36
    val callbackHeader = controlHeader + 36
    val donorControlHeader = callbackHeader + 36
    val donorCallbackHeader = donorControlHeader + 36
    setLargeHeader(6334, moduleHeader, 0x110000, 0xdc1)
    setLargeHeader(6355, optionsHeader, 0x111000, 0x523)
    setLargeHeader(22107, controlHeader, 0x112000, 0x10)
    setLargeHeader(23407, callbackHeader, 0x113000, 0x10)
    setLargeHeader(41719, donorControlHeader, 0x114000, 0x10)
    setLargeHeader(60816, donorCallbackHeader, 0x115000, 0x10)
    original[0x110000 + 0xdc1 - 2] = 0x76
    original[0x110000 + 0xdc1 - 1] = 0x01
    bytesOf("09012c00").copyInto(original, 0x111000 + 0x10d)
    roleGetter.copyInto(original, 0x125000)
    branch.copyInto(original, 0x126000)
    original.sha1(0, size - 20).copyInto(original, size - 20)

    val patched = patchDeveloperRoleSelectorBundle(original, "8.0.3")
    val added = (0xdc1 + 14) + (0x523 + 64) + 119 + 55
    check(patched.size == original.size + added)
    check(patched.u32LE(32) == patched.size)
    check(patched.u32LE(108) == 0x130000 + added)
    check(patched.copyOfRange(0x125000, 0x125000 + roleGetter.size).contentEquals(
        ("3d0045000000568bb109009100511101007600" + "0000000000000000000000000000").hex(),
    )) { "Role list getter was not replaced with the global role override." }
    check(patched.copyOfRange(0x126000, 0x126010).contentEquals(
        "9418941894189418441b152aa4451a20".hex(),
    )) { "Settings developer options condition was not relaxed." }

    fun largeHeader(functionId: Int): Int {
        val small = 0x80 + functionId * 12
        return (patched.u32LE(small) and 0xffffff) or
            (((patched.u32LE(small + 4) ushr 14) and 0xff) shl 24)
    }
    val module = largeHeader(6334)
    val options = largeHeader(6355)
    val control = largeHeader(22107)
    val callback = largeHeader(23407)
    check(patched.u32LE(module) == 0x130000)
    check(patched.u32LE(module + 12) == 0xdc1 + 14)
    check(patched.u32LE(options) == 0x130000 + 0xdc1 + 14)
    check(patched.u32LE(options + 12) == 0x523 + 64)
    check(patched.u32LE(control) == 0x130000 + (0xdc1 + 14) + (0x523 + 64))
    check(patched.u32LE(control + 12) == 119)
    check(patched.u32LE(callback) == patched.u32LE(control) + 119)
    check(patched.u32LE(callback + 12) == 55)
    check(patched.sha1(0, patched.size - 20).contentEquals(patched.copyOfRange(patched.size - 20, patched.size))) {
        "Patched Hermes footer was not refreshed."
    }
    check(runCatching { patchDeveloperRoleSelectorBundle(original, "8.0.1") }.isFailure) {
        "Unsupported version must be rejected."
    }
    val missing = original.copyOf().also { it.fill(0, 0x125000, 0x125000 + roleGetter.size) }
    expectFailure { patchDeveloperRoleSelectorBundle(missing, "8.0.3") }
}

private fun ByteArray.u32LE(offset: Int): Int =
    (this[offset].toInt() and 0xff) or
        ((this[offset + 1].toInt() and 0xff) shl 8) or
        ((this[offset + 2].toInt() and 0xff) shl 16) or
        ((this[offset + 3].toInt() and 0xff) shl 24)

private fun bytesOf(hex: String) = hex.hex()

private fun expectFailure(block: () -> Unit) {
    val failed = runCatching(block).exceptionOrNull()
    check(failed is PatchException) { "Expected PatchException, got $failed" }
}

private fun testOriginalPackage(packageFile: File) = runBlocking {
    check(packageFile.isFile) { "Package not found: $packageFile" }
    val output = File("patches/build/abrp-verification").apply { mkdirs() }
    val baseApk = extractBaseApk(packageFile, output)
    val bundle = File(checkNotNull(System.getProperty("abrpPatchBundle")))
    check(bundle.isFile) { "Built patch bundle not found: $bundle" }

    val loaded = loadPatchesFromJar(setOf(bundle))
    check(loaded.count { it.name != null } == 13) {
        "Bundle must contain the five SoundCloud patches, Parcello, Native Camera and the six ABRP patches."
    }
    val requested = setOf(
        "Unlock Premium",
        "Disable expo-updates",
        "Disable analytics collection",
        "Allow custom Android Auto hosts",
        "Force dark theme",
        "Developer role selector",
    )
    val patches = loaded.filter { it.name in requested }.toSet()
    check(patches.map { it.name }.toSet() == requested)

    val originalBundle = ZipFile(baseApk).use { zip ->
        zip.getInputStream(checkNotNull(zip.getEntry(BUNDLE_PATH))).use { it.readBytes() }
    }
    val defaultBundle = patchAnalyticsBundle(patchPremiumBundle(originalBundle, "8.0.3"), "8.0.3")
    check(defaultBundle.sha256() == "0d96a824cad7690f40aeb05e6e2808e96030dad115e6f1f42adacee2616eed69") {
        "Unexpected default patched bundle digest for ABRP 8.0.3."
    }
    val darkBundle = patchDarkThemeBundle(defaultBundle, "8.0.3")
    check(darkBundle.sha256() == EXPECTED_DARK_BUNDLE_SHA256) {
        "Unexpected dark theme patched bundle digest for ABRP 8.0.3."
    }
    val expectedBundle = patchDeveloperRoleSelectorBundle(darkBundle, "8.0.3")
    check(expectedBundle.sha256() == EXPECTED_PATCHED_BUNDLE_SHA256) {
        "Unexpected patched bundle digest for ABRP 8.0.3."
    }

    Patcher(
        PatcherConfig(
            apkFile = baseApk,
            temporaryFilesPath = File(output, "temporary"),
        ),
    ).use { patcher ->
        patcher += patches
        check(patcher.context.packageMetadata.packageName == "com.iternio.abrpapp")
        check(patcher.context.packageMetadata.versionName == "8.0.3")
        check(patcher.context.packageMetadata.versionCode == "6151")
        val executed = mutableSetOf<String>()
        patcher().collect { result ->
            check(result.exception == null) { "Patch failed: ${result.patch}: ${result.exception}" }
            executed += checkNotNull(result.patch.name)
            println("Patch execution passed: ${result.patch}")
        }
        check(executed.containsAll(requested)) { "Not every ABRP patch executed: $executed" }

        val manifest = xml(File(output, "temporary/apk/AndroidManifest.xml"))
        check(metaDataValue(manifest, "expo.modules.updates.ENABLED") == "false") {
            "expo-updates was not disabled."
        }
        mapOf(
            "firebase_analytics_collection_enabled" to "false",
            "firebase_analytics_collection_deactivated" to "true",
            "google_analytics_adid_collection_enabled" to "false",
            "google_analytics_ssaid_collection_enabled" to "false",
            "google_analytics_automatic_screen_reporting_enabled" to "false",
            "google_analytics_default_allow_analytics_storage" to "false",
            "google_analytics_default_allow_ad_storage" to "false",
            "google_analytics_default_allow_ad_user_data" to "false",
            "google_analytics_default_allow_ad_personalization_signals" to "false",
            "app_data_collection_default_enabled" to "false",
        ).forEach { (name, value) ->
            check(metaDataValue(manifest, name) == value) { "Analytics flag not patched: $name" }
        }
        check(metaDataValue(manifest, "firebase_messaging_auto_init_enabled") == "true") {
            "Unrelated Firebase Messaging flag changed."
        }

        val result = patcher.get()
        val resources = checkNotNull(result.resources)
        val resourcesApk = checkNotNull(resources.resourcesApk)
        check(resourcesApk.isFile) { "Rebuilt resources missing." }
        val patchedBundle = ZipFile(resourcesApk).use { zip ->
            zip.getInputStream(checkNotNull(zip.getEntry(BUNDLE_PATH))).use { it.readBytes() }
        }
        check(patchedBundle.contentEquals(expectedBundle)) { "Patched Hermes bundle does not match expected output." }
        check(patchedBundle.sha256() == EXPECTED_PATCHED_BUNDLE_SHA256)

        var foundService = false
        checkNotNull(result.dexFiles).forEach { dex ->
            val file = File(output, dex.name)
            dex.stream.use { input -> file.outputStream().use { input.copyTo(it) } }
            val parsed = file.inputStream().buffered().use {
                DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it)
            }
            parsed.classes.singleOrNull { it.type == ANDROID_AUTO_SERVICE }?.let { service ->
                foundService = true
                val method = service.methods.single { it.name == "createHostValidator" }
                val instructions = checkNotNull(method.implementation).instructions.toList()
                check(instructions.size >= 2)
                check(instructions[0].opcode == Opcode.SGET_OBJECT && instructions[1].opcode == Opcode.RETURN_OBJECT) {
                    "createHostValidator does not return the allow-all validator singleton early."
                }
                val field = (instructions[0] as ReferenceInstruction).reference as FieldReference
                check(field.definingClass == method.returnType && field.type == method.returnType) {
                    "createHostValidator returns a validator from the wrong class."
                }
            }
        }
        check(foundService) { "AndroidAutoService was not found in the rebuilt dex." }
        println("ABRP 8.0.3 patching, manifest, Hermes bundle and Android Auto host checks passed.")
    }
}

private fun metaDataValue(manifest: Element, name: String): String? {
    val nodes = manifest.getElementsByTagName("meta-data")
    return (0 until nodes.length).map { nodes.item(it) as Element }
        .singleOrNull { it.getAttribute("android:name") == name }
        ?.getAttribute("android:value")
}

private fun xml(file: File): Element {
    check(file.isFile) { "XML file not found: $file" }
    return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
}

private fun extractBaseApk(input: File, output: File): File {
    if (!input.extension.equals("apkm", ignoreCase = true) && !input.extension.equals("xapk", ignoreCase = true)) {
        return input
    }
    val apk = File(output, "base.apk")
    ZipFile(input).use { zip ->
        val entry = checkNotNull(zip.getEntry("base.apk")) { "No base.apk found inside $input" }
        zip.getInputStream(entry).use { stream -> apk.outputStream().use { stream.copyTo(it) } }
    }
    return apk
}
