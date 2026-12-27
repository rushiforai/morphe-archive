package tw.pamogug.runner

import app.morphe.patcher.apk.ApkSigner
import app.morphe.patcher.apk.ApkUtils
import org.bouncycastle.jce.provider.BouncyCastleProvider
import tw.pamogug.engine.KeyException
import tw.pamogug.engine.KeyException.Reason
import tw.pamogug.engine.KeyMaterial
import tw.pamogug.engine.SigningKeys
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.security.KeyStore
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class KeyBackupTest {
    private val dir = Files.createTempDirectory("keys").toFile()
    private val storage = KeyStorage(dir)
    private val backup = KeyBackup(storage)

    @AfterTest fun clean() { dir.deleteRecursively() }

    @Test fun `makes a key once, with a password of its own`() {
        assertNull(backup.info())
        val first = storage.ensure()
        assertEquals(first, storage.ensure())
        val other = Files.createTempDirectory("keys").toFile()
        assertNotEquals(first.password, KeyStorage(other).ensure().password)
        other.deleteRecursively()
        assertEquals(64, first.password.length)
    }

    @Test fun `a backup restores the key on another phone`() {
        storage.ensure()
        val copy = export("密碼 pass".toCharArray())
        val before = backup.info()!!
        val phone = Files.createTempDirectory("keys").toFile()
        val restored = KeyBackup(KeyStorage(phone))
        assertEquals(before.sha256, restored.import(copy.inputStream(), "密碼 pass".toCharArray()).sha256)
        assertEquals(before, restored.info())
        phone.deleteRecursively()
    }

    @Test fun `a backup opens with other tools`() {
        storage.ensure()
        val store = KeyStore.getInstance("PKCS12").apply { load(export("pw".toCharArray()).inputStream(), "pw".toCharArray()) }
        assertEquals(listOf("pamogug"), store.aliases().toList())
        assertEquals("RSA", store.getKey("pamogug", "pw".toCharArray()).algorithm)
    }

    @Test fun `nothing to back up before there is a key`() {
        assertEquals(Reason.NO_KEY_YET, assertFailsWith<KeyException> { export("pw".toCharArray()) }.reason)
    }

    @Test fun `takes what Morphe Manager exports`() {
        val file = File(dir, "theirs")
        val pair = ApkSigner.newPrivateKeyCertificatePair("Morphe", java.util.Date(System.currentTimeMillis() + 1_000_000_000))
        file.outputStream().use { ApkSigner.writeKeyStore(it, "Morphe", mapOf("Morphe" to pair)) }
        val exported = ByteArrayOutputStream().also {
            ApkUtils.exportKeyStore(ApkUtils.KeyStoreDetails(file, null, "Morphe", "Morphe"), it)
        }.toByteArray()
        assertEquals(sha(pair), backup.import(exported.inputStream(), "Morphe".toCharArray()).sha256)
    }

    @Test fun `takes the older BKS export, whose store has no password`() {
        val pair = ApkSigner.newPrivateKeyCertificatePair("Morphe", java.util.Date(System.currentTimeMillis() + 1_000_000_000))
        val bks = ByteArrayOutputStream().also { out ->
            KeyStore.getInstance("BKS", BouncyCastleProvider()).run {
                load(null)
                setKeyEntry("Morphe", pair.privateKey, "changed".toCharArray(), arrayOf(pair.certificate))
                store(out, null)
            }
        }.toByteArray()
        assertEquals(Reason.WRONG_PASSWORD, refused(bks, "wrong"))
        assertEquals(sha(pair), backup.import(bks.inputStream(), "changed".toCharArray()).sha256)
    }

    @Test fun `opens a Morphe export whatever was typed, but no other file`() {
        for (default in listOf("Morphe", "s3cur3p@ssw0rd")) {
            val key = SigningKeys.create("Morphe", "Morphe")
            val theirs = SigningKeys.toPkcs12(key, default)
            for (typed in listOf("", "wrong", default)) assertEquals(key.sha256, backup.import(theirs.inputStream(), typed.toCharArray()).sha256)
        }
        val mine = export("my own".toCharArray())
        assertEquals(Reason.WRONG_PASSWORD, refused(mine, ""))
        assertEquals(Reason.WRONG_PASSWORD, refused(mine, "Morphe"))
        assertEquals(backup.info()!!.sha256, backup.import(mine.inputStream(), "my own".toCharArray()).sha256)
    }

    @Test fun `a refused import leaves the key as it was`() {
        storage.ensure()
        val before = dir.listFiles()!!.associate { it.name to it.readBytes().toList() }
        val copy = export("right".toCharArray())
        val certificateOnly = keyStore("pw") { setCertificateEntry("a", storage.material()!!.certificate) }
        val several = keyStore("pw") {
            for (alias in listOf("a", "b")) SigningKeys.create(alias, "x").let { setKeyEntry(alias, it.privateKey, "pw".toCharArray(), arrayOf(it.certificate)) }
        }
        val mismatch = keyStore("pw") {
            setKeyEntry("a", SigningKeys.create("a", "x").privateKey, "pw".toCharArray(), arrayOf(SigningKeys.create("a", "x").certificate))
        }
        assertEquals(Reason.WRONG_PASSWORD, refused(copy, "wrong"))
        assertEquals(Reason.WRONG_PASSWORD, refused(copy, ""))
        assertEquals(Reason.NOT_A_KEYSTORE, refused("not a keystore".toByteArray(), "x"))
        assertEquals(Reason.NOT_A_KEYSTORE, refused(ByteArray(0), "x"))
        assertEquals(Reason.NOT_A_KEYSTORE, refused(copy.copyOf(copy.size / 2), "right"))
        assertEquals(Reason.NOT_A_KEYSTORE, refused(ByteArray(2 * 1024 * 1024) { 0x30 }, "x"))
        assertEquals(Reason.NO_USABLE_KEY, refused(certificateOnly, "pw"))
        assertEquals(Reason.NO_USABLE_KEY, refused(mismatch, "pw"))
        assertEquals(Reason.SEVERAL_KEYS, refused(several, "pw"))
        assertEquals(before, dir.listFiles()!!.associate { it.name to it.readBytes().toList() })
        backup.import(several.inputStream(), "pw".toCharArray(), "b")
        assertEquals("b", storage.current()!!.alias)
    }

    @Test fun `an import interrupted before the last step changes nothing`() {
        val key = storage.ensure()
        // All an import does before it names the new key.
        dir.resolve("0123456789abcdef.p12").writeBytes(SigningKeys.toPkcs12(SigningKeys.create("n", "n"), "x"))
        dir.resolve("current123.part").writeBytes(byteArrayOf(1, 2, 3))
        assertEquals(key, KeyStorage(dir).ensure())
        storage.prune()
        assertEquals(setOf("current", "lock", key.keyStore.name), dir.list()!!.toSet())
    }

    @Test fun `a run that has begun still finds its key after an import`() {
        val used = storage.ensure()
        val bytes = used.keyStore.readBytes()
        val other = SigningKeys.toPkcs12(SigningKeys.create("n", "n"), "x")
        backup.import(other.inputStream(), "x".toCharArray())
        assertContentEquals(bytes, used.keyStore.readBytes())
        assertNotEquals(used, storage.ensure())
        storage.prune()
        assertFalse(used.keyStore.exists())
    }

    @Test fun `never replaces a key it cannot read`() {
        val key = storage.ensure()
        key.keyStore.writeBytes(byteArrayOf(1))
        assertEquals(Reason.KEY_DAMAGED, assertFailsWith<KeyException> { storage.ensure() }.reason)
        key.keyStore.delete()
        assertEquals(Reason.KEY_DAMAGED, assertFailsWith<KeyException> { storage.ensure() }.reason)
        assertEquals(Reason.KEY_DAMAGED, assertFailsWith<KeyException> { backup.info() }.reason)
    }

    private fun export(password: CharArray) = ByteArrayOutputStream().also { backup.export(it, password) }.toByteArray()
    private fun refused(data: ByteArray, password: String) =
        assertFailsWith<KeyException> { backup.import(data.inputStream(), password.toCharArray()) }.reason

    // As keytool writes it: AES and SHA-256 rather than 3DES and SHA-1.
    private fun keyStore(password: String, fill: KeyStore.() -> Unit) = ByteArrayOutputStream().also {
        KeyStore.getInstance("PKCS12").run { load(null, null); fill(); store(it, password.toCharArray()) }
    }.toByteArray()

    private fun sha(pair: ApkSigner.PrivateKeyCertificatePair) = KeyMaterial("", pair.privateKey, pair.certificate).sha256
}
