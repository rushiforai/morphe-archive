package app.template.patches.shared

import java.security.MessageDigest

/** Lower-case SHA-256 hex of the bytes, used for patch-time input provenance logs. */
internal fun ByteArray.sha256Hex(): String =
    MessageDigest.getInstance("SHA-256").digest(this).joinToString("") { "%02x".format(it) }

/** Raw SHA-1 digest, used by the Hermes bytecode footer (versions > 74). */
internal fun ByteArray.sha1Digest(): ByteArray =
    MessageDigest.getInstance("SHA-1").digest(this)
