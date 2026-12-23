package sofabaton.shared

import app.morphe.patcher.patch.*
import java.security.MessageDigest

private const val PACKAGE = "www.romateck.com.u1"
private const val VERSION = "4.1.6"
private const val BUILD = 167
private const val SIGNER = "9982b022ea70284211a7a53a0e7fba95ed3351d2f124a1542a834ae2450d3a3f"

internal val sofaBaton = Compatibility(
    packageName = PACKAGE,
    name = "SofaBaton",
    apkFileType = ApkFileType.APK_REQUIRED,
    signatures = setOf(SIGNER),
    targets = listOf(AppTarget(
        version = VERSION,
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to BUILD, SupportedAbi.ARMEABI_V7A to BUILD),
        minSdk = 26,
    )),
)

internal fun checkIdentity(pkg: String, version: String, code: String, signers: Set<String>) {
    if (pkg != PACKAGE || version != VERSION || code != BUILD.toString())
        throw PatchException("Expected stock $PACKAGE $VERSION ($BUILD), got $pkg $version ($code)")
    if (signers != setOf(SIGNER)) throw PatchException("Expected the original SofaBaton signing certificate")
}

internal val stockInput = patch {
    execute {
        val app = packageMetadata
        val signers = app.signingCertificates.values.flatten().map { cert ->
            MessageDigest.getInstance("SHA-256").digest(cert.encoded).joinToString("") { "%02x".format(it) }
        }.toSet()
        checkIdentity(app.packageName, app.versionName, app.versionCode, signers)
        resourceXml("AndroidManifest.xml").use { manifest ->
            if (manifest.root.hasAttribute("split") || manifest.elements("uses-split").any() ||
                manifest.elements("application").single().attribute("android:isSplitRequired") == "true")
                throw PatchException("Select the original single APK, not a split")
        }
        if (classDefByOrNull { it.type.startsWith("Lorg/local/x2/") } != null)
            throw PatchException("SofaBaton extensions are already installed; supply the original APK")
    }
}
