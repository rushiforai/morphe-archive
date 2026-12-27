package tw.pamogug.engine

import app.morphe.patcher.apk.ApkSigner
import app.morphe.patcher.apk.ApkSigner.KeyStoreType
import org.bouncycastle.jce.provider.BouncyCastleProvider
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.Signature
import java.security.UnrecoverableKeyException
import java.security.cert.X509Certificate
import java.util.Date

/** A key patched apps are signed with. Deliberately not a data class, whose toString would name its parts. */
class KeyMaterial(val alias: String, val privateKey: PrivateKey, val certificate: X509Certificate) {
    /** Lower-case hex SHA-256 of the certificate, as Android reports the signer of an installed app. */
    val sha256: String
        get() = MessageDigest.getInstance("SHA-256").digest(certificate.encoded).joinToString("") { "%02x".format(it) }
}

class KeyException(val reason: Reason, cause: Throwable? = null) : IOException(reason.name, cause) {
    enum class Reason {
        WRONG_PASSWORD,
        /** Not a PKCS12 or BKS keystore, or a damaged one. */
        NOT_A_KEYSTORE,
        /** The keystore opens but holds no key that can sign an app. */
        NO_USABLE_KEY,
        /** The keystore holds several keys and no alias was given. */
        SEVERAL_KEYS,
        /** There is no key yet, so there is nothing to export. */
        NO_KEY_YET,
        /** The key of this phone is there but cannot be read. It is never replaced silently. */
        KEY_DAMAGED,
    }
}

/** Makes, writes and reads signing keys. The same on a JVM and on Android. */
object SigningKeys {
    private const val DAY_MS = 24 * 60 * 60 * 1000L

    // An instance rather than the provider named "BC", which on Android is a cut-down one of the system.
    private val provider = BouncyCastleProvider()

    fun create(alias: String, commonName: String): KeyMaterial {
        val pair = ApkSigner.newPrivateKeyCertificatePair(commonName, Date(System.currentTimeMillis() + 100 * 365 * DAY_MS))
        return KeyMaterial(alias, pair.privateKey, pair.certificate)
    }

    /** The key as a standard PKCS12 keystore, checked to open again with [password]. */
    fun toPkcs12(key: KeyMaterial, password: String): ByteArray {
        val out = ByteArrayOutputStream()
        ApkSigner.writeKeyStore(out, password, mapOf(key.alias to ApkSigner.PrivateKeyCertificatePair(key.privateKey, key.certificate)))
        return out.toByteArray().also { check(read(it, password).sha256 == key.sha256) }
    }

    /**
     * The key [alias] in a PKCS12 or BKS keystore, or its only key if [alias] is null. Morphe Manager
     * exports PKCS12, and exported BKS without a store password before.
     */
    @Throws(KeyException::class)
    fun read(data: ByteArray, password: String, alias: String? = null): KeyMaterial {
        val type = KeyStoreType.of(data)?.takeIf { it != KeyStoreType.JKS } ?: throw KeyException(KeyException.Reason.NOT_A_KEYSTORE)
        val store = open(data, type, password)
        val keys = store.aliases().toList().filter(store::isKeyEntry)
        val name = when {
            keys.isEmpty() -> throw KeyException(KeyException.Reason.NO_USABLE_KEY)
            alias != null -> keys.firstOrNull { it == alias } ?: keys.firstOrNull { it.equals(alias, ignoreCase = true) }
                ?: throw KeyException(KeyException.Reason.NO_USABLE_KEY)
            keys.size > 1 -> throw KeyException(KeyException.Reason.SEVERAL_KEYS)
            else -> keys.single()
        }
        val key = try {
            store.getKey(name, password.toCharArray())
        } catch (e: UnrecoverableKeyException) {
            throw KeyException(KeyException.Reason.WRONG_PASSWORD, e)
        } catch (e: GeneralSecurityException) {
            throw KeyException(KeyException.Reason.NO_USABLE_KEY, e)
        }
        val certificate = store.getCertificate(name)
        if (key !is PrivateKey || certificate !is X509Certificate || !belongTogether(key, certificate))
            throw KeyException(KeyException.Reason.NO_USABLE_KEY)
        return KeyMaterial(name, key, certificate)
    }

    private fun open(data: ByteArray, type: KeyStoreType, password: String): KeyStore {
        val store = KeyStore.getInstance(type.name, provider)
        try {
            // BKS checks nothing when opened without a password; each key in it has its own.
            store.load(data.inputStream(), password.toCharArray().takeIf { type != KeyStoreType.BKS })
        } catch (e: Exception) {
            val wrongPassword = generateSequence(e as Throwable) { it.cause }.any {
                it is UnrecoverableKeyException || it.message.orEmpty().let { text -> "wrong password" in text || "unwrapping private key" in text }
            }
            throw KeyException(if (wrongPassword) KeyException.Reason.WRONG_PASSWORD else KeyException.Reason.NOT_A_KEYSTORE, e)
        }
        return store
    }

    /** Signs something with the key and checks it with the certificate, which also rejects what apps cannot be signed with. */
    private fun belongTogether(key: PrivateKey, certificate: X509Certificate): Boolean {
        val algorithm = when (key.algorithm) {
            "RSA" -> "SHA256withRSA"
            "EC", "ECDSA" -> "SHA256withECDSA"
            else -> return false
        }
        return try {
            val message = ByteArray(32) { it.toByte() }
            val signature = Signature.getInstance(algorithm, provider).run {
                initSign(key)
                update(message)
                sign()
            }
            Signature.getInstance(algorithm, provider).run {
                initVerify(certificate.publicKey)
                update(message)
                verify(signature)
            }
        } catch (_: GeneralSecurityException) {
            false
        }
    }
}
