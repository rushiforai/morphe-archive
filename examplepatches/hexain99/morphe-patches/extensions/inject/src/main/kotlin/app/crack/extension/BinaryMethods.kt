package app.crack.extension

import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.experimental.xor
import org.bouncycastle.crypto.generators.SCrypt
import org.bouncycastle.crypto.modes.ChaCha20Poly1305
import org.bouncycastle.crypto.params.AEADParameters
import org.bouncycastle.crypto.params.KeyParameter

/**
 * What Crack's Hermes runtime lacks, behind [Bridge]'s methods of the same names: hashing, key
 * derivation, authenticated encryption, gzip, and secure random bytes.
 *
 * The results match the Web Crypto API given the same inputs: AES-GCM output is the ciphertext followed
 * by the 16-byte tag, and PBKDF2 takes the password as bytes.
 *
 * scrypt and ChaCha20-Poly1305 come from Bouncy Castle's lightweight API, since Android has no scrypt
 * and has had ChaCha20-Poly1305 only since Android 9. Its classes are used directly and its provider
 * is never registered, so R8 leaves all but these two algorithms out of the extension. The rest
 * uses only the JDK and the Kotlin standard library. All of it also runs off the device.
 */
object BinaryMethods {
    private const val GCM_TAG_BITS = 128
    private const val POLY1305_TAG_BITS = 128

    /** The most memory one scrypt call may fill: 128 * N * r bytes, on the Java heap. */
    private const val SCRYPT_MAX_BYTES = 64L shl 20
    private val random = SecureRandom()

    fun randomBytes(length: Int): ByteArray {
        require(length in 0..(1 shl 20)) { "Bad length: $length" }
        return ByteArray(length).also(random::nextBytes)
    }

    fun sha256(data: ByteArray): ByteArray = MessageDigest.getInstance("SHA-256").digest(data)

    private fun hmacSha256(key: ByteArray): Mac {
        val mac = Mac.getInstance("HmacSHA256")
        // An HMAC key may not be empty for SecretKeySpec; a single zero byte gives the same MAC.
        mac.init(SecretKeySpec(if (key.isEmpty()) ByteArray(1) else key, "HmacSHA256"))
        return mac
    }

    fun hmacSha256(key: ByteArray, data: ByteArray): ByteArray = hmacSha256(key).doFinal(data)

    /**
     * PBKDF2 with HMAC-SHA256 (RFC 8018). Written out because the platform's
     * `PBKDF2WithHmacSHA256` takes the password as characters, and how it turns them into
     * bytes differs between providers.
     */
    fun pbkdf2Sha256(password: ByteArray, salt: ByteArray, iterations: Int, keyLength: Int): ByteArray {
        require(iterations >= 1) { "Bad iteration count: $iterations" }
        require(keyLength in 1..1024) { "Bad key length: $keyLength" }

        val mac = hmacSha256(password)

        val key = ByteArray(keyLength)
        val blockLength = mac.macLength
        var block = 1
        var offset = 0
        while (offset < keyLength) {
            mac.update(salt)
            mac.update(byteArrayOf((block ushr 24).toByte(), (block ushr 16).toByte(), (block ushr 8).toByte(), block.toByte()))
            var u = mac.doFinal()
            val t = u.clone()
            for (i in 1 until iterations) {
                u = mac.doFinal(u)
                for (j in t.indices) t[j] = t[j] xor u[j]
            }
            t.copyInto(key, offset, 0, minOf(blockLength, keyLength - offset))
            block++
            offset += blockLength
        }
        return key
    }

    /** scrypt (RFC 7914). `n` is a power of two, and the call takes 128 * n * r bytes of memory. */
    fun scrypt(password: ByteArray, salt: ByteArray, n: Int, r: Int, p: Int, keyLength: Int): ByteArray {
        require(n >= 2 && n and (n - 1) == 0) { "Bad cost: $n" }
        require(r in 1..1024) { "Bad block size: $r" }
        require(p in 1..16) { "Bad parallelization: $p" }
        require(128L * n * r <= SCRYPT_MAX_BYTES) { "scrypt with N=$n and r=$r needs more than $SCRYPT_MAX_BYTES bytes" }
        require(keyLength in 1..1024) { "Bad key length: $keyLength" }
        return SCrypt.generate(password, salt, n, r, p, keyLength)
    }

    /**
     * ChaCha20-Poly1305 (RFC 8439) with a 12-byte nonce and no associated data. The 16-byte tag
     * follows the ciphertext. Throws `InvalidCipherTextException` when decrypting with the wrong
     * key or changed data.
     */
    fun chaCha20Poly1305(encrypt: Boolean, key: ByteArray, nonce: ByteArray, data: ByteArray): ByteArray {
        require(key.size == 32) { "Bad key length: ${key.size}" }
        require(nonce.size == 12) { "Bad nonce length: ${nonce.size}" }
        val cipher = ChaCha20Poly1305()
        cipher.init(encrypt, AEADParameters(KeyParameter(key), POLY1305_TAG_BITS, nonce))
        val out = ByteArray(cipher.getOutputSize(data.size))
        val written = cipher.processBytes(data, 0, data.size, out, 0)
        cipher.doFinal(out, written)
        return out
    }

    /** Throws `AEADBadTagException` when decrypting with the wrong key or changed data. */
    fun aesGcm(mode: Int, key: ByteArray, iv: ByteArray, data: ByteArray): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(mode, SecretKeySpec(key, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
        return cipher.doFinal(data)
    }

    fun gzip(data: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        GZIPOutputStream(out).use { it.write(data) }
        return out.toByteArray()
    }

    fun gunzip(data: ByteArray): ByteArray = GZIPInputStream(data.inputStream()).use { it.readBytes() }
}
