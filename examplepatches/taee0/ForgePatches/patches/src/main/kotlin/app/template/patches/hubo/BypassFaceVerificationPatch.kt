package app.template.patches.hubo

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourceFile
import app.template.patches.shared.Constants.COMPATIBILITY_HUBO
import java.io.RandomAccessFile
import java.security.MessageDigest

/**
 * The React Native bundle of purp, compiled to Hermes bytecode (version 98).
 */
private const val HERMES_BUNDLE_PATH = "assets/index.android.bundle"

/**
 * Bytecode offsets of the two verification gate functions in the purp 8.0.2 bundle.
 *
 * `isVerificationRequired({ remoteConfigStatus, faceVerificationEnabled, isAWSFaceEnabled })`
 * returns true unless the remote config is ready and both face flags are off.
 *
 * `resolveVerificationRoute({ remoteConfigStatus, faceVerificationEnabled, isAWSFaceEnabled, completedFaceVerification })`
 * returns "OnboardingFace", "OnboardingFaceAWS" or "OnboardingSearchPreferences".
 */
private const val IS_VERIFICATION_REQUIRED_OFFSET = 0x00560266L
private const val RESOLVE_VERIFICATION_ROUTE_OFFSET = 0x00560291L

/**
 * `LoadParam r0, 1` — the first instruction of `isVerificationRequired`.
 */
private val IS_VERIFICATION_REQUIRED_ORIGINAL = byteArrayOf(0x89.toByte(), 0x00, 0x01)

/**
 * `LoadConstFalse r0; Ret r0` — makes `isVerificationRequired` always return false,
 * so profile completion is no longer rejected with "verification_not_completed".
 */
private val IS_VERIFICATION_REQUIRED_PATCHED = byteArrayOf(0x96.toByte(), 0x00, 0x76, 0x00)

/**
 * `LoadParam r2, 1; GetById r3, r2, ...` — the first two instructions of
 * `resolveVerificationRoute`.
 */
private val RESOLVE_VERIFICATION_ROUTE_ORIGINAL = byteArrayOf(
    0x89.toByte(), 0x02, 0x01,
    0x45, 0x03, 0x02,
)

/**
 * `LoadConstString r0, "OnboardingSearchPreferences"; Ret r0` — makes the onboarding
 * continue button skip the face scan screens and go straight to search preferences.
 */
private val RESOLVE_VERIFICATION_ROUTE_PATCHED = byteArrayOf(
    0x90.toByte(), 0x00, 0xe3.toByte(), 0x93.toByte(),
    0x76, 0x00,
)

/**
 * Skips the video face scan that purp requires while creating an account.
 *
 * The gate is entirely client side: the onboarding flow asks
 * `resolveVerificationRoute` which screen to show next, and profile completion
 * asks `isVerificationRequired` whether the account may continue without a scan.
 * Both functions are patched to skip verification.
 */
val bypassFaceVerificationPatch = rawResourcePatch(
    name = "Bypass face verification",
    description = "Skips the video face scan required while creating an account.",
) {
    compatibleWith(COMPATIBILITY_HUBO)

    execute {
        val bundle = resourceFile(HERMES_BUNDLE_PATH)

        RandomAccessFile(bundle, "rw").use { raf ->
            raf.patch(
                IS_VERIFICATION_REQUIRED_OFFSET,
                IS_VERIFICATION_REQUIRED_ORIGINAL,
                IS_VERIFICATION_REQUIRED_PATCHED,
            )
            raf.patch(
                RESOLVE_VERIFICATION_ROUTE_OFFSET,
                RESOLVE_VERIFICATION_ROUTE_ORIGINAL,
                RESOLVE_VERIFICATION_ROUTE_PATCHED,
            )
            raf.updateSha1Footer()
        }
    }
}

/**
 * The last 20 bytes of a Hermes bytecode file are the SHA-1 of everything before them.
 */
private const val SHA1_SIZE = 20

private fun RandomAccessFile.updateSha1Footer() {
    val length = length()
    val content = ByteArray((length - SHA1_SIZE).toInt())
    seek(0)
    readFully(content)
    seek(length - SHA1_SIZE)
    write(MessageDigest.getInstance("SHA-1").digest(content))
}

/**
 * Replaces the bytes at [offset] with [patched], after checking that the bundle
 * still contains [original] there.
 */
private fun RandomAccessFile.patch(offset: Long, original: ByteArray, patched: ByteArray) {
    seek(offset)
    val current = ByteArray(original.size)
    readFully(current)
    if (!current.contentEquals(original)) {
        throw IllegalStateException(
            "Unexpected bytecode at 0x${offset.toString(16)}: " +
                current.joinToString(" ") { "%02x".format(it) }
        )
    }
    seek(offset)
    write(patched)
}
