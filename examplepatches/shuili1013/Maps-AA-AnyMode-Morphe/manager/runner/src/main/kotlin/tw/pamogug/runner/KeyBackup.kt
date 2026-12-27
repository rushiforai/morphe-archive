package tw.pamogug.runner

import android.content.Context
import tw.pamogug.engine.KeyException
import tw.pamogug.engine.KeyMaterial
import tw.pamogug.engine.SigningKeys
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.Date

/** @param sha256 Lower-case hex, as Android reports the signer of an installed app. */
data class KeyInfo(val sha256: String, val createdAt: Date)

/**
 * Backs up and restores the key patched apps are signed with. Without that key a newly patched Maps
 * cannot be installed over the present one. Every call may take a second.
 */
class KeyBackup internal constructor(private val storage: KeyStorage) {
    constructor(context: Context) : this(KeyStorage(RunFiles(context).keys))

    /** Null before the first run or import. */
    @Throws(KeyException::class)
    fun info(): KeyInfo? = storage.material()?.let { KeyInfo(it.sha256, it.certificate.notBefore) }

    /** Writes the key as a PKCS12 keystore protected by [password]. */
    @Throws(IOException::class)
    fun export(to: OutputStream, password: CharArray) {
        require(password.isNotEmpty()) { "A backup needs a password" }
        val key = storage.material() ?: throw KeyException(KeyException.Reason.NO_KEY_YET)
        to.write(SigningKeys.toPkcs12(key, String(password)))
        to.flush()
    }

    /**
     * Signs with the key in the PKCS12 or BKS keystore [from] from now on, such as one Morphe Manager
     * exported. If [password] does not open it, those Morphe uses by itself are tried too, so it may be
     * empty for such a file. If it throws, the present key is still in place. [alias] is only needed if
     * the keystore holds several keys.
     */
    @Throws(IOException::class)
    fun import(from: InputStream, password: CharArray, alias: String? = null): KeyInfo {
        val data = ByteArray(MAX_SIZE + 1)
        var size = 0
        while (size < data.size) {
            val count = from.read(data, size, data.size - size)
            if (count < 0) break
            size += count
        }
        if (size > MAX_SIZE) throw KeyException(KeyException.Reason.NOT_A_KEYSTORE)
        val key = read(data.copyOf(size), String(password), alias)
        storage.replace(key)
        return KeyInfo(key.sha256, key.certificate.notBefore)
    }

    private fun read(data: ByteArray, password: String, alias: String?): KeyMaterial {
        var wrong: KeyException? = null
        for (each in setOf(password) + MORPHE_PASSWORDS) {
            try {
                return SigningKeys.read(data, each, alias)
            } catch (e: KeyException) {
                if (e.reason != KeyException.Reason.WRONG_PASSWORD) throw e
                wrong = e
            }
        }
        throw wrong!!
    }

    private companion object {
        const val MAX_SIZE = 1024 * 1024
        /** Written into every copy of Morphe Manager, now and formerly, so no secrets. */
        val MORPHE_PASSWORDS = listOf("Morphe", "s3cur3p@ssw0rd")
    }
}
