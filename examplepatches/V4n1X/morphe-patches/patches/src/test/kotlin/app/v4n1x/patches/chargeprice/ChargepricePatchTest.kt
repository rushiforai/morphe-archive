package app.v4n1x.patches.chargeprice

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.loadPatchesFromJar
import app.v4n1x.patches.chargeprice.premium.unlockPremiumPatch
import app.v4n1x.patches.chargeprice.privacy.applyAnalyticsManifestDefaults
import app.v4n1x.patches.chargeprice.privacy.disableAnalyticsPatch
import app.v4n1x.patches.chargeprice.shared.Constants.CHARGEPRICE_4_5_1
import app.v4n1x.patches.chargeprice.shared.Constants.CHARGEPRICE_4_5_1_VERSION_CODE
import app.v4n1x.patches.chargeprice.shared.Constants.CHARGEPRICE_4_5_2
import app.v4n1x.patches.chargeprice.shared.Constants.CHARGEPRICE_4_5_2_VERSION_CODE
import app.v4n1x.patches.chargeprice.shared.Constants.COMPATIBILITY_CHARGEPRICE
import app.v4n1x.patches.chargeprice.shared.androidAttribute
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction11n
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

private const val PACKAGE_NAME = "fr.chargeprice.app"
private const val PREMIUM_PATCH = "Unlock Premium features"
private const val PRIVACY_PATCH = "Disable analytics and Crashlytics"
private const val PREMIUM_PRODUCT_CLASS = "Lfr/chargeprice/core/internal/model/local/user/UserSettings\$Product;"
private const val IMPRESSION_TRACKING_CLASS = "Lfr/chargeprice/core/publics/controller/tracking/a;"

private val expectedManifestFlags = linkedMapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "google_analytics_default_allow_google_signals" to "false",
    "app_data_collection_default_enabled" to "false",
)

/** No test framework required: these checks run through :patches:testChargeprice. */
fun main(args: Array<String>) {
    check(COMPATIBILITY_CHARGEPRICE.packageName == PACKAGE_NAME)
    check(COMPATIBILITY_CHARGEPRICE.apkFileType?.name == "XAPK")
    check(COMPATIBILITY_CHARGEPRICE.targets.map { it.version }.toSet() == setOf(CHARGEPRICE_4_5_1, CHARGEPRICE_4_5_2))
    val target451 = COMPATIBILITY_CHARGEPRICE.targets.single { it.version == CHARGEPRICE_4_5_1 }
    check(target451.versionCodes?.values?.toSet() == setOf(CHARGEPRICE_4_5_1_VERSION_CODE.toInt()))
    check(target451.minSdk == 29 && !target451.isExperimental)
    val target452 = COMPATIBILITY_CHARGEPRICE.targets.single { it.version == CHARGEPRICE_4_5_2 }
    check(target452.versionCodes?.values?.toSet() == setOf(CHARGEPRICE_4_5_2_VERSION_CODE.toInt()))
    check(target452.minSdk == 32 && !target452.isExperimental)
    check(unlockPremiumPatch.default)
    check(disableAnalyticsPatch.default)
    testManifestTransformation()
    println("Chargeprice compatibility and manifest regression checks passed.")
    args.singleOrNull()?.let { testOriginalPackage(File(it)) }
}

private fun testManifestTransformation() {
    val manifest = """
        <manifest xmlns:android="http://schemas.android.com/apk/res/android">
          <application>
            <meta-data android:name="firebase_analytics_collection_enabled" android:value="true"/>
            <provider android:name="com.google.firebase.provider.FirebaseInitProvider"/>
            <service android:name="fr.chargeprice.app.utilities.ChargepriceFirebaseMessagingService"/>
          </application>
        </manifest>
    """.trimIndent()
    val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
    val document = factory.newDocumentBuilder().parse(ByteArrayInputStream(manifest.toByteArray()))
    applyAnalyticsManifestDefaults(document)
    expectedManifestFlags.forEach { (name, expected) ->
        val nodes = document.getElementsByTagName("meta-data")
        val matching = (0 until nodes.length).map { nodes.item(it) as Element }
            .filter { it.androidAttribute("name") == name }
        check(matching.size == 1) { "Expected one manifest meta-data entry for $name." }
        check(matching.single().androidAttribute("value") == expected) { "Wrong manifest value for $name." }
    }
    val nodes = document.getElementsByTagName("*")
    val names = (0 until nodes.length).mapNotNull { (nodes.item(it) as Element).androidAttribute("name") }
    check("com.google.firebase.provider.FirebaseInitProvider" in names)
    check("fr.chargeprice.app.utilities.ChargepriceFirebaseMessagingService" in names)
}

private fun testOriginalPackage(packageFile: File) = runBlocking {
    check(packageFile.isFile) { "XAPK not found: $packageFile" }
    val output = File("patches/build/chargeprice-verification").apply { mkdirs() }
    val apk = extractBaseApk(packageFile, output)
    val bundle = File(checkNotNull(System.getProperty("chargepricePatchBundle")))
    check(bundle.isFile) { "Built patch bundle not found: $bundle" }

    val loaded = loadPatchesFromJar(setOf(bundle))
    check(loaded.count { it.name != null } == 15) {
        "Bundle must contain all five SoundCloud patches, Parcello, Native Camera, the six ABRP patches and the two Chargeprice patches."
    }
    fun chargepricePatch(name: String) = loaded.single {
        it.name == name && it.compatibility?.any { compatibility -> compatibility.packageName == PACKAGE_NAME } == true
    }
    val patches = setOf(chargepricePatch(PREMIUM_PATCH), chargepricePatch(PRIVACY_PATCH))
    check(patches.size == 2)

    Patcher(
        PatcherConfig(
            apkFile = apk,
            temporaryFilesPath = File(output, "temporary"),
        ),
    ).use { patcher ->
        patcher += patches
        val metadata = patcher.context.packageMetadata
        check(metadata.packageName == PACKAGE_NAME)
        check(metadata.versionCode == when (metadata.versionName) {
            CHARGEPRICE_4_5_1 -> CHARGEPRICE_4_5_1_VERSION_CODE
            CHARGEPRICE_4_5_2 -> CHARGEPRICE_4_5_2_VERSION_CODE
            else -> error("Unsupported Chargeprice version for test: ${metadata.versionName}")
        })
        val executed = mutableSetOf<String>()
        patcher().collect { result ->
            check(result.exception == null) { "Patch failed: ${result.patch}: ${result.exception}" }
            result.patch.name?.let(executed::add)
            println("Patch execution passed: ${result.patch}")
        }
        check(executed.containsAll(setOf(PREMIUM_PATCH, PRIVACY_PATCH))) {
            "Not every Chargeprice patch executed: $executed"
        }

        val manifest = xml(File(output, "temporary/apk/AndroidManifest.xml"))
        expectedManifestFlags.forEach { (name, expected) ->
            check(metaDataValue(manifest, name) == expected) { "Manifest flag not patched: $name" }
        }
        val metaDataNodes = manifest.getElementsByTagName("meta-data")
        check((0 until metaDataNodes.length).map { metaDataNodes.item(it) as Element }
            .count { it.androidAttribute("name") == "firebase_analytics_collection_enabled" } == 1)
        val names = manifest.getElementsByTagName("*").let { nodes ->
            (0 until nodes.length).mapNotNull { (nodes.item(it) as Element).androidAttribute("name") }
        }
        check("com.google.firebase.provider.FirebaseInitProvider" in names) {
            "FirebaseInitProvider was removed."
        }
        check("fr.chargeprice.app.utilities.ChargepriceFirebaseMessagingService" in names) {
            "Chargeprice Firebase messaging service was removed."
        }
        check("com.google.android.gms.permission.AD_ID" in names) {
            "AD_ID permission should stay untouched by this patch."
        }

        val result = patcher.get()
        val resources = checkNotNull(result.resources)
        check(checkNotNull(resources.resourcesApk).isFile) { "Rebuilt resources missing." }

        val classes = mutableMapOf<String, ClassDef>()
        checkNotNull(result.dexFiles).forEach { dex ->
            val file = File(output, dex.name)
            dex.stream.use { input -> file.outputStream().use { input.copyTo(it) } }
            file.inputStream().buffered().use { input ->
                DexBackedDexFile.fromInputStream(Opcodes.getDefault(), input).classes.forEach { classes[it.type] = it }
            }
        }
        verifyPremiumProducts(checkNotNull(classes["Lke7;"]) { "Chargeprice persistence class Lke7 not found." })
        verifyPremiumFlag(checkNotNull(classes["Lke7;"]) { "Chargeprice persistence class Lke7 not found." })
        verifyImpressionTracking(checkNotNull(classes[IMPRESSION_TRACKING_CLASS]) {
            "Chargeprice impression tracking class not found."
        })
        println("Chargeprice ${metadata.versionName} premium, manifest and tracking checks passed.")
    }
}

private fun verifyPremiumProducts(clazz: ClassDef) {
    val method = clazz.methods.single {
        it.name == "h" && it.returnType == "Ljava/util/ArrayList;" && it.parameterTypes.isEmpty()
    }
    val instructions = method.implementation!!.instructions.toList()
    check(instructions.first().opcode == Opcode.IGET_OBJECT) {
        "Product getter no longer starts with its original preference read."
    }
    check(instructions.count { it.opcode == Opcode.RETURN_OBJECT } == 1) {
        "Product getter must keep exactly one return-object."
    }
    val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    check(returnIndex >= 5) { "Product getter is too short for the appended premium injection." }
    val tail = instructions.subList(returnIndex - 5, returnIndex)
    check(tail.map { it.opcode } == listOf(
        Opcode.SGET_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
        Opcode.IF_NEZ,
        Opcode.INVOKE_VIRTUAL,
    )) { "Product getter was not patched before return: ${tail.map { it.opcode }}" }
    val product = (tail[0] as ReferenceInstruction).reference as FieldReference
    check(product.definingClass == PREMIUM_PRODUCT_CLASS && product.name == "MOBILE_PREMIUM")
    val contains = (tail[1] as ReferenceInstruction).reference as MethodReference
    check(contains.definingClass == "Ljava/util/ArrayList;" && contains.name == "contains")
    val add = (tail[4] as ReferenceInstruction).reference as MethodReference
    check(add.definingClass == "Ljava/util/ArrayList;" && add.name == "add")
    val branchIndex = returnIndex - 2
    val branchAddress = instructions.take(branchIndex).sumOf { it.codeUnits }
    val branch = instructions[branchIndex] as OffsetInstruction
    val returnAddress = instructions.take(returnIndex).sumOf { it.codeUnits }
    check(branchAddress + branch.codeOffset == returnAddress) {
        "Product getter contains-guard branch does not target the return instruction " +
            "(branch=0x${branchAddress.toString(16)}, offset=${branch.codeOffset}, return=0x${returnAddress.toString(16)})."
    }
}

private fun verifyPremiumFlag(clazz: ClassDef) {
    val method = clazz.methods.single {
        it.name == "n" && it.returnType == "Z" && it.parameterTypes.isEmpty()
    }
    val instructions = method.implementation!!.instructions.toList()
    check(instructions[0].opcode == Opcode.CONST_4) { "Premium flag does not start with const/4." }
    check((instructions[0] as Instruction11n).narrowLiteral == 1) { "Premium flag is not forced to true." }
    check(instructions[1].opcode == Opcode.RETURN) { "Premium flag does not return early." }
}

private fun verifyImpressionTracking(clazz: ClassDef) {
    val method = clazz.methods.single {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
    }
    val instructions: List<Instruction> = method.implementation!!.instructions.toList()
    check(instructions.first().opcode == Opcode.RETURN_VOID) {
        "Impression tracking method is not short-circuited."
    }
}

private fun extractBaseApk(input: File, output: File): File {
    val isContainer = input.extension.equals("xapk", ignoreCase = true) ||
        input.name.endsWith(".apk+", ignoreCase = true)
    if (!isContainer) return input
    val apk = File(output, "base.apk")
    ZipFile(input).use { zip ->
        val entry = zip.getEntry("base.apk") ?: zip.entries().asSequence().firstOrNull {
            it.name.endsWith(".apk", ignoreCase = true) &&
                !it.name.substringAfterLast('/').startsWith("config.") &&
                !it.name.substringAfterLast('/').startsWith("split_config.")
        } ?: error("No base APK found inside $input")
        zip.getInputStream(entry).use { stream ->
            apk.outputStream().use { stream.copyTo(it) }
        }
        println("Extracted ${entry.name} from ${input.name}")
    }
    return apk
}

private fun metaDataValue(manifest: Element, name: String): String? {
    val nodes = manifest.getElementsByTagName("meta-data")
    return (0 until nodes.length).map { nodes.item(it) as Element }
        .filter { it.androidAttribute("name") == name }
        .singleOrNull()
        ?.androidAttribute("value")
}

private fun xml(file: File): Element {
    check(file.isFile) { "Expected decoded XML not found: $file" }
    return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
}
