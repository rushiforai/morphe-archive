package app.docutain.patches

import app.docutain.patches.shared.Constants.COMPATIBILITY_DOCUTAIN
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.io.File
import java.security.MessageDigest
import java.util.logging.Logger

private const val RESOURCE_DIRECTORY = "docutain"
private val logger = Logger.getLogger("DocutainPremiumPatch")

private const val ASSEMBLY_STORE_PATH = "lib/armeabi-v7a/libassembly-store.so"
private const val ASSEMBLY_STORE_ORIGINAL_SHA256 =
    "79a85e4fa3b721cd6b5ab339734a79e5d102999d60d53dbac4029154614d47b4"
private const val ASSEMBLY_STORE_PATCHED_SHA256 =
    "6bfdd4015e60b2cd10ae57f9b04f8144ccd6457a7f244458dc6235ce8e91125a"

private const val XAMARIN_APP_PATH = "lib/armeabi-v7a/libxamarin-app.so"
private const val XAMARIN_APP_ORIGINAL_SHA256 =
    "125a705327bd14b498fe7e1acdb6077bdb064587c5f8225acb6a3f3bc0bea623"
private const val XAMARIN_APP_PATCHED_SHA256 =
    "49fc490844e889ab9b623ba8b3c4376175e1d29e7c813591184999b338c14d8d"

private val patchClassLoader = object {}.javaClass.classLoader

@Suppress("unused")
val docutainPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks Docutain Premium features.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DOCUTAIN)

    execute {
        replaceNativeLibrary(
            path = ASSEMBLY_STORE_PATH,
            expectedOriginalSha256 = ASSEMBLY_STORE_ORIGINAL_SHA256,
            expectedPatchedSha256 = ASSEMBLY_STORE_PATCHED_SHA256
        )
        replaceNativeLibrary(
            path = XAMARIN_APP_PATH,
            expectedOriginalSha256 = XAMARIN_APP_ORIGINAL_SHA256,
            expectedPatchedSha256 = XAMARIN_APP_PATCHED_SHA256
        )
    }
}

/**
 * Replaces a native library of the target APK with the prebuilt patched library bundled with
 * this patch, after verifying both the original and the replacement SHA-256 hashes.
 */
private fun replaceNativeLibrary(
    path: String,
    expectedOriginalSha256: String,
    expectedPatchedSha256: String
) {
    val targetFile = resourceFile(path)
    if (!targetFile.isFile) {
        throw PatchException(
            "Could not find $path in the target APK. Use the full Docutain 0.2.65.1 XAPK."
        )
    }

    val actualOriginalSha256 = targetFile.sha256()
    if (actualOriginalSha256 != expectedOriginalSha256) {
        throw PatchException(
            "Unsupported $path in the target APK: expected SHA-256 $expectedOriginalSha256, " +
                "found $actualOriginalSha256. This patch only supports Docutain 0.2.65.1 " +
                "(versionCode 233, armeabi-v7a)."
        )
    }

    val resourceName = "$RESOURCE_DIRECTORY/${path.substringAfterLast('/')}"
    val replacement = patchClassLoader.getResourceAsStream(resourceName)?.use { it.readBytes() }
        ?: throw PatchException("The patch bundle is missing the bundled resource $resourceName.")

    val actualPatchedSha256 = replacement.sha256()
    if (actualPatchedSha256 != expectedPatchedSha256) {
        throw PatchException(
            "The bundled resource $resourceName is corrupted: expected SHA-256 " +
                "$expectedPatchedSha256, found $actualPatchedSha256."
        )
    }

    targetFile.writeBytes(replacement)
    logger.info("Replaced $path with the patched library.")
}

private fun File.sha256(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    inputStream().use { input ->
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            digest.update(buffer, 0, read)
        }
    }
    return digest.digest().toHexString()
}

private fun ByteArray.sha256(): String =
    MessageDigest.getInstance("SHA-256").digest(this).toHexString()

private fun ByteArray.toHexString(): String =
    joinToString(separator = "") { byte -> "%02x".format(byte) }
