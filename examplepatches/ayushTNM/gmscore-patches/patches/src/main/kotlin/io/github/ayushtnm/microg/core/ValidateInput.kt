package io.github.ayushtnm.microg.core

import app.morphe.patcher.apk.ApkSignatureScheme
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.security.MessageDigest
import java.security.cert.X509Certificate

private const val STAGE = "input"

/**
 * What the patch can observe of the input inside the patcher. These are claims of the file, not proof:
 * the signing certificates are parsed from the APK Signing Block and never verified here. Only external
 * verification of the selected file (see `tools/phase1 preflight`) establishes provenance.
 *
 * @param signingCertificates The parsed certificates by signature scheme, as the patcher reports them.
 * Schemes without certificates, such as the dependency metadata and padding blocks, map to empty lists.
 * @param manifest The decoded manifest, read only.
 * @param anchorClasses How many classes named [Release.SETTINGS_CONTRACT] the code has.
 * @param sourcePackageKeyLoads How many instructions of that class load [Release.SOURCE_PACKAGE_KEY].
 */
internal class InputObservation(
    val packageName: String,
    val versionName: String,
    val versionCode: String,
    val signingCertificates: Map<ApkSignatureScheme, List<X509Certificate>>,
    val manifest: Document,
    val anchorClasses: Int,
    val sourcePackageKeyLoads: Int,
)

/** The component sets of the input, by kind, in the order their counts are checked. */
private val COMPONENT_SETS by PerVersion {
    frozenRows(
        "activity-alias" to Release.ALIASES,
        "activity" to Release.ACTIVITIES,
        "service" to Release.SERVICES,
        "receiver" to Release.RECEIVERS,
        "provider" to Release.PROVIDERS,
    )
}

/**
 * Checks the input before anything is changed, in this order: package, version name, version code,
 * claimed signer count and pin, SDK levels, component sets, launcher and code anchors. The version name selects
 * which of the supported releases every later stage expects.
 *
 * @throws app.morphe.patcher.patch.PatchException The first failed check, see [failure].
 */
internal fun checkInput(input: InputObservation) {
    check(input.packageName == Release.PACKAGE_NAME, "package")
    selectVersion(input.versionName)
    check(input.versionName == version.versionName, "version-name")
    check(input.versionCode == version.code.toString(), "version-code")
    checkSigner(input.signingCertificates)
    checkSdk(input.manifest)
    checkComponents(input.manifest)
    checkLauncher(input.manifest)
    checkCount(1, input.anchorClasses, "anchors")
    checkCount(1, input.sourcePackageKeyLoads, "anchors")
}

/**
 * Exactly one claimed certificate, under the v2 scheme, and it is the pinned one. Empty records of
 * blocks that are not signatures (dependency metadata, padding) are not signers.
 */
private fun checkSigner(certificates: Map<ApkSignatureScheme, List<X509Certificate>>) {
    val all = certificates.values.flatten()
    val v2 = certificates[ApkSignatureScheme.V2].orEmpty()
    if (all.size != 1 || v2.size != 1) throw failure(STAGE, "signer-count", 1, if (all.size != 1) all.size else v2.size)
    check(sha256(v2.single().encoded) == Release.SIGNER_SHA256, "signer-pin")
}

private fun checkSdk(manifest: Document) {
    val usesSdk = manifest.documentElement.childElements("uses-sdk")
    checkCount(1, usesSdk.size, "sdk")
    check(usesSdk.single().attributeOrNull("android:minSdkVersion") == Release.MIN_SDK, "sdk")
    check(usesSdk.single().attributeOrNull("android:targetSdkVersion") == Release.TARGET_SDK, "sdk")
}

/** Compares component kinds and class names only: counts of every kind first, then the sets, then the application class. */
private fun checkComponents(manifest: Document) {
    val applications = manifest.documentElement.childElements("application")
    checkCount(1, applications.size, "components")
    val application = applications.single()

    val names = COMPONENT_SETS.map { (tag, _) -> application.childElements(tag).map { it.attributeOrNull("android:name") } }
    COMPONENT_SETS.forEachIndexed { index, (_, expected) -> checkCount(expected.size, names[index].size, "components") }
    COMPONENT_SETS.forEachIndexed { index, (_, expected) -> check(names[index].toSet() == expected, "components") }
    check(application.attributeOrNull("android:name") == Release.APPLICATION_CLASS, "components")
}

/** The only launcher entry is the Settings alias, and it targets the main settings activity. */
private fun checkLauncher(manifest: Document) {
    val launchers =
        manifest.allElements().filter { it.tagName == "activity" || it.tagName == "activity-alias" }.filter(::isLauncher)
    checkCount(1, launchers.size, "launcher")
    val launcher = launchers.single()
    check(
        launcher.tagName == "activity-alias" &&
            launcher.attributeOrNull("android:name") == Release.LAUNCHER_ALIAS &&
            launcher.attributeOrNull("android:targetActivity") == Release.LAUNCHER_TARGET,
        "launcher",
    )
}

private fun isLauncher(component: Element) = component.childElements("intent-filter").any { filter ->
    filter.childElements("action").any { it.attributeOrNull("android:name") == "android.intent.action.MAIN" } &&
        filter.childElements("category").any { it.attributeOrNull("android:name") == "android.intent.category.LAUNCHER" }
}

private fun check(
    passed: Boolean,
    reason: String,
) {
    if (!passed) throw failure(STAGE, reason, 1, 0)
}

private fun checkCount(
    expected: Int,
    observed: Int,
    reason: String,
) {
    if (observed != expected) throw failure(STAGE, reason, expected, observed)
}

internal fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

/** How many instructions of [classDef] load the string [value]. */
internal fun stringLoads(
    classDef: ClassDef,
    value: String,
): Int = classDef.methods.sumOf { method ->
    method.implementation?.instructions?.count { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference
        reference is StringReference && reference.string == value
    } ?: 0
}

/** Observes the input through the public patcher API. The manifest is read without being written back. */
internal fun observeInput(): InputObservation {
    val anchor = classDefByOrNull(Release.SETTINGS_CONTRACT)
    return InputObservation(
        packageName = packageMetadata.packageName,
        versionName = packageMetadata.versionName,
        versionCode = packageMetadata.versionCode,
        signingCertificates = packageMetadata.signingCertificates,
        manifest = readDocument(MANIFEST),
        anchorClasses = if (anchor == null) 0 else 1,
        sourcePackageKeyLoads = anchor?.let { stringLoads(it, Release.SOURCE_PACKAGE_KEY) } ?: 0,
    )
}

/** Reads a decoded document of the APK being patched without writing it back. */
internal fun readDocument(path: String): Document = resourceFile(path).inputStream().buffered().use { document(it) }

/**
 * Checks that the input is the verified standard release, as far as the patcher can observe it,
 * before any stage changes anything.
 */
internal val validateInput =
    patch {
        execute { checkInput(observeInput()) }
    }
