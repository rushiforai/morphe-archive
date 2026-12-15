package app.morphe.patches.ltlk

import app.morphe.patcher.apk.ApkSignatureScheme
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import java.io.File
import java.security.cert.CertificateFactory
import java.util.zip.ZipFile

/**
 * The patcher does not expose the input APK, so it is read with reflection.
 */
internal fun ResourcePatchContext.inputApk(): File? = runCatching {
    fun Any.read(name: String) = javaClass.getDeclaredField(name).also { it.isAccessible = true }.get(this)!!

    read("config").read("apkFile") as File
}.getOrNull()

/** For APKs that are only signed with the V1 (JAR) scheme. */
private fun File.v1Certificate(): ByteArray? = ZipFile(this).use { zip ->
    val entry = zip.entries().asSequence().firstOrNull {
        it.name.matches(Regex("META-INF/[^/]+\\.(RSA|DSA|EC)"))
    } ?: return null

    zip.getInputStream(entry).use {
        CertificateFactory.getInstance("X.509").generateCertificates(it).firstOrNull()?.encoded
    }
}

/**
 * @return The DER encoded certificate the app was signed with before patching.
 */
internal fun ResourcePatchContext.originalCertificate(apk: File? = inputApk()): ByteArray =
    // V2 comes first, because it holds the original certificate if the signing key was rotated.
    listOf(ApkSignatureScheme.V2, ApkSignatureScheme.V3, ApkSignatureScheme.V31)
        .firstNotNullOfOrNull { packageMetadata.signingCertificates[it]?.firstOrNull() }
        ?.encoded
        ?: apk?.v1Certificate()
        ?: throw PatchException("Could not read the signature of the app. Patch the original, signed APK.")
