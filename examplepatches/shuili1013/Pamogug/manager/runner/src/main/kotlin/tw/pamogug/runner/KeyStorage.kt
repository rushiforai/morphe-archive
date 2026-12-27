package tw.pamogug.runner

import tw.pamogug.core.SigningKey
import tw.pamogug.engine.KeyException
import tw.pamogug.engine.KeyMaterial
import tw.pamogug.engine.SigningKeys
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.security.SecureRandom

/**
 * The signing key of this phone, in [dir].
 *
 * Each key is a keystore file of its own that never changes, and `current` names the one in use with its
 * password. A new key is written first and then named, in one atomic step, so there is no moment at which
 * the old key is gone and the new one is not there yet.
 */
internal class KeyStorage(private val dir: File) {
    private val pointer = dir.resolve("current")

    /** Null before there is a key. */
    @Throws(KeyException::class)
    fun current(): SigningKey? {
        val named = try {
            pointer.readProperties()
        } catch (e: IOException) {
            throw KeyException(KeyException.Reason.KEY_DAMAGED, e)
        }
        if (named == null) {
            // A keystore nothing names is what an interrupted first use leaves, and was never signed with.
            return null
        }
        val file = named[FILE]?.let(dir::resolve)
        val alias = named[ALIAS]
        val password = named[PASSWORD]
        if (file == null || alias == null || password == null || !file.isFile) throw KeyException(KeyException.Reason.KEY_DAMAGED)
        return SigningKey(file, alias, password)
    }

    @Throws(KeyException::class)
    fun material(): KeyMaterial? = current()?.let(::open)

    /** The key in use, made now if there is none. Fails rather than replacing one that cannot be read. */
    @Throws(KeyException::class)
    fun ensure(): SigningKey = locked {
        current()?.also(::open) ?: store(SigningKeys.create(ALIAS_OF_NEW, COMMON_NAME))
    }

    fun replace(key: KeyMaterial): SigningKey = locked { store(key) }

    /** Deletes keystores that are no longer in use. Not to be called while a run may be signing with one. */
    fun prune() = locked {
        val used = runCatching { current() }.getOrElse { return@locked } ?: return@locked
        dir.listFiles().orEmpty().filter { (it.extension == EXTENSION && it != used.keyStore) || it.extension == "part" }.forEach(File::delete)
    }

    private fun open(key: SigningKey): KeyMaterial = try {
        SigningKeys.read(key.keyStore.readBytes(), key.password, key.alias)
    } catch (e: IOException) {
        throw KeyException(KeyException.Reason.KEY_DAMAGED, e)
    }

    private fun store(key: KeyMaterial): SigningKey {
        val password = ByteArray(32).also(SecureRandom()::nextBytes).joinToString("") { "%02x".format(it) }
        val bytes = SigningKeys.toPkcs12(key, password)
        val file = dir.resolve("${bytes.sha256().take(16)}.$EXTENSION")
        file.replaceWith(bytes)
        pointer.replaceWith(mapOf(FILE to file.name, ALIAS to key.alias, PASSWORD to password))
        return SigningKey(file, key.alias, password)
    }

    /** The app and the patch process both use the key. */
    private fun <T> locked(block: () -> T): T = synchronized(MONITOR) {
        dir.mkdirs()
        RandomAccessFile(dir.resolve("lock"), "rw").use { it.channel.lock().use { block() } }
    }

    private companion object {
        val MONITOR = Any()
        const val FILE = "file"
        const val ALIAS = "alias"
        const val PASSWORD = "password"
        const val EXTENSION = "p12"
        const val ALIAS_OF_NEW = "pamogug"
        const val COMMON_NAME = "Pamogug"
    }
}
